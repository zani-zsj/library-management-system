package com.bookmanager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 图书实体类
 * 对应数据库表：books
 */
@Data
@TableName("books")
public class Book implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 图书ID，主键，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 图书名称
     */
    @TableField("name")
    private String name;

    /**
     * 作者
     */
    @TableField("author")
    private String author;

    /**
     * 分类ID，外键关联categories表
     */
    @TableField("category_id")
    private Long categoryId;

    /**
     * 分类名称（非数据库字段，用于联表查询展示）
     */
    @TableField(exist = false)
    private String categoryName;

    /**
     * 封面图链接
     */
    @TableField("cover_url")
    private String coverUrl;

    /**
     * 图书状态：0-在库，1-已借出
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;
}