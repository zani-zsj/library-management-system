package com.bookmanager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 借阅记录实体类
 * 对应数据库表：borrow_records
 */
@Data
@TableName("borrow_records")
public class BorrowRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 借阅记录ID，主键，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 图书ID，外键关联books表
     */
    @TableField("book_id")
    private Long bookId;

    /**
     * 图书名称（非数据库字段，用于联表查询展示）
     */
    @TableField(exist = false)
    private String bookName;

    /**
     * 用户手机号，用于标识借阅人
     */
    @TableField("user_phone")
    private String userPhone;

    /**
     * 借阅时间
     */
    @TableField("borrow_time")
    private LocalDateTime borrowTime;

    /**
     * 归还时间，为null表示未归还
     */
    @TableField("return_time")
    private LocalDateTime returnTime;
}