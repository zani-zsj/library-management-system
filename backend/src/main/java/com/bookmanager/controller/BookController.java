package com.bookmanager.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.bookmanager.common.Result;
import com.bookmanager.dto.BookQueryDTO;
import com.bookmanager.entity.Book;
import com.bookmanager.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

/**
 * 图书管理控制器
 * 提供图书的增删改查分页接口，符合RESTful规范
 */
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
@Validated
public class BookController {

    private final BookService bookService;

    /**
     * 分页查询图书列表
     * GET /api/books
     * 支持按书名/作者模糊搜索、按分类筛选
     *
     * @param pageNum    当前页码，默认1
     * @param pageSize   每页条数，默认10
     * @param keyword    搜索关键词（书名或作者模糊匹配）
     * @param categoryId 分类ID（可选，按分类筛选）
     * @return 分页图书数据
     */
    @GetMapping
    public Result<IPage<Book>> getBooksPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId) {
        BookQueryDTO queryDTO = new BookQueryDTO();
        queryDTO.setPageNum(pageNum);
        queryDTO.setPageSize(pageSize);
        queryDTO.setKeyword(keyword);
        queryDTO.setCategoryId(categoryId);
        IPage<Book> page = bookService.getBooksPage(queryDTO);
        return Result.success(page);
    }

    /**
     * 根据ID查询图书详情
     * GET /api/books/{id}
     *
     * @param id 图书ID
     * @return 图书信息
     */
    @GetMapping("/{id}")
    public Result<Book> getBookById(@PathVariable Long id) {
        Book book = bookService.getBookById(id);
        if (book == null) {
            return Result.error("图书不存在");
        }
        return Result.success(book);
    }

    /**
     * 新增图书
     * POST /api/books
     *
     * @param book 图书信息
     * @return 新增的图书
     */
    @PostMapping
    public Result<Book> createBook(@RequestBody @Valid Book book) {
        if (book.getName() == null || book.getName().trim().isEmpty()) {
            return Result.error("图书名称不能为空");
        }
        if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) {
            return Result.error("作者不能为空");
        }
        if (book.getCategoryId() == null) {
            return Result.error("分类ID不能为空");
        }
        Book created = bookService.createBook(book);
        return Result.success("新增成功", created);
    }

    /**
     * 编辑图书
     * PUT /api/books/{id}
     *
     * @param id   图书ID
     * @param book 图书信息
     * @return 更新后的图书
     */
    @PutMapping("/{id}")
    public Result<Book> updateBook(
            @PathVariable Long id,
            @RequestBody Book book) {
        Book updated = bookService.updateBook(id, book);
        return Result.success("更新成功", updated);
    }

    /**
     * 删除图书
     * DELETE /api/books/{id}
     *
     * @param id 图书ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return Result.success("删除成功", null);
    }
}