package org.example.springboot.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.ReviewSubmitDTO;
import org.example.springboot.dto.response.ReviewResponseDTO;
import org.example.springboot.dto.response.SellerScoreDTO;
import org.example.springboot.entity.Order;
import org.example.springboot.entity.OrderReview;
import org.example.springboot.entity.User;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.OrderMapper;
import org.example.springboot.mapper.OrderReviewMapper;
import org.example.springboot.mapper.UserMapper;
import org.example.springboot.service.convert.ReviewConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单评价服务类
 */
@Slf4j
@Service
public class OrderReviewService {

    @Resource
    private OrderReviewMapper orderReviewMapper;

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private UserMapper userMapper;

    // 订单状态：已完成
    private static final int STATUS_COMPLETED = 2;


    /**
     * 提交评价
     *
     * @param buyerId   买家ID
     * @param submitDTO 评价参数
     * @return 评价响应
     */
    @Transactional(rollbackFor = Exception.class)
    public ReviewResponseDTO submitReview(Long buyerId, ReviewSubmitDTO submitDTO) {
        // 1. 校验订单是否存在
        Order order = orderMapper.selectById(submitDTO.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 2. 校验是否为买家本人
        if (!order.getBuyerId().equals(buyerId)) {
            throw new BusinessException("无权评价此订单");
        }

        // 3. 校验订单状态（必须已完成）
        if (order.getStatus() != STATUS_COMPLETED) {
            throw new BusinessException("订单未完成，无法评价");
        }

        // 4. 校验是否已评价
        LambdaQueryWrapper<OrderReview> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(OrderReview::getOrderId, submitDTO.getOrderId());
        if (orderReviewMapper.selectCount(existWrapper) > 0) {
            throw new BusinessException("该订单已评价");
        }

        // 5. 创建评价
        OrderReview review = OrderReview.builder()
                .orderId(submitDTO.getOrderId())
                .buyerId(buyerId)
                .sellerId(order.getSellerId())
                .integrityScore(submitDTO.getIntegrityScore())
                .descriptionScore(submitDTO.getDescriptionScore())
                .deliveryScore(submitDTO.getDeliveryScore())
                .content(submitDTO.getContent())
                .createTime(LocalDateTime.now())
                .build();

        orderReviewMapper.insert(review);

        log.info("评价提交成功: orderId={}, buyerId={}, sellerId={}", 
                submitDTO.getOrderId(), buyerId, order.getSellerId());

        return buildReviewResponse(review);
    }

    /**
     * 获取订单评价
     *
     * @param orderId 订单ID
     * @return 评价响应（可能为null）
     */
    public ReviewResponseDTO getReviewByOrderId(Long orderId) {
        LambdaQueryWrapper<OrderReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderReview::getOrderId, orderId);
        OrderReview review = orderReviewMapper.selectOne(wrapper);
        
        if (review == null) {
            return null;
        }
        
        return buildReviewResponse(review);
    }

