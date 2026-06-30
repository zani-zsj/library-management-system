package com.bookmanager.controller;

import com.bookmanager.common.Result;
import com.bookmanager.dto.BorrowRequestDTO;
import com.bookmanager.entity.BorrowRecord;
import com.bookmanager.service.BookService;
import com.bookmanager.service.BorrowRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 借阅管理控制器
 * 提供图书借阅、归还、借阅记录查询等接口，符合RESTful规范
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Validated
public class BorrowController {

    private final BookService bookService;
    private final BorrowRecordService borrowRecordService;

    /**
     * 借阅图书
     * POST /api/borrow
     *
     * @param request 借阅请求参数（bookId, userPhone）
     * @return 借阅结果
     */
    @PostMapping("/borrow")
    public Result<Void> borrowBook(@RequestBody @Valid BorrowRequestDTO request) {
        bookService.borrowBook(request.getBookId(), request.getUserPhone());
        return Result.success("借阅成功", null);
    }

    /**
     * 归还图书
     * POST /api/return/{bookId}
     *
     * @param bookId 图书ID
     * @return 归还结果
     */
    @PostMapping("/return/{bookId}")
    public Result<Void> returnBook(@PathVariable Long bookId) {
        bookService.returnBook(bookId);
        return Result.success("归还成功", null);
    }

    /**
     * 查询某本书的借阅记录
     * GET /api/borrow/records/{bookId}
     *
     * @param bookId 图书ID
     * @return 该书的借阅记录列表
     */
    @GetMapping("/borrow/records/{bookId}")
    public Result<List<BorrowRecord>> getBorrowRecordsByBookId(@PathVariable Long bookId) {
        List<BorrowRecord> records = borrowRecordService.getAllRecords().stream()
                .filter(r -> r.getBookId() != null && r.getBookId().equals(bookId))
                .toList();
        return Result.success(records);
    }

    /**
     * 获取所有借阅记录
     * GET /api/borrow/records
     *
     * @param userPhone 用户手机号（可选，按用户筛选）
     * @return 借阅记录列表
     */
    @GetMapping("/borrow/records")
    public Result<List<BorrowRecord>> getAllBorrowRecords(
            @RequestParam(required = false) String userPhone) {
        List<BorrowRecord> records;
        if (userPhone != null && !userPhone.trim().isEmpty()) {
            records = borrowRecordService.getRecordsByUserPhone(userPhone.trim());
        } else {
            records = borrowRecordService.getAllRecords();
        }
        return Result.success(records);
    }
}