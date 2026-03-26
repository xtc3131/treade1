package org.example.springboot.service;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.OrderCancelDTO;
import org.example.springboot.dto.command.OrderCreateDTO;
import org.example.springboot.dto.response.OrderResponseDTO;
import org.example.springboot.entity.Goods;
import org.example.springboot.entity.Order;
import org.example.springboot.entity.OrderReview;
import org.example.springboot.entity.User;
import org.example.springboot.enums.GoodsStatus;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.GoodsMapper;
import org.example.springboot.mapper.OrderReviewMapper;
import org.example.springboot.mapper.OrderMapper;
import org.example.springboot.mapper.UserMapper;
import org.example.springboot.service.convert.OrderConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 订单服务类
 */
@Slf4j
@Service
public class OrderService {

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private GoodsMapper goodsMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private WalletService walletService;

    @Resource
    private WalletRecordService walletRecordService;

    @Resource
    private SysConfigService sysConfigService;

    @Resource
    private OrderReviewMapper orderReviewMapper;

    // 订单状态常量
    private static final int STATUS_PENDING_PAY = 0;    // 待支付
    private static final int STATUS_PENDING_RECEIVE = 1; // 待收货
    private static final int STATUS_COMPLETED = 2;       // 已完成
    private static final int STATUS_CANCELLED = 3;       // 已取消

    // 配送方式常量
    private static final int DELIVERY_TYPE_SELF = 1;     // 自提
    private static final int DELIVERY_TYPE_DELIVERY = 2; // 配送

    // 配置键
    private static final String CONFIG_DELIVERY_FEE = "delivery_fee";


    /**
     * 创建订单
     *
     * @param buyerId   买家ID
     * @param createDTO 创建订单参数
     * @return 订单响应
     */
    @Transactional(rollbackFor = Exception.class)
    public OrderResponseDTO createOrder(Long buyerId, OrderCreateDTO createDTO) {
        // 1. 校验物品是否存在
        Goods goods = goodsMapper.selectById(createDTO.getGoodsId());
        if (goods == null) {
            throw new BusinessException("物品不存在");
        }

        // 2. 校验物品状态（必须在售）
        if (!GoodsStatus.ON_SALE.getCode().equals(goods.getStatus())) {
            throw new BusinessException("物品已下架或已售出");
        }

        // 3. 校验不能购买自己的物品
        if (goods.getUserId().equals(buyerId)) {
            throw new BusinessException("不能购买自己发布的物品");
        }

        // 4. 校验配送方式
        if (createDTO.getDeliveryType() == DELIVERY_TYPE_DELIVERY && goods.getSupportDelivery() != 1) {
            throw new BusinessException("该物品不支持配送");
        }

        // 5. 计算金额
        BigDecimal goodsPrice = goods.getPrice();
        BigDecimal deliveryFee = BigDecimal.ZERO;
        if (createDTO.getDeliveryType() == DELIVERY_TYPE_DELIVERY) {
            String feeStr = sysConfigService.getConfigValue(CONFIG_DELIVERY_FEE);
            deliveryFee = new BigDecimal(feeStr);
        }
        BigDecimal totalAmount = goodsPrice.add(deliveryFee);

        // 6. 生成订单号
        String orderNo = generateOrderNo();

        // 7. 创建订单
        Order order = Order.builder()
                .orderNo(orderNo)
                .buyerId(buyerId)
                .sellerId(goods.getUserId())
                .goodsId(goods.getId())
                .goodsTitle(goods.getTitle())
                .goodsImage(getFirstImage(goods.getId()))
                .goodsPrice(goodsPrice)
                .deliveryType(createDTO.getDeliveryType())
                .deliveryFee(deliveryFee)
                .totalAmount(totalAmount)
                .address(createDTO.getAddress())
                .contactName(createDTO.getContactName())
                .contactPhone(createDTO.getContactPhone())
                .deliveryTime(createDTO.getDeliveryTime())
                .status(STATUS_PENDING_PAY)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        orderMapper.insert(order);

        // 8. 更新物品状态为已售出
        goods.setStatus(GoodsStatus.SOLD_OUT.getCode());
        goodsMapper.updateById(goods);

        log.info("创建订单成功: orderNo={}, buyerId={}, goodsId={}", orderNo, buyerId, goods.getId());

        return buildOrderResponse(order);
    }

