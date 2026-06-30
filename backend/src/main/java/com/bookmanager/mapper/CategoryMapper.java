package com.bookmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bookmanager.entity.Category;
import org.apache.ibatis.annotations.Mapper;

/**
 * 分类数据访问层接口
 * 继承MyBatis-Plus的BaseMapper，自动拥有CRUD等常用方法
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}