package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.SetmealDishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.SetmealService;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class SetmealServiceImpl implements SetmealService {
    @Autowired
    private SetmealMapper setmealMapper;
    @Autowired
    private SetmealDishMapper setmealDishMapper;

    /**
     * 套餐分页查询
     * @param setmealPageQueryDTO
     * @return
     */
    @Override
    public PageResult getSetmealPageQuery(SetmealPageQueryDTO setmealPageQueryDTO) {
        //配置分页参数
        PageHelper.startPage(setmealPageQueryDTO.getPage(), setmealPageQueryDTO.getPageSize());
        //调用mapper并强转
        Page<SetmealVO> page = setmealMapper.getSetmealPageQuery(setmealPageQueryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 新增套餐
     * @param setmealDTO
     */
    @Override
    public void addSetmeal(SetmealDTO setmealDTO) {
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);
        //套餐默认开启
        setmeal.setStatus(StatusConstant.ENABLE);
        //调用mapper添加套餐基本信息
        log.info("setmeal: {}", setmeal);
        setmealMapper.addSetmeal(setmeal);
        //调用mapper添加套餐菜品关系信息
        //获取套餐id
        Long setmealId = setmeal.getId();
        log.info("setmealId: {}", setmealId);
        //遍历集合给每一个套餐菜品关系加上套餐id 并调用mapper添加数据
        setmealDTO.getSetmealDishes().forEach(d -> {
            d.setSetmealId(setmealId);
            setmealDishMapper.addSetmealDish(d);
        });
    }

    /**
     * 更新套餐状态
     * @param status
     * @param id
     */
    @Override
    public void updateSetmealStatus(Integer status, Long id) {
        Setmeal setmeal = Setmeal.builder()
                .id(id)
                .status(status)
                .build();
        setmealMapper.updateSetmealStatus(setmeal);
    }

    /**
     * 批量删除套餐
     * @param ids
     */
    @Override
    public void deleteSetmeal(List<Long> ids) {
        //启用的套餐不删
        ids.forEach(id -> {
            Integer setmealStatus = setmealMapper.getSetmealStatus(id);
            if(setmealStatus == StatusConstant.ENABLE) {
                throw new DeletionNotAllowedException(MessageConstant.SETMEAL_ON_SALE);
            }
        });
        //删除套餐的基本信息
        setmealMapper.deleteSetmeal(ids);
        //删除套餐菜品关系信息
        setmealDishMapper.deleteSetmealDish(ids);
    }

    /**
     * 根据id查询套餐
     * @param id
     * @return
     */
    @Override
    public SetmealVO getSetmealById(Long id) {
        //先查出套餐基本信息并赋值
        SetmealVO setmealVO = setmealMapper.getSetmealById(id);
        //再查出套餐菜品关系信息并赋值
        List<SetmealDish> setmealDishList = setmealDishMapper.getSetmealDishById(id);
        setmealVO.setSetmealDishes(setmealDishList);
        return setmealVO;
    }

    /**
     * 修改套餐
     * @param setmealDTO
     */
    @Override
    public void updateSetmeal(SetmealDTO setmealDTO) {
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);
        //修改套餐基本信息
        setmealMapper.updateSetmeal(setmeal);
        //修改套餐菜品关系信息 先删后增
        List list = new ArrayList();
        list.add(setmealDTO.getId());
        setmealDishMapper.deleteSetmealDish(list);
        setmealDTO.getSetmealDishes().forEach(d -> {
            d.setSetmealId(setmealDTO.getId());
            setmealDishMapper.addSetmealDish(d);
        });
    }

    /**
     * 根据分类id查询套餐
     * @param categoryId
     * @return
     */
    @Override
    public List<Setmeal> getSetmealByCategoryId(Long categoryId) {
        return setmealMapper.getSetmealByCategoryId(categoryId);
    }

    /**
     * 根据套餐id查询菜品
     * @param id
     * @return
     */
    @Override
    public List<DishItemVO> getDishBySetmealId(Long id) {
        List<DishItemVO> dishItemVOList = setmealMapper.getDishBySetmealId(id);
        return dishItemVOList;
    }
}
