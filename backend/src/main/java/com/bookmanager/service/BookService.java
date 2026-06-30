package com.bookmanager.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.bookmanager.dto.BookQueryDTO;
import com.bookmanager.entity.Book;

import java.util.List;

/**
 * 图书服务接口
 * 定义图书相关的业务操作
 */
public interface BookService {

    /**
     * 获取所有图书列表（包含分类名称）
     *
     * @return 图书列表
     */
    List<Book> getAllBooks();

    /**
     * 分页查询图书列表
     * 支持按书名/作者模糊搜索、按分类筛选
     *
     * @param queryDTO 查询参数
     * @return 分页图书列表
     */
    IPage<Book> getBooksPage(BookQueryDTO queryDTO);

    /**
     * 根据分类ID获取图书列表
     *
     * @param categoryId 分类ID
     * @return 该分类下的图书列表
     */
    List<Book> getBooksByCategory(Long categoryId);

    /**
     * 根据ID获取图书信息
     *
     * @param id 图书ID
     * @return 图书信息
     */
    Book getBookById(Long id);

    /**
     * 新增图书
     *
     * @param book 图书信息
     * @return 新增后的图书信息
     */
    Book createBook(Book book);

    /**
     * 更新图书信息
     *
     * @param id 图书ID
     * @param book 更新的图书信息
     * @return 更新后的图书信息
     */
    Book updateBook(Long id, Book book);

    /**
     * 删除图书
     *
     * @param id 图书ID
     */
    void deleteBook(Long id);

    /**
     * 根据关键词搜索图书（书名或作者模糊匹配）
     *
     * @param keyword 搜索关键词
     * @return 匹配的图书列表
     */
    List<Book> searchBooks(String keyword);

    /**
     * 借阅图书
     *
     * @param bookId 图书ID
     * @param userPhone 用户手机号
     */
    void borrowBook(Long bookId, String userPhone);

    /**
     * 归还图书
     *
     * @param bookId 图书ID
     */
    void returnBook(Long bookId);
}