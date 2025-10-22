package com.sky.controller.user;

import com.sky.entity.Setmeal;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.service.SetmealService;
import com.sky.vo.DishItemVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("userSetmealController")
@RequestMapping("/user/setmeal")
@Slf4j
public class SetmealController {
    @Autowired
    private SetmealService setmealService;

    /**
     * 根据分类id查询套餐
     * @param categoryId
     * @return
     */
    //springCache使用@Cacheable先查缓存 命中直接返回 否则调用方法并将缓存值存入缓存
    @Cacheable(cacheNames = "setmeal", key = "#categoryId")
    @GetMapping("/list")
    public Result getSetmealByCategoryId(Long categoryId){
        log.info("根据分类id查询套餐id:{}",categoryId);
        List<Setmeal> setmealList = setmealService.getSetmealByCategoryId(categoryId);
        return Result.success(setmealList);
    }

    /**
     * 根据套餐id查询包含的菜品
     * @param id
     * @return
     */
    @GetMapping("/dish/{id}")
    public Result getDishBySetmealId(@PathVariable Long id){
        log.info("根据套餐id查询包含的菜品:id={}",id);
        List<DishItemVO> dishItemVOList = setmealService.getDishBySetmealId(id);
        return Result.success(dishItemVOList);
    }
}
