package com.bookmanager.controller;

import com.bookmanager.common.Result;
import com.bookmanager.entity.Category;
import com.bookmanager.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 分类管理控制器
 * 提供分类的增删查接口，符合RESTful规范
 */
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * 查询所有分类列表
     * GET /api/categories
     *
     * @return 分类列表
     */
    @GetMapping
    public Result<List<Category>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        return Result.success(categories);
    }

    /**
     * 根据ID查询分类详情
     * GET /api/categories/{id}
     *
     * @param id 分类ID
     * @return 分类信息
     */
    @GetMapping("/{id}")
    public Result<Category> getCategoryById(@PathVariable Long id) {
        Category category = categoryService.getCategoryById(id);
        if (category == null) {
            return Result.error("分类不存在");
        }
        return Result.success(category);
    }

    /**
     * 新增分类
     * POST /api/categories
     *
     * @param data 分类信息（name）
     * @return 新增的分类
     */
    @PostMapping
    public Result<Category> createCategory(@RequestBody Map<String, String> data) {
        String name = data.get("name");
        if (name == null || name.trim().isEmpty()) {
            return Result.error("分类名称不能为空");
        }
        Category category = new Category();
        category.setName(name.trim());
        Category created = categoryService.createCategory(category);
        return Result.success("新增成功", created);
    }

    /**
     * 删除分类
     * DELETE /api/categories/{id}
     *
     * @param id 分类ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success("删除成功", null);
    }
}