package com.bookmanager.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 图书查询参数DTO
 * 用于接收分页查询图书的请求参数
 */
@Data
public class BookQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 当前页码，默认第1页
     */
    private Integer pageNum = 1;

    /**
     * 每页条数，默认10条
     */
    private Integer pageSize = 10;

    /**
     * 搜索关键词（书名或作者模糊匹配）
     */
    private String keyword;

    /**
     * 分类ID（可选，按分类筛选）
     */
    private Long categoryId;
}