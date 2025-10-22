package com.sky.service;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.vo.DishItemVO;
import com.sky.vo.DishVO;

import java.util.List;

public interface DishService {
    /**
     * 新增菜品
     * @param dishDTO
     */
    void addDish(DishDTO dishDTO);

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    PageResult getDishPageQuery(DishPageQueryDTO dishPageQueryDTO);

    /**
     * 删除菜品
     * @param ids
     */
    void deleteDish(List<Long> ids);

    /**
     * 更新菜品状态
     * @param status
     * @param id
     */
    void updateDishStatus(Integer status, Long id);

    /**
     * 根据id查询菜品
     * @param id
     * @return
     */
    DishVO getDishById(Long id);

    /**
     * 修改菜品
     * @param dishDTO
     */
    void updateDish(DishDTO dishDTO);

    /**
     * 根据分类id查询菜品 管理端
     * @param categoryId
     * @return
     */
    List<Dish> getDishByCategoryIdForAdmin(Long categoryId);

    /**
     * 根据分类id查询菜品 用户端
     * @param categoryId
     * @return
     */
    List<DishVO> getDishByCategoryIdForUser(Long categoryId);
}
