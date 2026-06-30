package com.bookmanager.service.impl;

import com.bookmanager.entity.BorrowRecord;
import com.bookmanager.mapper.BorrowRecordMapper;
import com.bookmanager.service.BorrowRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 借阅记录服务实现类
 * 实现借阅记录相关的业务逻辑
 */
@Service
@RequiredArgsConstructor
public class BorrowRecordServiceImpl implements BorrowRecordService {

    private final BorrowRecordMapper borrowRecordMapper;

    @Override
    public List<BorrowRecord> getAllRecords() {
        return borrowRecordMapper.findAllWithBookName();
    }

    @Override
    public BorrowRecord getRecordById(Long id) {
        return borrowRecordMapper.selectById(id);
    }

    @Override
    public List<BorrowRecord> getRecordsByUserPhone(String userPhone) {
        return borrowRecordMapper.findByUserPhone(userPhone);
    }

    @Override
    public BorrowRecord createRecord(BorrowRecord record) {
        borrowRecordMapper.insert(record);
        return record;
    }

    @Override
    public BorrowRecord updateRecord(Long id, BorrowRecord record) {
        record.setId(id);
        borrowRecordMapper.updateById(record);
        return borrowRecordMapper.selectById(id);
    }

    @Override
    public void deleteRecord(Long id) {
        borrowRecordMapper.deleteById(id);
    }
}