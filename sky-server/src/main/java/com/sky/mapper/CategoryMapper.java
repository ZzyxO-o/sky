package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.anno.AutoFill;
import com.sky.entity.Category;
import java.util.List;

import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper {
    /**
     * 新增分类
     */
    @AutoFill(OperationType.INSERT)
    void addCategory(Category category);

    /**
     * 根据分类名称和分类类型查询分类
     * @param name
     * @param type
     * @return
     */
    Page<Category> getCategoryPageQuery(String name, Integer type);

    /**
     * 修改分类信息
     * @param category
     */
    @AutoFill(OperationType.UPDATE)
    void updateCategory(Category category);

    /**
     * 修改分类启用禁用信息
     * @param category
     */
    @AutoFill(OperationType.UPDATE)
    void updateCategoryStatus(Category category);

    /**
     * 根据类型查询分类
     * @param type
     * @return
     */
    List<Category> getCategoryByType(Integer type);

    /**
     * 根据id删除分类
     * @param id
     */
    void deleteCategoryById(Long id);
}