    /**
     * 支付订单
     *
     * @param buyerId 买家ID
     * @param orderId 订单ID
     * @param payType 支付方式
     * @return 订单响应
     */
    @Transactional(rollbackFor = Exception.class)
    public OrderResponseDTO payOrder(Long buyerId, Long orderId, Integer payType) {
        // 1. 校验订单是否存在
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 2. 校验是否为买家本人
        if (!order.getBuyerId().equals(buyerId)) {
            throw new BusinessException("无权操作此订单");
        }

        // 3. 校验订单状态
        if (order.getStatus() != STATUS_PENDING_PAY) {
            throw new BusinessException("订单状态不正确，无法支付");
        }

        // 4. 扣减买家余额
        boolean success = walletService.deductBalance(buyerId, order.getTotalAmount());
        if (!success) {
            throw new BusinessException("余额不足，请先充值");
        }

        // 5. 创建支出流水记录
        walletRecordService.createRecord(
                buyerId,
                order.getId(),
                2, // 支出
                order.getTotalAmount(),
                "购买物品: " + order.getGoodsTitle()
        );

        // 6. 更新订单状态
        order.setPayType(payType);
        order.setStatus(STATUS_PENDING_RECEIVE);
        order.setPayTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);

        log.info("订单支付成功: orderId={}, buyerId={}, amount={}", orderId, buyerId, order.getTotalAmount());

