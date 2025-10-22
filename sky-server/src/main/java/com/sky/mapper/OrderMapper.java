package com.sky.mapper;

import com.sky.dto.GoodsSalesDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import com.sky.vo.OrderVO;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {
    /**
     * 插入订单数据
     * @param order
     */
    void insert(Orders order);

    /**
     * 根据订单号查询订单
     * @param orderNumber
     */
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    /**
     * 修改订单信息
     * @param orders
     */
    void update(Orders orders);

    /**
     * 分页查询订单
     * @param ordersPageQueryDTO
     * @return
     */
    List<OrderVO> getOrdersPageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 根据订单id查询订单信息
     * @param id
     * @return
     */
    OrderVO getByOrderId(Long id);

    /**
     * 各个状态的订单数量统计
     * @param status
     * @return
     */
    Integer getNumberOfOrdersStatus(Integer status);

    /**
     * 根据状态和时间来查询超时订单
     * @param status
     * @param time
     * @return
     */
    List<Orders> selectStatusAndOrderTime(Integer status, LocalDateTime time);

    /**
     * 根据状态 起始时间 结束时间统计营业额
     * @param map
     * @return
     */
    Double sumByMap(Map map);

    /**
     * 统计订单数量
     * @param map
     * @return
     */
    Integer countByMap(Map map);

    /**
     * 获取订单id
     * @param map
     * @return
     */
    List<Integer> getOrderIdsByMap(Map map);

    /**
     * 查询销量排名top10
     * @param map
     * @return
     */
    List<GoodsSalesDTO> sumTop10ByMap(Map map);
}
