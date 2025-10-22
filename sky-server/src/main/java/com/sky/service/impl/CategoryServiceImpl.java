package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.CategoryService;
import java.util.List;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CategoryServiceImpl implements CategoryService {
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 新增分类
     * @param categoryDTO
     */
    @Override
    public void addCategory(CategoryDTO categoryDTO) {
        //补充信息
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);
        //status默认开启
        category.setStatus(StatusConstant.ENABLE);
        //使用公共字段自动填充逻辑
//        //创建时间
//        category.setCreateTime(LocalDateTime.now());
//        //修改时间
//        category.setUpdateTime(LocalDateTime.now());
//        //创建用户
//        category.setCreateUser(BaseContext.getCurrentId());
//        //修改用户
//        category.setUpdateUser(BaseContext.getCurrentId());
        //调用mapper
        categoryMapper.addCategory(category);
    }

    /**
     * 分类分页查询
     * @param categoryPageQueryDTO
     * @return
     */
    @Override
    public PageResult getCategoryPageQuery(CategoryPageQueryDTO categoryPageQueryDTO) {
        //配置分页参数
        PageHelper.startPage(categoryPageQueryDTO.getPage(), categoryPageQueryDTO.getPageSize());
        //调用mapper 强转返回类型
        Page<Category> page = categoryMapper.getCategoryPageQuery(categoryPageQueryDTO.getName(), categoryPageQueryDTO.getType());
        //封装PageResult对象并返回
        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 修改分类信息
     * @param categoryDTO
     */
    @Override
    public void updateCategory(CategoryDTO categoryDTO) {
        //补充信息
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);
        //使用公共字段自动填充
//        category.setUpdateTime(LocalDateTime.now());
//        category.setUpdateUser(BaseContext.getCurrentId());
        //调用mapper
        categoryMapper.updateCategory(category);
    }

    /**
     * 修改分类启用禁用信息
     * @param status
     * @param id
     */
    @Override
    public void updateCategoryStatus(Integer status, Long id) {
        //补充信息
        Category category = Category.builder()
                .id(id)
                .status(status)
//                .updateTime(LocalDateTime.now())
//                .updateUser(BaseContext.getCurrentId())
                .build();
        //调用mapper
        categoryMapper.updateCategoryStatus(category);
    }

    /**
     * 根据类型查询分类
     * @param type
     * @return
     */
    @Override
    public List<Category> getCategoryByType(Integer type) {
        //调用mapper
        List<Category> categoryList = categoryMapper.getCategoryByType(type);
        return categoryList;
    }

    /**
     * 根据id删除分类
     */
    @Override
    public void deleteCategoryById(Long id) {
        //查询当前分类是否关联了菜品，如果关联了就抛出业务异常
        Integer count = dishMapper.countByCategoryId(id);
        if(count > 0){
            //当前分类下有菜品，不能删除
            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_DISH);
        }

        //查询当前分类是否关联了套餐，如果关联了就抛出业务异常
        count = setmealMapper.countByCategoryId(id);
        if(count > 0){
            //当前分类下有菜品，不能删除
            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_SETMEAL);
        }

        //删除分类数据
        categoryMapper.deleteCategoryById(id);
    }


}
