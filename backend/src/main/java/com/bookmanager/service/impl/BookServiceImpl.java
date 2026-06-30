package com.bookmanager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookmanager.dto.BookQueryDTO;
import com.bookmanager.entity.Book;
import com.bookmanager.entity.BorrowRecord;
import com.bookmanager.mapper.BookMapper;
import com.bookmanager.mapper.BorrowRecordMapper;
import com.bookmanager.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 图书服务实现类
 * 实现图书相关的业务逻辑，包括CRUD、借阅和归还操作
 */
@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookMapper bookMapper;
    private final BorrowRecordMapper borrowRecordMapper;

    @Override
    public List<Book> getAllBooks() {
        return bookMapper.findAllWithCategory();
    }

    @Override
    public IPage<Book> getBooksPage(BookQueryDTO queryDTO) {
        Page<Book> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();

        if (queryDTO.getCategoryId() != null) {
            wrapper.eq(Book::getCategoryId, queryDTO.getCategoryId());
        }

        if (StringUtils.hasText(queryDTO.getKeyword())) {
            String keyword = queryDTO.getKeyword().trim();
            wrapper.and(w -> w.like(Book::getName, keyword).or().like(Book::getAuthor, keyword));
        }

        wrapper.orderByDesc(Book::getCreateTime);

        return bookMapper.selectPage(page, wrapper);
    }

    @Override
    public List<Book> getBooksByCategory(Long categoryId) {
        return bookMapper.findByCategoryId(categoryId);
    }

    @Override
    public Book getBookById(Long id) {
        return bookMapper.selectById(id);
    }

    @Override
    public Book createBook(Book book) {
        book.setStatus(0);
        bookMapper.insert(book);
        return bookMapper.selectById(book.getId());
    }

    @Override
    public Book updateBook(Long id, Book book) {
        book.setId(id);
        book.setUpdateTime(LocalDateTime.now());
        bookMapper.updateById(book);
        return bookMapper.selectById(id);
    }

    @Override
    public void deleteBook(Long id) {
        bookMapper.deleteById(id);
    }

    @Override
    public List<Book> searchBooks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllBooks();
        }
        return bookMapper.searchBooks(keyword.trim());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void borrowBook(Long bookId, String userPhone) {
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        if (book.getStatus() != 0) {
            throw new RuntimeException("图书已借出");
        }

        book.setStatus(1);
        book.setUpdateTime(LocalDateTime.now());
        bookMapper.updateById(book);

        BorrowRecord record = new BorrowRecord();
        record.setBookId(bookId);
        record.setUserPhone(userPhone);
        record.setBorrowTime(LocalDateTime.now());
        borrowRecordMapper.insert(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnBook(Long bookId) {
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        if (book.getStatus() != 1) {
            throw new RuntimeException("图书未借出");
        }

        book.setStatus(0);
        book.setUpdateTime(LocalDateTime.now());
        bookMapper.updateById(book);

        BorrowRecord record = borrowRecordMapper.findActiveBorrowByBookId(bookId);
        if (record != null) {
            record.setReturnTime(LocalDateTime.now());
            borrowRecordMapper.updateById(record);
        }
    }
}