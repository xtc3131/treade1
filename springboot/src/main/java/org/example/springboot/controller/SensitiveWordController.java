package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.SensitiveWordBatchDTO;
import org.example.springboot.dto.response.SensitiveWordResponseDTO;
import org.example.springboot.service.SensitiveWordService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 敏感词管理控制器
 */
@Tag(name = "敏感词管理")
@Slf4j
@RestController
@RequestMapping("/sensitive-word")
public class SensitiveWordController {

    @Resource
    private SensitiveWordService sensitiveWordService;

    @Operation(summary = "分页查询敏感词")
    @GetMapping("/page")
    public Result<Page<SensitiveWordResponseDTO>> getPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword) {
        log.info("分页查询敏感词: current={}, size={}, keyword={}", current, size, keyword);
        Page<SensitiveWordResponseDTO> page = sensitiveWordService.getPage(current, size, keyword);
        return Result.success(page);
    }

    @Operation(summary = "获取所有敏感词")
    @GetMapping("/list")
    public Result<List<SensitiveWordResponseDTO>> getAll() {
        log.info("获取所有敏感词");
        List<SensitiveWordResponseDTO> list = sensitiveWordService.getAll();
        return Result.success(list);
    }

    @Operation(summary = "添加敏感词")
    @PostMapping
    public Result<Long> addWord(@RequestBody Map<String, String> params) {
        String word = params.get("word");
        log.info("添加敏感词: {}", word);
        Long id = sensitiveWordService.addWord(word);
        return Result.success(id);
    }

    @Operation(summary = "批量添加敏感词")
    @PostMapping("/batch")
    public Result<Integer> batchAdd(@RequestBody SensitiveWordBatchDTO batchDTO) {
        log.info("批量添加敏感词: count={}", batchDTO.getWords() != null ? batchDTO.getWords().size() : 0);
        int count = sensitiveWordService.batchAdd(batchDTO);
        return Result.success(count);
    }

    @Operation(summary = "删除敏感词")
    @DeleteMapping("/{id}")
    public Result<Void> deleteWord(@PathVariable Long id) {
        log.info("删除敏感词: id={}", id);
        sensitiveWordService.deleteWord(id);
        return Result.success();
    }

    @Operation(summary = "批量删除敏感词")
    @DeleteMapping("/batch")
    public Result<Integer> batchDelete(@RequestBody List<Long> ids) {
        log.info("批量删除敏感词: ids={}", ids);
        int count = sensitiveWordService.batchDelete(ids);
        return Result.success(count);
    }
}
