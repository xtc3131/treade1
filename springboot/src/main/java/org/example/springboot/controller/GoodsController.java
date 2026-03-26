package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.GoodsAuditDTO;
import org.example.springboot.dto.command.GoodsPublishDTO;
import org.example.springboot.dto.command.GoodsUpdateDTO;
import org.example.springboot.dto.response.GoodsResponseDTO;
import org.example.springboot.service.GoodsService;
import org.example.springboot.util.JwtTokenUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 物品控制器
 */
@Tag(name = "物品管理")
@Slf4j
@RestController
@RequestMapping("/goods")
public class GoodsController {

    @Resource
    private GoodsService goodsService;

    @Operation(summary = "获取公开物品列表")
    @GetMapping("/list")
    public Result<Page<GoodsResponseDTO>> getPublicGoodsList(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "12") Long size,
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "最低价格") @RequestParam(required = false) Double minPrice,
            @Parameter(description = "最高价格") @RequestParam(required = false) Double maxPrice) {
        log.info("获取公开物品列表: current={}, size={}, categoryId={}, keyword={}", current, size, categoryId, keyword);
        Page<GoodsResponseDTO> result = goodsService.getPublicGoodsList(current, size, categoryId, keyword, minPrice, maxPrice);
        return Result.success(result);
    }

    @Operation(summary = "获取公开物品详情")
    @GetMapping("/detail/{id}")
    public Result<GoodsResponseDTO> getPublicGoodsDetail(
            @Parameter(description = "物品ID") @PathVariable String id) {
        log.info("获取公开物品详情: goodsId={}", id);
        GoodsResponseDTO response = goodsService.getPublicGoodsDetail(id);
        return Result.success(response);
    }

    @Operation(summary = "发布物品")
    @PostMapping
    public Result<GoodsResponseDTO> publishGoods(@Valid @RequestBody GoodsPublishDTO publishDTO) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        log.info("发布物品: userId={}, title={}", userId, publishDTO.getTitle());
        GoodsResponseDTO response = goodsService.publishGoods(userId, publishDTO);
        return Result.success(response);
    }

    @Operation(summary = "获取我的发布列表")
    @GetMapping("/my")
    public Result<Page<GoodsResponseDTO>> getMyGoodsList(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "物品状态") @RequestParam(required = false) Integer status) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        log.info("获取我的发布列表: userId={}, current={}, size={}, status={}", userId, current, size, status);
        Page<GoodsResponseDTO> result = goodsService.getMyGoodsList(userId, current, size, status);
        return Result.success(result);
    }

    @Operation(summary = "获取物品详情")
    @GetMapping("/{id}")
    public Result<GoodsResponseDTO> getGoodsDetail(
            @Parameter(description = "物品ID") @PathVariable String id) {
        log.info("获取物品详情: goodsId={}", id);
        GoodsResponseDTO response = goodsService.getGoodsDetail(id);
        return Result.success(response);
    }

    @Operation(summary = "更新物品")
    @PutMapping("/{id}")
    public Result<GoodsResponseDTO> updateGoods(
            @Parameter(description = "物品ID") @PathVariable String id,
            @Valid @RequestBody GoodsUpdateDTO updateDTO) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        updateDTO.setId(id);
        log.info("更新物品: userId={}, goodsId={}", userId, id);
        GoodsResponseDTO response = goodsService.updateGoods(userId, updateDTO);
        return Result.success(response);
    }

    @Operation(summary = "切换物品上下架状态")
    @PutMapping("/{id}/status")
    public Result<GoodsResponseDTO> toggleGoodsStatus(
            @Parameter(description = "物品ID") @PathVariable String id) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        log.info("切换物品状态: userId={}, goodsId={}", userId, id);
        GoodsResponseDTO response = goodsService.toggleGoodsStatus(userId, id);
        return Result.success(response);
    }

    @Operation(summary = "删除物品")
    @DeleteMapping("/{id}")
    public Result<Void> deleteGoods(
            @Parameter(description = "物品ID") @PathVariable String id) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        log.info("删除物品: userId={}, goodsId={}", userId, id);
        goodsService.deleteGoods(userId, id);
        return Result.success(null);
    }

    // ==================== 管理端接口 ====================

    @Operation(summary = "获取待审核物品列表（管理端）")
    @GetMapping("/admin/audit")
    public Result<Page<GoodsResponseDTO>> getAuditGoodsList(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "审核状态") @RequestParam(required = false) Integer auditStatus,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword) {
        log.info("获取待审核物品列表: current={}, size={}, auditStatus={}", current, size, auditStatus);
        Page<GoodsResponseDTO> result = goodsService.getAuditGoodsList(current, size, auditStatus, keyword);
        return Result.success(result);
    }

    @Operation(summary = "审核物品（管理端）")
    @PutMapping("/admin/audit/{id}")
    public Result<GoodsResponseDTO> auditGoods(
            @Parameter(description = "物品ID") @PathVariable String id,
            @Valid @RequestBody GoodsAuditDTO auditDTO) {
        log.info("审核物品: goodsId={}, approved={}", id, auditDTO.getApproved());
        GoodsResponseDTO response = goodsService.auditGoods(id, auditDTO.getApproved(), auditDTO.getRejectReason());
        return Result.success(response);
    }

    @Operation(summary = "获取所有物品列表（管理端）")
    @GetMapping("/admin/list")
    public Result<Page<GoodsResponseDTO>> getAdminGoodsList(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "物品状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "审核状态") @RequestParam(required = false) Integer auditStatus,
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword) {
        log.info("管理端获取物品列表: current={}, size={}", current, size);
        Page<GoodsResponseDTO> result = goodsService.getAdminGoodsList(current, size, status, auditStatus, categoryId, keyword);
        return Result.success(result);
    }

    @Operation(summary = "删除物品（管理端）")
    @DeleteMapping("/admin/{id}")
    public Result<Void> adminDeleteGoods(
            @Parameter(description = "物品ID") @PathVariable String id) {
        log.info("管理员删除物品: goodsId={}", id);
        goodsService.adminDeleteGoods(id);
        return Result.success(null);
    }

    @Operation(summary = "切换物品置顶状态（管理端）")
    @PutMapping("/admin/{id}/top")
    public Result<GoodsResponseDTO> toggleGoodsTop(
            @Parameter(description = "物品ID") @PathVariable String id) {
        log.info("切换物品置顶状态: goodsId={}", id);
        GoodsResponseDTO response = goodsService.toggleGoodsTop(id);
        return Result.success(response);
    }
}
