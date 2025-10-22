package com.sky.controller.user;

import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("userDishController")
@RequestMapping("/user/dish")
@Slf4j
public class DishController {
    @Autowired
    private DishService dishService;
    @Autowired
    private RedisTemplate redisTemplate;

    @GetMapping("/list")
    public Result getDishByCategoryId(Long categoryId){
        String key = "dish_" + categoryId;
        //缓存优化
        //查询mysql数据库前先判断redis缓存中是否存在数据
        List<DishVO> list = (List<DishVO>) redisTemplate.opsForValue().get(key);
        if(list != null && list.size() > 0){
            return Result.success(list);
        }
        //如果没有缓存查询mysql数据库
        //TODO 没有启用的菜品不查
        log.info("根据分类id查询菜品:categoryId={}", categoryId);
        List<DishVO> dishVOList = dishService.getDishByCategoryIdForUser(categoryId);
        //将mysql查询到的数据存入缓存中
        redisTemplate.opsForValue().set(key, dishVOList);
        return Result.success(dishVOList);
    }
}