    /**
     * 检查订单是否已评价
     *
     * @param orderId 订单ID
     * @return 是否已评价
     */
    public boolean hasReview(Long orderId) {
        LambdaQueryWrapper<OrderReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderReview::getOrderId, orderId);
        return orderReviewMapper.selectCount(wrapper) > 0;
    }


    /**
     * 获取卖家评价列表（分页）
     *
     * @param sellerId 卖家ID
     * @param current  当前页
     * @param size     每页大小
     * @return 分页结果
     */
    public Page<ReviewResponseDTO> getSellerReviews(Long sellerId, Long current, Long size) {
        Page<OrderReview> page = new Page<>(current, size);
        LambdaQueryWrapper<OrderReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderReview::getSellerId, sellerId);
        wrapper.orderByDesc(OrderReview::getCreateTime);

        Page<OrderReview> reviewPage = orderReviewMapper.selectPage(page, wrapper);

        Page<ReviewResponseDTO> resultPage = new Page<>(current, size, reviewPage.getTotal());
        List<ReviewResponseDTO> records = reviewPage.getRecords().stream()
                .map(this::buildReviewResponseMasked)
                .toList();
        resultPage.setRecords(records);

        return resultPage;
    }

    /**
     * 获取我收到的评价（作为卖家）
     *
     * @param userId  当前用户ID
     * @param current 当前页
     * @param size    每页大小
     * @return 分页结果
     */
    public Page<ReviewResponseDTO> getReceivedReviews(Long userId, Long current, Long size) {
        Page<OrderReview> page = new Page<>(current, size);
        LambdaQueryWrapper<OrderReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderReview::getSellerId, userId);
        wrapper.orderByDesc(OrderReview::getCreateTime);

        Page<OrderReview> reviewPage = orderReviewMapper.selectPage(page, wrapper);

        Page<ReviewResponseDTO> resultPage = new Page<>(current, size, reviewPage.getTotal());
        List<ReviewResponseDTO> records = reviewPage.getRecords().stream()
                .map(this::buildReviewResponseWithGoods)
                .toList();
        resultPage.setRecords(records);

        return resultPage;
    }

    /**
     * 获取我发出的评价（作为买家）
     *
     * @param userId  当前用户ID
     * @param current 当前页
     * @param size    每页大小
     * @return 分页结果
     */
    public Page<ReviewResponseDTO> getSentReviews(Long userId, Long current, Long size) {
        Page<OrderReview> page = new Page<>(current, size);
        LambdaQueryWrapper<OrderReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderReview::getBuyerId, userId);
        wrapper.orderByDesc(OrderReview::getCreateTime);

        Page<OrderReview> reviewPage = orderReviewMapper.selectPage(page, wrapper);

        Page<ReviewResponseDTO> resultPage = new Page<>(current, size, reviewPage.getTotal());
        List<ReviewResponseDTO> records = reviewPage.getRecords().stream()
                .map(this::buildReviewResponseWithGoods)
                .toList();
        resultPage.setRecords(records);

        return resultPage;
    }

    /**
     * 获取卖家综合评分
     *
     * @param sellerId 卖家ID
     * @return 综合评分DTO
     */
    public SellerScoreDTO getSellerScore(Long sellerId) {
        LambdaQueryWrapper<OrderReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderReview::getSellerId, sellerId);
        List<OrderReview> reviews = orderReviewMapper.selectList(wrapper);

        if (reviews.isEmpty()) {
            return SellerScoreDTO.builder()
                    .sellerId(sellerId)
                    .integrityAvg(0.0)
                    .descriptionAvg(0.0)
                    .deliveryAvg(0.0)
                    .totalAvg(0.0)
                    .reviewCount(0)
                    .build();
        }

        // 计算各维度平均分
        double integritySum = 0, descriptionSum = 0, deliverySum = 0;
        for (OrderReview review : reviews) {
            integritySum += review.getIntegrityScore();
            descriptionSum += review.getDescriptionScore();
            deliverySum += review.getDeliveryScore();
        }

        int count = reviews.size();
        double integrityAvg = Math.round(integritySum / count * 10) / 10.0;
        double descriptionAvg = Math.round(descriptionSum / count * 10) / 10.0;
        double deliveryAvg = Math.round(deliverySum / count * 10) / 10.0;
        double totalAvg = Math.round((integrityAvg + descriptionAvg + deliveryAvg) / 3 * 10) / 10.0;

        return SellerScoreDTO.builder()
                .sellerId(sellerId)
                .integrityAvg(integrityAvg)
                .descriptionAvg(descriptionAvg)
                .deliveryAvg(deliveryAvg)
                .totalAvg(totalAvg)
                .reviewCount(count)
                .build();
    }


    /**
     * 管理端获取评价列表（分页+筛选）
     *
     * @param current    当前页
     * @param size       每页大小
     * @param buyerName  买家用户名（可选，模糊查询）
     * @param sellerName 卖家用户名（可选，模糊查询）
     * @param minScore   最低评分（可选）
     * @param maxScore   最高评分（可选）
     * @param startDate  开始日期（可选）
     * @param endDate    结束日期（可选）
     * @return 分页结果
     */
    public Page<ReviewResponseDTO> getAdminReviews(Long current, Long size, String buyerName,
                                                    String sellerName, Integer minScore, Integer maxScore,
                                                    String startDate, String endDate) {
        Page<OrderReview> page = new Page<>(current, size);
        LambdaQueryWrapper<OrderReview> wrapper = new LambdaQueryWrapper<>();

        // 按买家用户名模糊查询
        if (StrUtil.isNotBlank(buyerName)) {
            LambdaQueryWrapper<User> buyerWrapper = new LambdaQueryWrapper<>();
            buyerWrapper.like(User::getUsername, buyerName);
            List<User> buyers = userMapper.selectList(buyerWrapper);
            if (buyers.isEmpty()) {
                // 没有匹配的买家，返回空结果
                return new Page<>(current, size, 0);
            }
            List<Long> buyerIds = buyers.stream().map(User::getId).toList();
            wrapper.in(OrderReview::getBuyerId, buyerIds);
        }

        // 按卖家用户名模糊查询
        if (StrUtil.isNotBlank(sellerName)) {
            LambdaQueryWrapper<User> sellerWrapper = new LambdaQueryWrapper<>();
            sellerWrapper.like(User::getUsername, sellerName);
            List<User> sellers = userMapper.selectList(sellerWrapper);
            if (sellers.isEmpty()) {
                // 没有匹配的卖家，返回空结果
                return new Page<>(current, size, 0);
            }
            List<Long> sellerIds = sellers.stream().map(User::getId).toList();
            wrapper.in(OrderReview::getSellerId, sellerIds);
        }

        // 按综合评分筛选（使用诚信评分作为代表）
        if (minScore != null) {
            wrapper.ge(OrderReview::getIntegrityScore, minScore);
        }
        if (maxScore != null) {
            wrapper.le(OrderReview::getIntegrityScore, maxScore);
        }

        // 时间范围筛选
        if (StrUtil.isNotBlank(startDate)) {
            wrapper.ge(OrderReview::getCreateTime, startDate + " 00:00:00");
        }
        if (StrUtil.isNotBlank(endDate)) {
            wrapper.le(OrderReview::getCreateTime, endDate + " 23:59:59");
        }

        wrapper.orderByDesc(OrderReview::getCreateTime);

        Page<OrderReview> reviewPage = orderReviewMapper.selectPage(page, wrapper);

        Page<ReviewResponseDTO> resultPage = new Page<>(current, size, reviewPage.getTotal());
        List<ReviewResponseDTO> records = reviewPage.getRecords().stream()
                .map(this::buildReviewResponse)
                .toList();
        resultPage.setRecords(records);

        return resultPage;
    }

    // ==================== 私有方法 ====================

    /**
     * 构建评价响应（包含用户名）
     */
    private ReviewResponseDTO buildReviewResponse(OrderReview review) {
        ReviewResponseDTO response = ReviewConvert.toResponseDTO(review);

        // 获取买家用户名
        User buyer = userMapper.selectById(review.getBuyerId());
        if (buyer != null) {
            response.setBuyerName(buyer.getUsername());
            response.setBuyerNameMasked(ReviewConvert.maskUsername(buyer.getUsername()));
        }

        // 获取卖家用户名
        User seller = userMapper.selectById(review.getSellerId());
        if (seller != null) {
            response.setSellerName(seller.getUsername());
        }

        // 获取订单编号
        Order order = orderMapper.selectById(review.getOrderId());
        if (order != null) {
            response.setOrderNo(order.getOrderNo());
        }

        return response;
    }

    /**
     * 构建评价响应（用户名脱敏版本，用于卖家评价列表）
     */
    private ReviewResponseDTO buildReviewResponseMasked(OrderReview review) {
        ReviewResponseDTO response = ReviewConvert.toResponseDTO(review);

        // 获取买家用户名（脱敏）
        User buyer = userMapper.selectById(review.getBuyerId());
        if (buyer != null) {
            response.setBuyerNameMasked(ReviewConvert.maskUsername(buyer.getUsername()));
        }

        return response;
    }

    /**
     * 构建评价响应（包含商品信息，用于我的评价列表）
     */
    private ReviewResponseDTO buildReviewResponseWithGoods(OrderReview review) {
        ReviewResponseDTO response = ReviewConvert.toResponseDTO(review);

        // 获取买家用户名
        User buyer = userMapper.selectById(review.getBuyerId());
        if (buyer != null) {
            response.setBuyerName(buyer.getUsername());
            response.setBuyerNameMasked(ReviewConvert.maskUsername(buyer.getUsername()));
        }

        // 获取卖家用户名
        User seller = userMapper.selectById(review.getSellerId());
        if (seller != null) {
            response.setSellerName(seller.getUsername());
        }

        // 获取订单信息和商品信息
        Order order = orderMapper.selectById(review.getOrderId());
        if (order != null) {
            response.setOrderNo(order.getOrderNo());
            response.setGoodsId(order.getGoodsId());
            response.setGoodsTitle(order.getGoodsTitle());
            response.setGoodsImage(order.getGoodsImage());
        }

        return response;
    }
}