        return buildOrderResponse(order);
    }


    /**
     * 确认收货
     *
     * @param buyerId 买家ID
     * @param orderId 订单ID
     * @return 订单响应
     */
    @Transactional(rollbackFor = Exception.class)
    public OrderResponseDTO receiveOrder(Long buyerId, Long orderId) {
        // 1. 校验订单是否存在
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 2. 校验是否为买家本人
        if (!order.getBuyerId().equals(buyerId)) {
            throw new BusinessException("无权操作此订单");
        }

        // 3. 校验订单状态
        if (order.getStatus() != STATUS_PENDING_RECEIVE) {
            throw new BusinessException("订单状态不正确，无法确认收货");
        }

        // 4. 转账到卖家钱包
        walletService.addBalance(order.getSellerId(), order.getTotalAmount());

        // 5. 创建卖家收入流水记录
        walletRecordService.createRecord(
                order.getSellerId(),
                order.getId(),
                1, // 收入
                order.getTotalAmount(),
                "出售物品: " + order.getGoodsTitle()
        );

        // 6. 更新订单状态
        order.setStatus(STATUS_COMPLETED);
        order.setReceiveTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);

        log.info("订单确认收货: orderId={}, buyerId={}, sellerId={}", orderId, buyerId, order.getSellerId());

        return buildOrderResponse(order);
    }

    /**
     * 取消订单
     *
     * @param userId    用户ID
     * @param orderId   订单ID
     * @param cancelDTO 取消参数
     * @return 订单响应
     */
    @Transactional(rollbackFor = Exception.class)
    public OrderResponseDTO cancelOrder(Long userId, Long orderId, OrderCancelDTO cancelDTO) {
        // 1. 校验订单是否存在
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 2. 校验是否为买家或卖家
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }

        // 3. 校验订单状态（只有待支付状态可以取消）
        if (order.getStatus() != STATUS_PENDING_PAY) {
            throw new BusinessException("订单状态不正确，无法取消");
        }

        // 4. 恢复物品状态为在售
        Goods goods = goodsMapper.selectById(order.getGoodsId());
        if (goods != null) {
            goods.setStatus(GoodsStatus.ON_SALE.getCode());
            goodsMapper.updateById(goods);
        }

        // 5. 更新订单状态
        order.setStatus(STATUS_CANCELLED);
        order.setCancelReason(cancelDTO != null ? cancelDTO.getCancelReason() : null);
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);

        log.info("订单取消成功: orderId={}, userId={}", orderId, userId);

        return buildOrderResponse(order);
    }

    /**
     * 获取订单详情
     *
     * @param userId  用户ID
     * @param orderId 订单ID
     * @return 订单响应
     */
    public OrderResponseDTO getOrderById(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 校验是否为买家或卖家
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BusinessException("无权查看此订单");
        }

        return buildOrderResponse(order);
    }


    /**
     * 获取买家订单列表
     *
     * @param buyerId 买家ID
     * @param current 当前页
     * @param size    每页大小
     * @param status  订单状态
     * @return 分页结果
     */
    public Page<OrderResponseDTO> getBuyerOrders(Long buyerId, Long current, Long size, Integer status) {
        Page<Order> page = new Page<>(current, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getBuyerId, buyerId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> orderPage = orderMapper.selectPage(page, wrapper);

        Page<OrderResponseDTO> resultPage = new Page<>(current, size, orderPage.getTotal());
        List<OrderResponseDTO> records = orderPage.getRecords().stream()
                .map(this::buildOrderResponse)
                .toList();
        resultPage.setRecords(records);

        return resultPage;
    }

    /**
     * 获取卖家订单列表
     *
     * @param sellerId 卖家ID
     * @param current  当前页
     * @param size     每页大小
     * @param status   订单状态
     * @return 分页结果
     */
    public Page<OrderResponseDTO> getSellerOrders(Long sellerId, Long current, Long size, Integer status) {
        Page<Order> page = new Page<>(current, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getSellerId, sellerId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> orderPage = orderMapper.selectPage(page, wrapper);

        Page<OrderResponseDTO> resultPage = new Page<>(current, size, orderPage.getTotal());
        List<OrderResponseDTO> records = orderPage.getRecords().stream()
                .map(this::buildOrderResponse)
                .toList();
        resultPage.setRecords(records);

        return resultPage;
    }

    /**
     * 管理端获取订单列表
     *
     * @param current      当前页
     * @param size         每页大小
     * @param status       订单状态
     * @param deliveryType 配送方式
     * @param keyword      关键词
     * @return 分页结果
     */
    public Page<OrderResponseDTO> getAdminOrders(Long current, Long size, Integer status,
                                                  Integer deliveryType, String keyword) {
        Page<Order> page = new Page<>(current, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        if (deliveryType != null) {
            wrapper.eq(Order::getDeliveryType, deliveryType);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(Order::getOrderNo, keyword)
                    .or()
                    .like(Order::getGoodsTitle, keyword));
        }

        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> orderPage = orderMapper.selectPage(page, wrapper);

        Page<OrderResponseDTO> resultPage = new Page<>(current, size, orderPage.getTotal());
        List<OrderResponseDTO> records = orderPage.getRecords().stream()
                .map(this::buildOrderResponse)
                .toList();
        resultPage.setRecords(records);

        return resultPage;
    }


    // ==================== 私有方法 ====================

    /**
     * 生成订单号
     * 格式：年月日时分秒 + 6位随机数
     */
    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = IdUtil.fastSimpleUUID().substring(0, 6).toUpperCase();
        return timestamp + random;
    }

    /**
     * 获取物品第一张图片
     */
    private String getFirstImage(String goodsId) {
        // 从文件表获取物品的第一张图片
        LambdaQueryWrapper<org.example.springboot.entity.SysFileInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(org.example.springboot.entity.SysFileInfo::getBusinessType, "GOODS_IMAGE");
        wrapper.eq(org.example.springboot.entity.SysFileInfo::getBusinessId, goodsId);
        wrapper.orderByAsc(org.example.springboot.entity.SysFileInfo::getCreateTime);
        wrapper.last("LIMIT 1");

        org.example.springboot.entity.SysFileInfo fileInfo = sysFileInfoMapper.selectOne(wrapper);
        return fileInfo != null ? fileInfo.getFilePath() : null;
    }

    @Resource
    private org.example.springboot.mapper.SysFileInfoMapper sysFileInfoMapper;

    /**
     * 构建订单响应（包含买家卖家用户名）
     */
    private OrderResponseDTO buildOrderResponse(Order order) {
        OrderResponseDTO response = OrderConvert.toResponseDTO(order);

        // 获取买家用户名
        User buyer = userMapper.selectById(order.getBuyerId());
        if (buyer != null) {
            response.setBuyerName(buyer.getUsername());
        }

        // 获取卖家用户名
        User seller = userMapper.selectById(order.getSellerId());
        if (seller != null) {
            response.setSellerName(seller.getUsername());
        }

        // 查询是否已评价
        LambdaQueryWrapper<OrderReview> reviewWrapper = new LambdaQueryWrapper<>();
        reviewWrapper.eq(OrderReview::getOrderId, order.getId());
        response.setHasReview(orderReviewMapper.selectCount(reviewWrapper) > 0);

        return response;
    }
}
