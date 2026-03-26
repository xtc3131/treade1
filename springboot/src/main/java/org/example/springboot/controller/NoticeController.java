package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.NoticeCreateDTO;
import org.example.springboot.dto.command.NoticeUpdateDTO;
import org.example.springboot.dto.response.NoticeResponseDTO;
import org.example.springboot.service.NoticeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 公告控制器
 */
@Slf4j
@RestController
@RequestMapping("/notice")
@Tag(name = "公告管理")
public class NoticeController {

    @Resource
    private NoticeService noticeService;

    /**
     * 获取已发布公告列表（前台）
     */
    @Operation(summary = "获取已发布公告列表")
    @GetMapping("/list")
    public Result<List<NoticeResponseDTO>> getPublishedList() {
        List<NoticeResponseDTO> list = noticeService.getPublishedList();
        return Result.success(list);
    }

    /**
     * 获取公告详情
     */
    @Operation(summary = "获取公告详情")
    @GetMapping("/detail/{id}")
    public Result<NoticeResponseDTO> getDetail(
            @Parameter(description = "公告ID") @PathVariable Long id) {
        NoticeResponseDTO detail = noticeService.getDetail(id);
        return Result.success(detail);
    }

    /**
     * 分页查询公告（管理端）
     */
    @Operation(summary = "分页查询公告")
    @GetMapping("/page")
    public Result<Page<NoticeResponseDTO>> getPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "标题") @RequestParam(required = false) String title,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        log.info("分页查询公告: current={}, size={}, title={}, status={}", current, size, title, status);
        Page<NoticeResponseDTO> page = noticeService.getPage(current, size, title, status);
        return Result.success(page);
    }

    /**
     * 新增公告
     */
    @Operation(summary = "新增公告")
    @PostMapping("/add")
    public Result<Void> create(@Valid @RequestBody NoticeCreateDTO dto) {
        log.info("新增公告: {}", dto);
        noticeService.create(dto);
        return Result.success();
    }

    /**
     * 更新公告
     */
    @Operation(summary = "更新公告")
    @PutMapping("/update")
    public Result<Void> update(@Valid @RequestBody NoticeUpdateDTO dto) {
        log.info("更新公告: {}", dto);
        noticeService.update(dto);
        return Result.success();
    }

    /**
     * 切换公告状态
     */
    @Operation(summary = "切换公告状态")
    @PutMapping("/status/{id}")
    public Result<Void> toggleStatus(
            @Parameter(description = "公告ID") @PathVariable Long id) {
        log.info("切换公告状态: id={}", id);
        noticeService.toggleStatus(id);
        return Result.success();
    }

    /**
     * 删除公告
     */
    @Operation(summary = "删除公告")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "公告ID") @PathVariable Long id) {
        log.info("删除公告: id={}", id);
        noticeService.delete(id);
        return Result.success();
    }
}
