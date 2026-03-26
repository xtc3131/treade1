package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.CategoryCreateDTO;
import org.example.springboot.dto.command.CategoryUpdateDTO;
import org.example.springboot.dto.response.CategoryResponseDTO;
import org.example.springboot.entity.Category;
import org.example.springboot.entity.Goods;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.CategoryMapper;
import org.example.springboot.mapper.GoodsMapper;
import org.example.springboot.service.convert.CategoryConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 分类业务服务
 */
@Slf4j
@Service
public class CategoryService {

    @Resource
    private CategoryMapper categoryMapper;

    @Resource
    private GoodsMapper goodsMapper;

    /**
     * 获取启用的分类列表（用户端）
     */
    public List<CategoryResponseDTO> getEnabledCategoryList() {
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Category::getStatus, 1);
        queryWrapper.orderByAsc(Category::getSort);
        queryWrapper.orderByAsc(Category::getId);

        return categoryMapper.selectList(queryWrapper).stream()
                .map(CategoryConvert::entityToResponse)
                .toList();
    }

    /**
     * 获取所有分类列表（管理端）
     */
    public Page<CategoryResponseDTO> getAdminCategoryList(Long current, Long size, String name, Integer status) {
        Page<Category> page = new Page<>(current, size);
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();

        if (name != null && !name.trim().isEmpty()) {
            queryWrapper.like(Category::getName, name);
        }
        if (status != null) {
            queryWrapper.eq(Category::getStatus, status);
        }

        queryWrapper.orderByAsc(Category::getSort);
        queryWrapper.orderByAsc(Category::getId);

        Page<Category> categoryPage = categoryMapper.selectPage(page, queryWrapper);

        Page<CategoryResponseDTO> resultPage = new Page<>(categoryPage.getCurrent(), categoryPage.getSize(), categoryPage.getTotal());
        List<CategoryResponseDTO> records = categoryPage.getRecords().stream()
                .map(CategoryConvert::entityToResponse)
                .toList();
        resultPage.setRecords(records);
        return resultPage;
    }

    /**
     * 创建分类
     */
    @Transactional(rollbackFor = Exception.class)
    public CategoryResponseDTO createCategory(CategoryCreateDTO createDTO) {
        // 检查分类名称是否重复
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Category::getName, createDTO.getName());
        if (categoryMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException("分类名称已存在");
        }

        Category category = CategoryConvert.createDtoToEntity(createDTO);
        categoryMapper.insert(category);

        log.info("创建分类成功: id={}, name={}", category.getId(), category.getName());
        return CategoryConvert.entityToResponse(category);
    }

    /**
     * 更新分类
     */
    @Transactional(rollbackFor = Exception.class)
    public CategoryResponseDTO updateCategory(CategoryUpdateDTO updateDTO) {
        Category category = categoryMapper.selectById(updateDTO.getId());
        if (category == null) {
            throw new BusinessException("分类不存在");
        }

        // 检查分类名称是否重复（排除自身）
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Category::getName, updateDTO.getName());
        queryWrapper.ne(Category::getId, updateDTO.getId());
        if (categoryMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException("分类名称已存在");
        }

        category.setName(updateDTO.getName());
        category.setSort(updateDTO.getSort() != null ? updateDTO.getSort() : category.getSort());
        categoryMapper.updateById(category);

        log.info("更新分类成功: id={}, name={}", category.getId(), category.getName());
        return CategoryConvert.entityToResponse(category);
    }

    /**
     * 切换分类状态
     */
    @Transactional(rollbackFor = Exception.class)
    public CategoryResponseDTO toggleStatus(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }

        category.setStatus(category.getStatus() == 1 ? 0 : 1);
        categoryMapper.updateById(category);

        log.info("切换分类状态: id={}, status={}", id, category.getStatus());
        return CategoryConvert.entityToResponse(category);
    }

    /**
     * 删除分类
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }

        // 检查是否有关联物品
        LambdaQueryWrapper<Goods> goodsWrapper = new LambdaQueryWrapper<>();
        goodsWrapper.eq(Goods::getCategoryId, id);
        if (goodsMapper.selectCount(goodsWrapper) > 0) {
            throw new BusinessException("该分类下存在物品，无法删除");
        }

        categoryMapper.deleteById(id);
        log.info("删除分类成功: id={}", id);
    }
}
