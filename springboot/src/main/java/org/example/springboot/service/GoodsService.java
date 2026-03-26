package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.GoodsPublishDTO;
import org.example.springboot.dto.command.GoodsUpdateDTO;
import org.example.springboot.dto.response.GoodsResponseDTO;
import org.example.springboot.dto.response.UserAuthResponseDTO;
import org.example.springboot.entity.Category;
import org.example.springboot.entity.Goods;
import org.example.springboot.entity.SysFileInfo;
import org.example.springboot.entity.User;
import org.example.springboot.enums.AuditStatus;
import org.example.springboot.enums.AuthStatus;
import org.example.springboot.enums.GoodsStatus;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.CategoryMapper;
import org.example.springboot.mapper.GoodsMapper;
import org.example.springboot.mapper.SysFileInfoMapper;
import org.example.springboot.mapper.UserMapper;
import org.example.springboot.service.convert.GoodsConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 物品业务服务
 */
@Slf4j
@Service
public class GoodsService {

    @Resource
    private GoodsMapper goodsMapper;

    @Resource
    private CategoryMapper categoryMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private SysFileInfoMapper sysFileInfoMapper;

    @Resource
    private UserAuthService userAuthService;

    @Resource
    private SensitiveWordService sensitiveWordService;

    @Resource
    private SysConfigService sysConfigService;

    private static final String GOODS_IMAGE_BUSINESS_TYPE = "GOODS_IMAGE";
    
    // 配置键
    private static final String CONFIG_MAX_GOODS_PER_USER = "max_goods_per_user";

    /**
     * 发布物品
     */
    @Transactional(rollbackFor = Exception.class)
    public GoodsResponseDTO publishGoods(Long userId, GoodsPublishDTO publishDTO) {
        // 1. 校验用户认证状态
        UserAuthResponseDTO authStatus = userAuthService.getAuthStatus(userId);
        if (!AuthStatus.AUTHENTICATED.getCode().equals(authStatus.getAuthStatus())) {
            throw new BusinessException("请先完成校园认证后再发布物品");
        }

        // 2. 校验用户发布物品数量是否超过限制
        checkGoodsCountLimit(userId);

        // 3. 敏感词检测
        sensitiveWordService.checkAndThrow(publishDTO.getTitle(), "物品标题");
        sensitiveWordService.checkAndThrow(publishDTO.getDescription(), "物品描述");

        // 3. 校验分类是否存在且启用
        Category category = categoryMapper.selectById(publishDTO.getCategoryId());
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        if (category.getStatus() != 1) {
            throw new BusinessException("该分类已禁用，请选择其他分类");
        }

        // 4. 检查物品ID是否已存在（防止重复提交）
        Goods existGoods = goodsMapper.selectById(publishDTO.getId());
        if (existGoods != null) {
            throw new BusinessException("物品ID已存在，请勿重复提交");
        }

        // 5. 获取用户学院信息
        String college = authStatus.getCollege();

        // 6. 创建物品
        Goods goods = GoodsConvert.publishDtoToEntity(publishDTO, userId, college);
        goodsMapper.insert(goods);

        log.info("发布物品成功: goodsId={}, userId={}, title={}", goods.getId(), userId, goods.getTitle());

        // 7. 构建响应
        return buildGoodsResponse(goods);
    }

