package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;
import java.time.LocalDateTime;

/**
 * 定时任务类:处理超时未支付订单与一直派送中的订单
 */
@Slf4j
@Component
public class OrderTask {
    @Autowired
    private OrderMapper orderMapper;

    /**
     * 每分钟检查一次是否存在支付超时订单(下单超过15分钟未支付代表超时了,需要修改状态为已取消)
     */
    @Scheduled(cron = "0 0/1 * * * ?")
    public void processOutTimeOrder() {
        //查询数据库订单表中所有待支付的订单并超时的订单
        LocalDateTime time = LocalDateTime.now().minusMinutes(15);
        List<Orders> ordersList = orderMapper.selectStatusAndOrderTime(Orders.PENDING_PAYMENT, time);
        //如果查询到了数据代表存在超时的订单,需要修改订单的状态为取消
        if (ordersList != null && ordersList.size() > 0) {
            ordersList.forEach(order -> {
                order.setStatus(Orders.CANCELLED);
                order.setCancelTime(LocalDateTime.now());
                order.setCancelReason("支付超时,自动取消");
                orderMapper.update(order);
            });
        }
    }

    /**
     * 每天凌晨一点查询一次订单表,查看是否存在派送中的订单,如果有改成完成
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void processDeliveryOrder() {
        //查询数据库订单表中所有派送中的订单并超时的订单
        LocalDateTime time = LocalDateTime.now().minusHours(1);
        List<Orders> ordersList = orderMapper.selectStatusAndOrderTime(Orders.DELIVERY_IN_PROGRESS, time);
        //如果查询到了数据代表存在超时的订单,需要修改订单的状态为完成
        if (ordersList != null && ordersList.size() > 0) {
            ordersList.forEach(order -> {
                order.setStatus(Orders.COMPLETED);
                order.setDeliveryTime(LocalDateTime.now().minusHours(1));
                orderMapper.update(order);
            });
        }
    }
}
