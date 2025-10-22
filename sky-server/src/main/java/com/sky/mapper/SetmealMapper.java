package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.anno.AutoFill;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SetmealMapper {

    /**
     * 根据分类id查询套餐的数量
     * @param id
     * @return
     */
    @Select("select count(id) from setmeal where category_id = #{categoryId}")
    Integer countByCategoryId(Long id);

    /**
     * 套餐分页查询
     * @param setmealPageQueryDTO
     * @return
     */
    Page<SetmealVO> getSetmealPageQuery(SetmealPageQueryDTO setmealPageQueryDTO);

    /**
     * 新增套餐
     * @param setmeal
     */
    @AutoFill(OperationType.INSERT)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert({"insert into setmeal values (null, #{categoryId}, #{name},#{price},#{status},  #{description},#{image}, #{createTime},#{updateTime}, #{createUser},#{updateUser})"})
    void addSetmeal(Setmeal setmeal);

    /**
     * 更新套餐状态
     * @param setmeal
     */
    @AutoFill(OperationType.UPDATE)
    void updateSetmealStatus(Setmeal setmeal);

    /**
     * 根据id查询套餐状态
     * @param id
     * @return
     */
    Integer getSetmealStatus(Long id);

    /**
     * 批量删除套餐
     * @param ids
     */
    void deleteSetmeal(List<Long> ids);

    /**
     * 根据id查询套餐
     * @param id
     * @return
     */
    SetmealVO getSetmealById(Long id);

    /**
     * 修改套餐信息
     * @param setmealDTO
     */
    @AutoFill(OperationType.UPDATE)
    void updateSetmeal(Setmeal setmealDTO);

    /**
     * 根据分类id查询套餐
     * @param categoryId
     * @return
     */
    List<Setmeal> getSetmealByCategoryId(Long categoryId);

    /**
     * 根据套餐id查询菜品
     * @param id
     * @return
     */
    List<DishItemVO> getDishBySetmealId(Long id);

    /**
     * 根据状态统计
     * @param status
     * @return
     */
    Integer countByStatus(Integer status);
}