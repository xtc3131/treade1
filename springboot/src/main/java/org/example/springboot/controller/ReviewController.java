package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.ReviewSubmitDTO;
import org.example.springboot.dto.response.ReviewResponseDTO;
import org.example.springboot.dto.response.SellerScoreDTO;
import org.example.springboot.service.OrderReviewService;
import org.example.springboot.util.JwtTokenUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 评价控制器
 */
@Slf4j
@RestController
@RequestMapping("/review")
@Tag(name = "评价管理")
public class ReviewController {

    @Resource
    private OrderReviewService orderReviewService;

    @Operation(summary = "提交评价")
    @PostMapping("/submit")
    public Result<ReviewResponseDTO> submitReview(@Valid @RequestBody ReviewSubmitDTO submitDTO) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        log.info("提交评价: userId={}, orderId={}", userId, submitDTO.getOrderId());
        ReviewResponseDTO result = orderReviewService.submitReview(userId, submitDTO);
        return Result.success(result);
    }

    @Operation(summary = "获取订单评价")
    @GetMapping("/order/{orderId}")
    public Result<ReviewResponseDTO> getOrderReview(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        ReviewResponseDTO result = orderReviewService.getReviewByOrderId(orderId);
        return Result.success(result);
    }

    @Operation(summary = "获取卖家评价列表")
    @GetMapping("/seller/{sellerId}")
    public Result<Page<ReviewResponseDTO>> getSellerReviews(
            @Parameter(description = "卖家ID") @PathVariable Long sellerId,
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size) {
        Page<ReviewResponseDTO> result = orderReviewService.getSellerReviews(sellerId, current, size);
        return Result.success(result);
    }

    @Operation(summary = "获取卖家综合评分")
    @GetMapping("/seller/{sellerId}/score")
    public Result<SellerScoreDTO> getSellerScore(
            @Parameter(description = "卖家ID") @PathVariable Long sellerId) {
        SellerScoreDTO result = orderReviewService.getSellerScore(sellerId);
        return Result.success(result);
    }

    @Operation(summary = "管理端评价列表")
    @GetMapping("/admin/page")
    public Result<Page<ReviewResponseDTO>> getAdminReviews(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "买家用户名") @RequestParam(required = false) String buyerName,
            @Parameter(description = "卖家用户名") @RequestParam(required = false) String sellerName,
            @Parameter(description = "最低评分") @RequestParam(required = false) Integer minScore,
            @Parameter(description = "最高评分") @RequestParam(required = false) Integer maxScore,
            @Parameter(description = "开始日期") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) String endDate) {
        log.info("管理端查询评价: buyerName={}, sellerName={}, minScore={}, maxScore={}", buyerName, sellerName, minScore, maxScore);
        Page<ReviewResponseDTO> result = orderReviewService.getAdminReviews(
                current, size, buyerName, sellerName, minScore, maxScore, startDate, endDate);
        return Result.success(result);
    }

    @Operation(summary = "获取我收到的评价")
    @GetMapping("/received")
    public Result<Page<ReviewResponseDTO>> getReceivedReviews(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        log.info("获取我收到的评价: userId={}", userId);
        Page<ReviewResponseDTO> result = orderReviewService.getReceivedReviews(userId, current, size);
        return Result.success(result);
    }

    @Operation(summary = "获取我发出的评价")
    @GetMapping("/sent")
    public Result<Page<ReviewResponseDTO>> getSentReviews(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        log.info("获取我发出的评价: userId={}", userId);
        Page<ReviewResponseDTO> result = orderReviewService.getSentReviews(userId, current, size);
        return Result.success(result);
    }
}
