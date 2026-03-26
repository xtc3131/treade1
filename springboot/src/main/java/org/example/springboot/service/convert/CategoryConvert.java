package org.example.springboot.service.convert;

import org.example.springboot.dto.command.CategoryCreateDTO;
import org.example.springboot.dto.response.CategoryResponseDTO;
import org.example.springboot.entity.Category;

/**
 * 分类对象转换工具类
 */
public class CategoryConvert {

    /**
     * 创建DTO转实体
     */
    public static Category createDtoToEntity(CategoryCreateDTO dto) {
        Category category = new Category();
        category.setName(dto.getName());
        category.setSort(dto.getSort() != null ? dto.getSort() : 0);
        category.setStatus(1); // 默认启用
        return category;
    }

    /**
     * 实体转响应DTO
     */
    public static CategoryResponseDTO entityToResponse(Category category) {
        CategoryResponseDTO dto = new CategoryResponseDTO();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setSort(category.getSort());
        dto.setStatus(category.getStatus());
        dto.setStatusDesc(category.getStatus() == 1 ? "启用" : "禁用");
        dto.setCreateTime(category.getCreateTime());
        return dto;
    }
}
