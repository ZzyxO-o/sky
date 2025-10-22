package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.service.ShoppingCartService;
import com.sky.vo.DishVO;
import com.sky.vo.SetmealVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class ShoppingCartServiceImpl implements ShoppingCartService {
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 新增购物车信息
     * @param shoppingCartDTO
     */
    @Override
    public void addShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        //1.查询这条购物车消息并封装
        ShoppingCart  shoppingCart = shoppingCartMapper.getShoppingCart(shoppingCartDTO);
        //2.判断是否有该信息
        if (shoppingCart == null) {
            //2.1没有该购物车信息需要插入(新增) 判断是套餐还是菜品
            if (shoppingCartDTO.getSetmealId() == null) {
                //2.1.1该购物车信息是菜品
                //2.1.2根据菜品id查询菜品相关信息
                DishVO dishById = dishMapper.getDishById(shoppingCartDTO.getDishId());
                ShoppingCart newShoppingCart = new ShoppingCart();
                newShoppingCart.setName(dishById.getName());
                newShoppingCart.setImage(dishById.getImage());
                newShoppingCart.setUserId(BaseContext.getCurrentId());
                newShoppingCart.setDishId(shoppingCartDTO.getDishId());
                newShoppingCart.setDishFlavor(shoppingCartDTO.getDishFlavor());
                newShoppingCart.setNumber(1);
                newShoppingCart.setAmount(dishById.getPrice());
                newShoppingCart.setCreateTime(LocalDateTime.now());
                shoppingCartMapper.insertShoppingCart(newShoppingCart);
            }else {
                //2.2.1该购物车是套餐
                SetmealVO setmealById = setmealMapper.getSetmealById(shoppingCartDTO.getSetmealId());
                ShoppingCart newShoppingCart = new ShoppingCart();
                newShoppingCart.setName(setmealById.getName());
                newShoppingCart.setImage(setmealById.getImage());
                newShoppingCart.setUserId(BaseContext.getCurrentId());
                newShoppingCart.setSetmealId(shoppingCartDTO.getSetmealId());
                newShoppingCart.setDishFlavor(shoppingCartDTO.getDishFlavor());
                newShoppingCart.setNumber(1);
                newShoppingCart.setAmount(setmealById.getPrice());
                newShoppingCart.setCreateTime(LocalDateTime.now());
                shoppingCartMapper.insertShoppingCart(newShoppingCart);
            }
        }else {
            //2.2有这条购物车信息需要更新购物车数量信息,数量加1
            shoppingCart.setNumber(shoppingCart.getNumber() + 1);
            shoppingCartMapper.updateShoppingCartNumber(shoppingCart);
        }
    }

    /**
     * 查询购物车
     * @return
     */
    @Override
    public List<ShoppingCart> GetShoppingCart() {
        Long userId = BaseContext.getCurrentId();
        return shoppingCartMapper.getShoppingCartsByUserId(userId);
    }

    /**
     * 清空购物车
     */
    @Override
    public void deleteShoppingCart() {
        Long userId = BaseContext.getCurrentId();
        shoppingCartMapper.deleteShoppingCarts(userId);
    }

    /**
     * 删除购物车中的一个商品
     * @param shoppingCartDTO
     */
    @Override
    public void subShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        ShoppingCart shoppingCart = shoppingCartMapper.getShoppingCart(shoppingCartDTO);
        if (shoppingCart.getNumber() == 1) {
            Long id = shoppingCart.getId();
            shoppingCartMapper.deleteShoppingCart(id);
        }else {
            shoppingCart.setNumber(shoppingCart.getNumber() - 1);
            shoppingCartMapper.updateShoppingCartNumber(shoppingCart);
        }
    }
}
