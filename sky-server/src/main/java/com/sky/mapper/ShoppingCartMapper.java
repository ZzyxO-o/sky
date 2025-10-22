package com.sky.mapper;

import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ShoppingCartMapper {


    /**
     * 根据用户id查询购物车消息
     * @param userId
     * @return
     */
    List<ShoppingCart>  getShoppingCartsByUserId(Long userId);

    /**
     * 查询菜品或套餐id购物车信息
     * @param shoppingCartDTO
     * @return
     */
    ShoppingCart getShoppingCart(ShoppingCartDTO shoppingCartDTO);

    /**
     *添加购物车信息
     * @param newShoppingCart
     */
    void insertShoppingCart(ShoppingCart newShoppingCart);

    /**
     * 根据id更新购物车菜品/套餐数量
     * @param shoppingCart
     */
    void updateShoppingCartNumber(ShoppingCart shoppingCart);

    /**
     * 根据用户id清空购物车
     * @param userId
     */
    void deleteShoppingCarts(Long userId);

    /**
     * 根据id删除数量为0的购物车信息
     */
    void deleteShoppingCart(Long id);
}
