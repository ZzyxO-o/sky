package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sky.websocket.WebSocketServer;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.*;
import com.sky.entity.*;
import com.sky.exception.OrderBusinessException;
import com.sky.mapper.*;
import com.sky.result.PageResult;
import com.sky.service.OrderService;
import com.sky.utils.WeChatPayUtil;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 订单
 */
@Service
@Slf4j
public class OrderServiceImpl implements OrderService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private AddressBookMapper addressBookMapper;
    @Autowired
    private WeChatPayUtil weChatPayUtil;
    @Autowired
    private Properties pageHelperProperties;
    @Autowired
    private WebSocketServer webSocketServer;

    /**
     * 用户下单
     *
     * @param ordersSubmitDTO
     * @return
     */
    @Transactional
    public OrderSubmitVO submitOrder(OrdersSubmitDTO ordersSubmitDTO) {
        Long userId = BaseContext.getCurrentId();
        //查询地址表获取收货人信息
        AddressBook addressBook = addressBookMapper.selectAddressBookById(ordersSubmitDTO.getAddressBookId());
        //查询购物车表
        List<ShoppingCart> shoppingCartsByUserId = shoppingCartMapper.getShoppingCartsByUserId(userId);
        //查询用户表
        User user = userMapper.selectByUserId(userId);

        //异常情况的处理（收货地址为空、购物车为空）
        if (addressBook == null) {
            throw new OrderBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }
        if (shoppingCartsByUserId == null || shoppingCartsByUserId.isEmpty()) {
            throw new OrderBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }
        if (user == null) {
            throw new OrderBusinessException(MessageConstant.USER_NOT_LOGIN);
        }

        //构造订单数据
        Orders orders = new Orders();
        BeanUtils.copyProperties(ordersSubmitDTO, orders);
        orders.setNumber(UUID.randomUUID().toString());
        orders.setUserId(userId);
        orders.setOrderTime(LocalDateTime.now());
        orders.setStatus(Orders.PENDING_PAYMENT);
        orders.setPayStatus(Orders.UN_PAID);
        orders.setPhone(addressBook.getPhone());
        orders.setAddress(addressBook.getDetail());
        orders.setConsignee(addressBook.getConsignee());
        orders.setUserName(user.getName());
        //向订单表插入1条数据
        orderMapper.insert(orders);
        //订单明细数据
        List<OrderDetail> orderDetailList = new ArrayList<>();
        //循环遍历购物车列表数据 构造订单明细
        shoppingCartsByUserId.forEach(shoppingCart -> {
            OrderDetail orderDetail = new OrderDetail();
            BeanUtils.copyProperties(shoppingCart, orderDetail, "id");
            //关联订单id
            orderDetail.setOrderId(orders.getId());
            orderDetailList.add(orderDetail);
        });
        //向明细表插入n条数据
        orderDetailMapper.insertBatch(orderDetailList);

        //清理购物车中的数据--删除用户名下的购物车数据
        shoppingCartMapper.deleteShoppingCarts(userId);

        //封装返回结果
        return OrderSubmitVO.builder()
                .id(orders.getId())
                .orderNumber(orders.getNumber())
                .orderAmount(orders.getAmount())
                .orderTime(orders.getOrderTime())
                .build();
    }

    /**
     * 订单支付
     *
     * @param ordersPaymentDTO
     * @return
     */
    public OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) throws Exception {
//        // 当前登录用户id
//        Long userId = BaseContext.getCurrentId();
//        User user = userMapper.getById(userId);
//
//        //调用微信支付接口，生成预支付交易单
//        JSONObject jsonObject = weChatPayUtil.pay(
//                ordersPaymentDTO.getOrderNumber(), //商户订单号
//                new BigDecimal(0.01), //支付金额，单位 元
//                "苍穹外卖订单", //商品描述
//                user.getOpenid() //微信用户的openid
//        );
//
//        if (jsonObject.getString("code") != null && jsonObject.getString("code").equals("ORDERPAID")) {
//            throw new OrderBusinessException("该订单已支付");
//        }
//
//        OrderPaymentVO vo = jsonObject.toJavaObject(OrderPaymentVO.class);
//        vo.setPackageStr(jsonObject.getString("package"));
//
//        return vo;
        //模拟支付成功--修改订单状态
        paySuccess(ordersPaymentDTO.getOrderNumber());
        //返回一个空对象
        return new OrderPaymentVO();
    }

    /**
     * 支付成功，修改订单状态
     *
     * @param outTradeNo
     */
    public void paySuccess(String outTradeNo) {

        // 根据订单号查询订单
        Orders ordersDB = orderMapper.getByNumber(outTradeNo);

        // 根据订单id更新订单的状态、支付方式、支付状态、结账时间
        Orders orders = Orders.builder()
                .id(ordersDB.getId())
                .status(Orders.TO_BE_CONFIRMED)
                .payStatus(Orders.PAID)
                .checkoutTime(LocalDateTime.now())
                .build();

        orderMapper.update(orders);
        Map map = new HashMap();
        map.put("type", 1);
        map.put("orderId", ordersDB.getId());
        map.put("content", "订单号" + outTradeNo);
        String jsonString = JSON.toJSONString(map);
        webSocketServer.sendMessageToAll(jsonString);
    }

    /**
     * 用户订单分页查询
     * @param ordersPageQueryDTO
     * @return
     */
    @Override
    public PageResult getOrdersPageQuery(OrdersPageQueryDTO ordersPageQueryDTO) {
        ordersPageQueryDTO.setUserId(BaseContext.getCurrentId());
        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());
        List<OrderVO> orderVOList = orderMapper.getOrdersPageQuery(ordersPageQueryDTO);
        orderVOList.forEach(orderVO -> {
            Long orderId = orderVO.getId();
            List<OrderDetail> orderDetailList = orderDetailMapper.selectOrderDetailsByOrderId(orderId);
            orderVO.setOrderDetailList(orderDetailList);
        });
        PageInfo<OrderVO> pageInfo = new PageInfo<>(orderVOList);
        return new PageResult(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 查询订单详情
     * @param id
     * @return
     */
    @Override
    public OrderVO getOrderDetails(Long id) {
        //查询订单信息
        OrderVO orderVO = orderMapper.getByOrderId(id);
        //查询订单详细信息
        orderVO.setOrderDetailList(orderDetailMapper.selectOrderDetailsByOrderId(id));
        return orderVO;
    }

    /**
     * 取消订单
     * @param id
     */
    @Override
    public void cancelOrder(Long id) {
        Orders orders = orderMapper.getByOrderId(id);

        //判断是否付款
        if (orders.getPayStatus() == Orders.UN_PAID) {

        }else if (orders.getPayStatus() == Orders.PAID) {
            //TODO 微信退款
            //修改订单支付状态为已退款
            orders.setPayStatus(Orders.REFUND);
        }
        //修改订单状态
        orders.setStatus(Orders.CANCELLED);
        orders.setCancelTime(LocalDateTime.now());
        orders.setCancelReason("用户取消订单");
        orderMapper.update(orders);
    }

    /**
     * 再来一单
     * @param id
     */
    @Override
    public void repetitionById(Long id) {
        //查询到上一笔订单基本信息
        Orders orders = orderMapper.getByOrderId(id);
        //修改为新订单
        orders.setId(null);
        orders.setNumber(UUID.randomUUID().toString());
        orders.setStatus(Orders.PENDING_PAYMENT);
        orders.setOrderTime(LocalDateTime.now());
        orders.setPayStatus(Orders.UN_PAID);
        //添加到订单表中
        orderMapper.insert(orders);
        //查询上一笔订单详细信息
        List<OrderDetail> orderDetailList = orderDetailMapper.selectOrderDetailsByOrderId(id);
        //修改为新订单信息
        orderDetailList.forEach(orderDetail -> {
            orderDetail.setOrderId(orders.getId());
        });
        orderDetailMapper.insertBatch(orderDetailList);
    }

    /**
     * 管理员订单分页查询
     * @param ordersPageQueryDTO
     * @return
     */
    @Override
    public PageResult getOrdersPageQueryForAdmin(OrdersPageQueryDTO ordersPageQueryDTO) {
        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());
        List<OrderVO> orderVOList = orderMapper.getOrdersPageQuery(ordersPageQueryDTO);
        orderVOList.forEach(orderVO -> {
            Long orderId = orderVO.getId();
            List<OrderDetail> orderDetailList = orderDetailMapper.selectOrderDetailsByOrderId(orderId);
            // 提取菜品名称字符串
            String dishNames = orderDetailList.stream()
                    .map(OrderDetail::getName)  // 假设 OrderDetail 有 getName() 方法
                    .filter(name -> name != null && !name.trim().isEmpty())
                    .collect(Collectors.joining(", "));

            orderVO.setOrderDishes(dishNames);  // 需要在 OrderVO 中添加这个字段
        });
        PageInfo<OrderVO> pageInfo = new PageInfo<>(orderVOList);
        return new PageResult(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 各个状态的订单数量统计
     * @return
     */
    @Override
    public OrderStatisticsVO getNumberOfOrdersStatus() {
        OrderStatisticsVO orderStatisticsVO = OrderStatisticsVO.builder()
                .toBeConfirmed(orderMapper.getNumberOfOrdersStatus(Orders.TO_BE_CONFIRMED))
                .confirmed(orderMapper.getNumberOfOrdersStatus(Orders.CONFIRMED))
                .deliveryInProgress(orderMapper.getNumberOfOrdersStatus(Orders.DELIVERY_IN_PROGRESS))
                .build();
        return orderStatisticsVO;
    }

    /**
     * 接单
     * @param ordersConfirmDTO
     */
    @Override
    public void acceptOrders(OrdersConfirmDTO ordersConfirmDTO) {
        Orders orders = orderMapper.getByOrderId(ordersConfirmDTO.getId());
        orders.setStatus(Orders.CONFIRMED);
        orderMapper.update(orders);
    }

    /**
     * 拒单
     * @param ordersRejectionDTO
     */
    @Override
    public void rejectOrders(OrdersRejectionDTO ordersRejectionDTO) {
        //TODO 微信退款
        Orders orders = orderMapper.getByOrderId(ordersRejectionDTO.getId());
        orders.setStatus(Orders.CANCELLED);
        orders.setCancelTime(LocalDateTime.now());
        orders.setRejectionReason(ordersRejectionDTO.getRejectionReason());
        orders.setPayStatus(Orders.REFUND);
        orders.setCancelReason("商家拒单");
        orderMapper.update(orders);
    }

    /**
     * 管理端取消订单
     * @param ordersCancelDTO
     */
    @Override
    public void cancelOrderForAdmin(OrdersCancelDTO ordersCancelDTO) {
        Orders orders = orderMapper.getByOrderId(ordersCancelDTO.getId());
        //TODO 微信退款
        //修改订单支付状态为已退款
        orders.setPayStatus(Orders.REFUND);
        //修改订单状态
        orders.setStatus(Orders.CANCELLED);
        orders.setCancelTime(LocalDateTime.now());
        orders.setCancelReason(ordersCancelDTO.getCancelReason());
        orderMapper.update(orders);
    }

    /**
     * 派送订单
     * @param id
     */
    @Override
    public void deliveryOrder(Long id) {
        Orders orders = orderMapper.getByOrderId(id);
        orders.setStatus(Orders.DELIVERY_IN_PROGRESS);
        orderMapper.update(orders);
    }

    /**
     * 完成订单
     * @param id
     */
    @Override
    public void completeOrder(Long id) {
        Orders orders = orderMapper.getByOrderId(id);
        orders.setStatus(Orders.COMPLETED);
        orders.setDeliveryTime(LocalDateTime.now());
        orderMapper.update(orders);
    }

    /**
     * 催单
     * @param id
     */
    @Override
    public void reminderOrder(Long id) {
        //根据id查询订单
        Orders orders = orderMapper.getByOrderId(id);
        //校验订单是否存在
        if(orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        Map map = new HashMap();
        map.put("type", 2); //1.来单提醒 2.客户催单
        map.put("orderId", orders.getId()); //订单id
        map.put("content", "订单号" + orders.getNumber()); //订单号
        String jsonString = JSON.toJSONString(map);
        log.info("<UNK>" + jsonString);
        webSocketServer.sendMessageToAll(jsonString);
    }

}
