package com.bookmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bookmanager.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 图书数据访问层接口
 * 继承MyBatis-Plus的BaseMapper，自动拥有CRUD等常用方法
 */
@Mapper
public interface BookMapper extends BaseMapper<Book> {

    /**
     * 根据关键词搜索图书（书名或作者模糊匹配）
     * 联表查询分类名称
     *
     * @param keyword 搜索关键词
     * @return 图书列表（包含分类名称）
     */
    @Select("SELECT b.*, c.name AS category_name FROM books b " +
            "LEFT JOIN categories c ON b.category_id = c.id " +
            "WHERE b.name LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.author LIKE CONCAT('%', #{keyword}, '%')")
    List<Book> searchBooks(@Param("keyword") String keyword);

    /**
     * 查询所有图书，联表查询分类名称
     *
     * @return 图书列表（包含分类名称）
     */
    @Select("SELECT b.*, c.name AS category_name FROM books b " +
            "LEFT JOIN categories c ON b.category_id = c.id")
    List<Book> findAllWithCategory();

    /**
     * 根据分类ID查询图书，联表查询分类名称
     *
     * @param categoryId 分类ID
     * @return 该分类下的图书列表（包含分类名称）
     */
    @Select("SELECT b.*, c.name AS category_name FROM books b " +
            "LEFT JOIN categories c ON b.category_id = c.id " +
            "WHERE b.category_id = #{categoryId}")
    List<Book> findByCategoryId(@Param("categoryId") Long categoryId);
}