    /**
     * 校验用户发布物品数量是否超过限制
     *
     * @param userId 用户ID
     */
    private void checkGoodsCountLimit(Long userId) {
        try {
            String maxGoodsStr = sysConfigService.getConfigValue(CONFIG_MAX_GOODS_PER_USER);
            int maxGoods = Integer.parseInt(maxGoodsStr);
            
            // 统计用户当前发布的物品数量（不包括已售出的）
            LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Goods::getUserId, userId);
            wrapper.ne(Goods::getStatus, GoodsStatus.SOLD_OUT.getCode());
            long currentCount = goodsMapper.selectCount(wrapper);
            
            if (currentCount >= maxGoods) {
                throw new BusinessException("您发布的物品数量已达上限（" + maxGoods + "件），请先下架或删除部分物品");
            }
        } catch (BusinessException e) {
            // 配置项不存在时不做限制
            if (e.getMessage().contains("配置项不存在")) {
                log.warn("配置项 {} 不存在，跳过物品数量限制检查", CONFIG_MAX_GOODS_PER_USER);
                return;
            }
            throw e;
        }
    }

    /**
     * 获取我的发布列表
     */
    public Page<GoodsResponseDTO> getMyGoodsList(Long userId, Long current, Long size, Integer status) {
        Page<Goods> page = new Page<>(current, size);
        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Goods::getUserId, userId);
        if (status != null) {
            queryWrapper.eq(Goods::getStatus, status);
        }
        queryWrapper.orderByDesc(Goods::getCreateTime);

        Page<Goods> goodsPage = goodsMapper.selectPage(page, queryWrapper);

        Page<GoodsResponseDTO> resultPage = new Page<>(goodsPage.getCurrent(), goodsPage.getSize(), goodsPage.getTotal());
        List<GoodsResponseDTO> records = goodsPage.getRecords().stream()
                .map(this::buildGoodsResponse)
                .toList();
        resultPage.setRecords(records);
        return resultPage;
    }

    /**
     * 更新物品
     */
    @Transactional(rollbackFor = Exception.class)
    public GoodsResponseDTO updateGoods(Long userId, GoodsUpdateDTO updateDTO) {
        // 1. 校验物品是否存在
        Goods goods = goodsMapper.selectById(updateDTO.getId());
        if (goods == null) {
            throw new BusinessException("物品不存在");
        }

        // 2. 校验是否为物品所有者
        if (!goods.getUserId().equals(userId)) {
            throw new BusinessException("无权修改此物品");
        }

        // 3. 校验物品状态（已售出不能修改）
        if (GoodsStatus.SOLD_OUT.getCode().equals(goods.getStatus())) {
            throw new BusinessException("已售出的物品不能修改");
        }

        // 4. 敏感词检测
        sensitiveWordService.checkAndThrow(updateDTO.getTitle(), "物品标题");
        sensitiveWordService.checkAndThrow(updateDTO.getDescription(), "物品描述");

        // 5. 校验分类
        Category category = categoryMapper.selectById(updateDTO.getCategoryId());
        if (category == null || category.getStatus() != 1) {
            throw new BusinessException("分类不存在或已禁用");
        }

        // 5. 更新物品信息（编辑不需要重新审核）
        goods.setCategoryId(updateDTO.getCategoryId());
        goods.setTitle(updateDTO.getTitle());
        goods.setDescription(updateDTO.getDescription());
        goods.setPrice(updateDTO.getPrice());
        goods.setPickupAddress(updateDTO.getPickupAddress());
        goods.setSupportDelivery(updateDTO.getSupportDelivery() != null ? updateDTO.getSupportDelivery() : goods.getSupportDelivery());

        goodsMapper.updateById(goods);
        log.info("更新物品成功: goodsId={}, userId={}", goods.getId(), userId);

        return buildGoodsResponse(goods);
    }

    /**
     * 切换物品上下架状态
     */
    @Transactional(rollbackFor = Exception.class)
    public GoodsResponseDTO toggleGoodsStatus(Long userId, String goodsId) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            throw new BusinessException("物品不存在");
        }

        if (!goods.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此物品");
        }

        if (GoodsStatus.SOLD_OUT.getCode().equals(goods.getStatus())) {
            throw new BusinessException("已售出的物品不能上下架");
        }

        // 切换状态
        if (GoodsStatus.ON_SALE.getCode().equals(goods.getStatus())) {
            goods.setStatus(GoodsStatus.OFF_SALE.getCode());
        } else {
            goods.setStatus(GoodsStatus.ON_SALE.getCode());
        }

        goodsMapper.updateById(goods);
        log.info("切换物品状态: goodsId={}, status={}", goodsId, goods.getStatus());

        return buildGoodsResponse(goods);
    }

    /**
     * 删除物品
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteGoods(Long userId, String goodsId) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            throw new BusinessException("物品不存在");
        }

        if (!goods.getUserId().equals(userId)) {
            throw new BusinessException("无权删除此物品");
        }

        // TODO: 检查是否有关联订单（待订单模块完成后补充）

        // 删除物品图片记录
        LambdaQueryWrapper<SysFileInfo> fileWrapper = new LambdaQueryWrapper<>();
        fileWrapper.eq(SysFileInfo::getBusinessType, GOODS_IMAGE_BUSINESS_TYPE);
        fileWrapper.eq(SysFileInfo::getBusinessId, goodsId);
        sysFileInfoMapper.delete(fileWrapper);

        // 删除物品
        goodsMapper.deleteById(goodsId);
        log.info("删除物品成功: goodsId={}, userId={}", goodsId, userId);
    }

    /**
     * 获取物品详情
     */
    public GoodsResponseDTO getGoodsDetail(String goodsId) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            throw new BusinessException("物品不存在");
        }
        return buildGoodsResponse(goods);
    }

    /**
     * 获取公开物品列表（已审核通过且在售）
     */
    public Page<GoodsResponseDTO> getPublicGoodsList(Long current, Long size, Long categoryId, 
                                                      String keyword, Double minPrice, Double maxPrice) {
        Page<Goods> page = new Page<>(current, size);
        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();
        
        // 只查询已审核通过且在售的物品
        queryWrapper.eq(Goods::getAuditStatus, AuditStatus.APPROVED.getCode());
        queryWrapper.eq(Goods::getStatus, GoodsStatus.ON_SALE.getCode());
        
        // 分类筛选
        if (categoryId != null) {
            queryWrapper.eq(Goods::getCategoryId, categoryId);
        }
        
        // 关键词搜索（标题和描述）
        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.and(w -> w.like(Goods::getTitle, keyword)
                    .or()
                    .like(Goods::getDescription, keyword));
        }
        
        // 价格区间筛选
        if (minPrice != null) {
            queryWrapper.ge(Goods::getPrice, minPrice);
        }
        if (maxPrice != null) {
            queryWrapper.le(Goods::getPrice, maxPrice);
        }
        
        // 置顶优先，然后按创建时间倒序
        queryWrapper.orderByDesc(Goods::getIsTop);
        queryWrapper.orderByDesc(Goods::getCreateTime);

        Page<Goods> goodsPage = goodsMapper.selectPage(page, queryWrapper);

        Page<GoodsResponseDTO> resultPage = new Page<>(goodsPage.getCurrent(), goodsPage.getSize(), goodsPage.getTotal());
        List<GoodsResponseDTO> records = goodsPage.getRecords().stream()
                .map(this::buildGoodsResponse)
                .toList();
        resultPage.setRecords(records);
        return resultPage;
    }

    /**
     * 获取公开物品详情（增加浏览量）
     */
    @Transactional(rollbackFor = Exception.class)
    public GoodsResponseDTO getPublicGoodsDetail(String goodsId) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            throw new BusinessException("物品不存在");
        }
        
        // 检查物品是否公开可见
        if (!AuditStatus.APPROVED.getCode().equals(goods.getAuditStatus())) {
            throw new BusinessException("物品不存在或已下架");
        }
        if (!GoodsStatus.ON_SALE.getCode().equals(goods.getStatus())) {
            throw new BusinessException("物品已下架");
        }
        
        // 增加浏览量
        goods.setViewCount(goods.getViewCount() + 1);
        goodsMapper.updateById(goods);
        
        return buildGoodsResponse(goods);
    }

    /**
     * 构建物品响应DTO（包含关联数据）
     */
    private GoodsResponseDTO buildGoodsResponse(Goods goods) {
        GoodsResponseDTO response = GoodsConvert.entityToResponse(goods);

        // 获取发布者信息
        User user = userMapper.selectById(goods.getUserId());
        if (user != null) {
            response.setUsername(user.getUsername());
        }

        // 获取分类信息
        Category category = categoryMapper.selectById(goods.getCategoryId());
        if (category != null) {
            response.setCategoryName(category.getName());
        }

        // 获取物品图片
        List<String> images = getGoodsImages(goods.getId());
        response.setImages(images);

        return response;
    }

    /**
     * 获取物品图片列表
     */
    private List<String> getGoodsImages(String goodsId) {
        LambdaQueryWrapper<SysFileInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysFileInfo::getBusinessType, GOODS_IMAGE_BUSINESS_TYPE);
        queryWrapper.eq(SysFileInfo::getBusinessId, goodsId);
        queryWrapper.orderByAsc(SysFileInfo::getCreateTime);

        return sysFileInfoMapper.selectList(queryWrapper).stream()
                .map(SysFileInfo::getFilePath)
                .toList();
    }

    // ==================== 管理端方法 ====================

    /**
     * 获取待审核物品列表（管理端）
     */
    public Page<GoodsResponseDTO> getAuditGoodsList(Long current, Long size, Integer auditStatus, String keyword) {
        Page<Goods> page = new Page<>(current, size);
        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();
        
        if (auditStatus != null) {
            queryWrapper.eq(Goods::getAuditStatus, auditStatus);
        }
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.and(w -> w.like(Goods::getTitle, keyword)
                    .or()
                    .like(Goods::getDescription, keyword));
        }
        
        queryWrapper.orderByDesc(Goods::getCreateTime);

        Page<Goods> goodsPage = goodsMapper.selectPage(page, queryWrapper);

        Page<GoodsResponseDTO> resultPage = new Page<>(goodsPage.getCurrent(), goodsPage.getSize(), goodsPage.getTotal());
        List<GoodsResponseDTO> records = goodsPage.getRecords().stream()
                .map(this::buildGoodsResponse)
                .toList();
        resultPage.setRecords(records);
        return resultPage;
    }

    /**
     * 审核物品（管理端）
     */
    @Transactional(rollbackFor = Exception.class)
    public GoodsResponseDTO auditGoods(String goodsId, Boolean approved, String rejectReason) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            throw new BusinessException("物品不存在");
        }

        if (!AuditStatus.PENDING.getCode().equals(goods.getAuditStatus())) {
            throw new BusinessException("该物品已审核，无需重复操作");
        }

        if (approved) {
            goods.setAuditStatus(AuditStatus.APPROVED.getCode());
            log.info("物品审核通过: goodsId={}", goodsId);
        } else {
            if (rejectReason == null || rejectReason.trim().isEmpty()) {
                throw new BusinessException("拒绝原因不能为空");
            }
            goods.setAuditStatus(AuditStatus.REJECTED.getCode());
            // 拒绝时自动下架
            goods.setStatus(GoodsStatus.OFF_SALE.getCode());
            log.info("物品审核拒绝: goodsId={}, reason={}", goodsId, rejectReason);
        }

        goodsMapper.updateById(goods);
        return buildGoodsResponse(goods);
    }

    /**
     * 管理端获取所有物品列表
     */
    public Page<GoodsResponseDTO> getAdminGoodsList(Long current, Long size, Integer status, 
                                                     Integer auditStatus, Long categoryId, String keyword) {
        Page<Goods> page = new Page<>(current, size);
        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            queryWrapper.eq(Goods::getStatus, status);
        }
        if (auditStatus != null) {
            queryWrapper.eq(Goods::getAuditStatus, auditStatus);
        }
        if (categoryId != null) {
            queryWrapper.eq(Goods::getCategoryId, categoryId);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.and(w -> w.like(Goods::getTitle, keyword)
                    .or()
                    .like(Goods::getDescription, keyword));
        }
        
        queryWrapper.orderByDesc(Goods::getCreateTime);

        Page<Goods> goodsPage = goodsMapper.selectPage(page, queryWrapper);

        Page<GoodsResponseDTO> resultPage = new Page<>(goodsPage.getCurrent(), goodsPage.getSize(), goodsPage.getTotal());
        List<GoodsResponseDTO> records = goodsPage.getRecords().stream()
                .map(this::buildGoodsResponse)
                .toList();
        resultPage.setRecords(records);
        return resultPage;
    }

    /**
     * 管理端删除物品
     */
    @Transactional(rollbackFor = Exception.class)
    public void adminDeleteGoods(String goodsId) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            throw new BusinessException("物品不存在");
        }

        // 删除物品图片记录
        LambdaQueryWrapper<SysFileInfo> fileWrapper = new LambdaQueryWrapper<>();
        fileWrapper.eq(SysFileInfo::getBusinessType, GOODS_IMAGE_BUSINESS_TYPE);
        fileWrapper.eq(SysFileInfo::getBusinessId, goodsId);
        sysFileInfoMapper.delete(fileWrapper);

        // 删除物品
        goodsMapper.deleteById(goodsId);
        log.info("管理员删除物品: goodsId={}", goodsId);
    }

    /**
     * 管理端切换物品置顶状态
     */
    @Transactional(rollbackFor = Exception.class)
    public GoodsResponseDTO toggleGoodsTop(String goodsId) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            throw new BusinessException("物品不存在");
        }

        goods.setIsTop(goods.getIsTop() == 1 ? 0 : 1);
        goodsMapper.updateById(goods);
        log.info("切换物品置顶状态: goodsId={}, isTop={}", goodsId, goods.getIsTop());

        return buildGoodsResponse(goods);
    }
}
