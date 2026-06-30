package com.bookmanager.service;

import com.bookmanager.entity.BorrowRecord;

import java.util.List;

/**
 * 借阅记录服务接口
 * 定义借阅记录相关的业务操作
 */
public interface BorrowRecordService {

    /**
     * 获取所有借阅记录（包含图书名称）
     *
     * @return 借阅记录列表
     */
    List<BorrowRecord> getAllRecords();

    /**
     * 根据ID获取借阅记录详情
     *
     * @param id 借阅记录ID
     * @return 借阅记录详情
     */
    BorrowRecord getRecordById(Long id);

    /**
     * 根据用户手机号查询借阅记录
     *
     * @param userPhone 用户手机号
     * @return 该用户的借阅记录列表
     */
    List<BorrowRecord> getRecordsByUserPhone(String userPhone);

    /**
     * 新增借阅记录
     *
     * @param record 借阅记录信息
     * @return 新增后的借阅记录
     */
    BorrowRecord createRecord(BorrowRecord record);

    /**
     * 更新借阅记录
     *
     * @param id 借阅记录ID
     * @param record 更新的借阅记录信息
     * @return 更新后的借阅记录
     */
    BorrowRecord updateRecord(Long id, BorrowRecord record);

    /**
     * 删除借阅记录
     *
     * @param id 借阅记录ID
     */
    void deleteRecord(Long id);
}