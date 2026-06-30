package com.bookmanager.service;

import com.bookmanager.entity.Category;

import java.util.List;

/**
 * 分类服务接口
 * 定义分类相关的业务操作
 */
public interface CategoryService {

    /**
     * 获取所有分类列表
     *
     * @return 分类列表
     */
    List<Category> getAllCategories();

    /**
     * 根据ID获取分类信息
     *
     * @param id 分类ID
     * @return 分类信息
     */
    Category getCategoryById(Long id);

    /**
     * 新增分类
     *
     * @param category 分类信息
     * @return 新增后的分类信息
     */
    Category createCategory(Category category);

    /**
     * 更新分类信息
     *
     * @param id 分类ID
     * @param category 更新的分类信息
     * @return 更新后的分类信息
     */
    Category updateCategory(Long id, Category category);

    /**
     * 删除分类
     *
     * @param id 分类ID
     */
    void deleteCategory(Long id);
}