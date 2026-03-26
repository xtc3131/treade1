package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.CategoryCreateDTO;
import org.example.springboot.dto.command.CategoryUpdateDTO;
import org.example.springboot.dto.response.CategoryResponseDTO;
import org.example.springboot.service.CategoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类控制器
 */
@Tag(name = "分类管理")
@Slf4j
@RestController
@RequestMapping("/category")
public class CategoryController {

    @Resource
    private CategoryService categoryService;

    // ==================== 用户端接口 ====================

    @Operation(summary = "获取启用的分类列表（用户端）")
    @GetMapping("/list")
    public Result<List<CategoryResponseDTO>> getEnabledCategoryList() {
        log.info("获取启用的分类列表");
        List<CategoryResponseDTO> result = categoryService.getEnabledCategoryList();
        return Result.success(result);
    }

    // ==================== 管理端接口 ====================

    @Operation(summary = "获取所有分类列表（管理端）")
    @GetMapping("/admin/list")
    public Result<Page<CategoryResponseDTO>> getAdminCategoryList(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "分类名称") @RequestParam(required = false) String name,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        log.info("管理端获取分类列表: current={}, size={}, name={}, status={}", current, size, name, status);
        Page<CategoryResponseDTO> result = categoryService.getAdminCategoryList(current, size, name, status);
        return Result.success(result);
    }

    @Operation(summary = "新增分类（管理端）")
    @PostMapping("/admin")
    public Result<CategoryResponseDTO> createCategory(@Valid @RequestBody CategoryCreateDTO createDTO) {
        log.info("新增分类: name={}", createDTO.getName());
        CategoryResponseDTO result = categoryService.createCategory(createDTO);
        return Result.success(result);
    }

    @Operation(summary = "更新分类（管理端）")
    @PutMapping("/admin/{id}")
    public Result<CategoryResponseDTO> updateCategory(
            @Parameter(description = "分类ID") @PathVariable Long id,
            @Valid @RequestBody CategoryUpdateDTO updateDTO) {
        updateDTO.setId(id);
        log.info("更新分类: id={}, name={}", id, updateDTO.getName());
        CategoryResponseDTO result = categoryService.updateCategory(updateDTO);
        return Result.success(result);
    }

    @Operation(summary = "切换分类状态（管理端）")
    @PutMapping("/admin/{id}/status")
    public Result<CategoryResponseDTO> toggleCategoryStatus(
            @Parameter(description = "分类ID") @PathVariable Long id) {
        log.info("切换分类状态: id={}", id);
        CategoryResponseDTO result = categoryService.toggleStatus(id);
        return Result.success(result);
    }

    @Operation(summary = "删除分类（管理端）")
    @DeleteMapping("/admin/{id}")
    public Result<Void> deleteCategory(
            @Parameter(description = "分类ID") @PathVariable Long id) {
        log.info("删除分类: id={}", id);
        categoryService.deleteCategory(id);
        return Result.success(null);
    }
}
