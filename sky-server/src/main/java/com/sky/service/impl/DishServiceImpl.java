package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.entity.SetmealDish;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishItemVO;
import com.sky.vo.DishVO;
import com.sky.vo.SetmealVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class DishServiceImpl implements DishService {
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    @Autowired
    private SetmealDishMapper setmealDishMapper;

    /**
     * 新增菜品 涉及到多张表 增删改开启事务
     * @param dishDTO
     */
    @Transactional
    @Override
    public void addDish(DishDTO dishDTO) {
        //1.添加基本信息到菜品表
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        dishMapper.addDish(dish);
        //2.添加口味信息到口味表
        //2.1添加对应的菜品id
        Long dishId = dish.getId();
        log.info("dishId:{}", dishId);
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && flavors.size() > 0) {
            flavors.forEach(flavor -> {
                flavor.setDishId(dishId);
            });
            //2.2调用mapper
            dishFlavorMapper.addDishFlavor(flavors);
        }
    }

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    @Override
    public PageResult getDishPageQuery(DishPageQueryDTO dishPageQueryDTO) {
        //设置分页参数
        PageHelper.startPage(dishPageQueryDTO.getPage(), dishPageQueryDTO.getPageSize());
        //调用mapper并强转
        Page<DishVO> page = dishMapper.getDishPageQuery(dishPageQueryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 删除菜品
     * @param ids
     */
    @Transactional
    @Override
    public void deleteDish(List<Long> ids) {
        //1.检查菜品是否起售
        ids.forEach(id -> {
            Integer dishStatus = dishMapper.getDishStatusById(id);
            if (dishStatus == StatusConstant.ENABLE) {
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        });
        //2.检查菜品是否被套餐关联
         Integer count = setmealDishMapper.countByDishId(ids);
         if (count > 0) {
             throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
         }
        //3.删除菜品基本信息
        dishMapper.deleteDish(ids);
        //4.删除菜品后关联得口味数据也需要删除掉
        dishFlavorMapper.deleteDishFlavorByDishId(ids);
    }

    /**
     * 更新菜品状态
     * @param status
     * @param id
     */
    @Override
    public void updateDishStatus(Integer status, Long id) {
        Dish dish = Dish.builder()
                .status(status)
                .id(id)
                .build();
        dishMapper.updateDishStatus(dish);
    }

    /**
     * 根据id查询菜品
     * @param id
     * @return
     */
    @Override
    public DishVO getDishById(Long id) {
        //菜品基本信息
        DishVO dishVO = dishMapper.getDishById(id);
        //菜品口味信息
        dishVO.setFlavors(dishFlavorMapper.getDishFlavorById(id));
        return dishVO;
    }

    /**
     * 修改菜品
     * @param dishDTO
     */
    @Transactional
    @Override
    public void updateDish(DishDTO dishDTO) {
        //修改菜品基本信息
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        dishMapper.updateDish(dish);
        //修改菜品口味信息
        //先删后增
        List<Long> list = new ArrayList<>();
        list.add(dish.getId());
        dishFlavorMapper.deleteDishFlavorByDishId(list);

        if (dishDTO.getFlavors().size() > 0) {
            //给口味集合添加上菜品id
            Long dishId = dish.getId();
            dishDTO.getFlavors().forEach(flavor -> {
                flavor.setDishId(dishId);
            });
            dishFlavorMapper.addDishFlavor(dishDTO.getFlavors());
        }
    }

    /**
     * 根据分类id查询菜品 管理端
     * @param categoryId
     * @return
     */
    @Override
    public List<Dish> getDishByCategoryIdForAdmin(Long categoryId) {
        return dishMapper.getDishByCategoryId(categoryId);
    }

    /**
     * 根据分类id查询菜品 用户端
     * @param categoryId
     * @return
     */
    @Override
    public List<DishVO> getDishByCategoryIdForUser(Long categoryId) {
        //查出菜品表基本信息并封装
        List<Dish> dishList = dishMapper.getDishByCategoryId(categoryId);

        List<DishVO> dishVOList = dishList.stream().map(dish -> {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(dish, dishVO);
            return dishVO;
        }).collect(Collectors.toList());

        dishVOList.forEach(dishVO -> {
            //查出菜品口味信息并封装
            dishVO.setFlavors(dishFlavorMapper.getDishFlavorById(dishVO.getId()));
        });
        return dishVOList;
    }
}
