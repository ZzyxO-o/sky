package com.sky.mapper;

import com.sky.entity.SetmealDish;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SetmealDishMapper {
    /**
     * 根据菜品id查询是否关联套餐
     * @param ids
     * @return
     */
    Integer countByDishId(List<Long> ids);

    /**
     * 添加套餐菜品关系数据
     * @param d
     */
    void addSetmealDish(SetmealDish d);

    /**
     * 批量删除套餐菜品关系
     * @param ids
     */
    void deleteSetmealDish(List<Long> ids);

    /**
     * 根据套餐id查询套餐菜品关系信息
     * @param id
     * @return
     */
    List<SetmealDish> getSetmealDishById(Long id);

}
