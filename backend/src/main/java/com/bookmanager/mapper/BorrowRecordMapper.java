package com.bookmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bookmanager.entity.BorrowRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 借阅记录数据访问层接口
 * 继承MyBatis-Plus的BaseMapper，自动拥有CRUD等常用方法
 */
@Mapper
public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {

    /**
     * 根据图书ID查询当前正在借阅的记录（未归还）
     * 联表查询图书名称
     *
     * @param bookId 图书ID
     * @return 正在借阅的记录（包含图书名称）
     */
    @Select("SELECT br.*, b.name AS book_name FROM borrow_records br " +
            "LEFT JOIN books b ON br.book_id = b.id " +
            "WHERE br.book_id = #{bookId} AND br.return_time IS NULL")
    BorrowRecord findActiveBorrowByBookId(@Param("bookId") Long bookId);

    /**
     * 根据用户手机号查询借阅记录
     * 联表查询图书名称
     *
     * @param userPhone 用户手机号
     * @return 该用户的借阅记录列表（包含图书名称）
     */
    @Select("SELECT br.*, b.name AS book_name FROM borrow_records br " +
            "LEFT JOIN books b ON br.book_id = b.id " +
            "WHERE br.user_phone = #{userPhone}")
    List<BorrowRecord> findByUserPhone(@Param("userPhone") String userPhone);

    /**
     * 查询所有借阅记录
     * 联表查询图书名称
     *
     * @return 所有借阅记录列表（包含图书名称）
     */
    @Select("SELECT br.*, b.name AS book_name FROM borrow_records br " +
            "LEFT JOIN books b ON br.book_id = b.id " +
            "ORDER BY br.borrow_time DESC")
    List<BorrowRecord> findAllWithBookName();
}