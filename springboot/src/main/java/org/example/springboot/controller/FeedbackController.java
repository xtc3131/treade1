package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.FeedbackReplyDTO;
import org.example.springboot.dto.command.FeedbackSubmitDTO;
import org.example.springboot.dto.response.FeedbackResponseDTO;
import org.example.springboot.service.FeedbackService;
import org.example.springboot.util.JwtTokenUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 反馈控制器
 */
@Slf4j
@RestController
@RequestMapping("/feedback")
@Tag(name = "反馈管理")
public class FeedbackController {

    @Resource
    private FeedbackService feedbackService;

    /**
     * 提交反馈
     */
    @PostMapping("/submit")
    @Operation(summary = "提交反馈")
    public Result<Long> submitFeedback(@Valid @RequestBody FeedbackSubmitDTO submitDTO) {
        Long currentUserId = JwtTokenUtils.getCurrentUserId();
        Long feedbackId = feedbackService.submitFeedback(currentUserId, submitDTO);
        return Result.success(feedbackId);
    }

    /**
     * 获取我的反馈列表
     */
    @GetMapping("/my")
    @Operation(summary = "获取我的反馈列表")
    public Result<List<FeedbackResponseDTO>> getMyFeedbackList() {
        Long currentUserId = JwtTokenUtils.getCurrentUserId();
        List<FeedbackResponseDTO> list = feedbackService.getMyFeedbackList(currentUserId);
        return Result.success(list);
    }

    /**
     * 获取反馈详情
     */
    @GetMapping("/detail/{id}")
    @Operation(summary = "获取反馈详情")
    public Result<FeedbackResponseDTO> getFeedbackDetail(
            @Parameter(description = "反馈ID") @PathVariable Long id) {
        Long currentUserId = JwtTokenUtils.getCurrentUserId();
        boolean isAdmin = JwtTokenUtils.isAdmin();
        FeedbackResponseDTO detail = feedbackService.getFeedbackDetail(currentUserId, id, isAdmin);
        return Result.success(detail);
    }

    /**
     * 分页查询反馈（管理端）
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询反馈（管理端）")
    public Result<Page<FeedbackResponseDTO>> getFeedbackPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "反馈类型") @RequestParam(required = false) Integer type,
            @Parameter(description = "反馈状态") @RequestParam(required = false) Integer status) {
        Page<FeedbackResponseDTO> page = feedbackService.getFeedbackPage(current, size, type, status);
        return Result.success(page);
    }

    /**
     * 回复反馈
     */
    @PutMapping("/reply")
    @Operation(summary = "回复反馈")
    public Result<Void> replyFeedback(@Valid @RequestBody FeedbackReplyDTO replyDTO) {
        feedbackService.replyFeedback(replyDTO);
        return Result.success();
    }
}
