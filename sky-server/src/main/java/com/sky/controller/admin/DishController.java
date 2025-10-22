package com.sky.controller.admin;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.result.Result;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@Slf4j
@RequestMapping("admin/dish")
@RestController
public class DishController {
    @Autowired
    private DishService dishService;
    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 新增菜品
     * @param dishDTO
     * @return
     */
    @PostMapping
    public Result addDish(@RequestBody DishDTO dishDTO){
        log.info("新增菜品:{}", dishDTO);
        dishService.addDish(dishDTO);

        //缓存优化--清理缓存
        redisTemplate.delete("dish_" + dishDTO.getCategoryId());

        return Result.success();
    }

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    @GetMapping("/page")
    public Result getDishPageQuery(DishPageQueryDTO dishPageQueryDTO){
        log.info("菜品分页查询:{}", dishPageQueryDTO);
        PageResult pageResult = dishService.getDishPageQuery(dishPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 删除菜品
     * @param ids
     * @return
     */
    @DeleteMapping
    public Result deleteDish(@RequestParam List<Long> ids){
        log.info("删除菜品ids:{}", ids);
        dishService.deleteDish(ids);
        //缓存优化--清理缓存 将菜品缓存全部删除
        Set keys = redisTemplate.keys("*dish_*");
        redisTemplate.delete(keys);
        return Result.success();
    }

    /**
     * 更新菜品状态
     * @param status
     * @param id
     * @return
     */
    @PostMapping("/status/{status}")
    public Result updateDishStatus(@PathVariable Integer status, Long id){
        log.info("更新菜品状态status:{},id:{}", status,id);
        dishService.updateDishStatus(status, id);
        //缓存优化--清理缓存 将菜品缓存全部删除
        Set keys = redisTemplate.keys("*dish_*");
        redisTemplate.delete(keys);
        return Result.success();
    }

    /**
     * 根据id查询菜品
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    public Result getDishById(@PathVariable Long id){
        log.info("根据id查询菜品id:{}", id);
        DishVO dishVO = dishService.getDishById(id);
        return Result.success(dishVO);
    }

    /**
     * 修改菜品
     * @param dishDTO
     * @return
     */
    @PutMapping
    public Result updateDish(@RequestBody DishDTO dishDTO){
        log.info("修改菜品dishDTO:{}", dishDTO);
        dishService.updateDish(dishDTO);
        //缓存优化--清理缓存 将菜品缓存全部删除
        Set keys = redisTemplate.keys("*dish_*");
        redisTemplate.delete(keys);
        return Result.success();
    }

    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    public Result getDishByCategoryId(Long categoryId){
        log.info("根据分类id查询菜品:categoryId:{}", categoryId);
        List<Dish> dishList = dishService.getDishByCategoryIdForAdmin(categoryId);
        return Result.success(dishList);
    }
}
