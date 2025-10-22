package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DishFlavorMapper {
    /**
     * 批量添加菜品口味
     * @param flavors
     */
    void addDishFlavor(List<DishFlavor> flavors);

    /**
     * 根据菜品ids删除菜品口味
     * @param ids
     */
    void deleteDishFlavorByDishId(List<Long> ids);

    /**
     * 根据菜品id查询菜品口味信息
     * @param id
     * @return
     */
    List<DishFlavor> getDishFlavorById(Long id);
}
