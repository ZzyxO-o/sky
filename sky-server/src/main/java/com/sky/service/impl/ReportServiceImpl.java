package com.sky.service.impl;

import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.service.WorkspaceService;
import com.sky.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ReportServiceImpl implements ReportService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private WorkspaceService workspaceService;
    /**
     * 统计营业额
     * @param begin
     * @param end
     * @return
     */
    @Override
    public TurnoverReportVO turnoverStatistics(LocalDate begin, LocalDate end) {
        //准备日期列表数据
        List<LocalDate> dateList = getDateList(begin, end);
        //准备营业额数据
        List turnoverStatistics = new ArrayList();
        dateList.forEach(date->{
            Map map = new HashMap();
            map.put("status", Orders.COMPLETED); //状态已完成
            map.put("beginTime", LocalDateTime.of(date, LocalTime.MIN)); //date这天的开始时间2025-10-21 00:00:00
            map.put("endTime",LocalDateTime.of(date, LocalTime.MAX)); //date这天的结束时间 2025-10-21 23:59:59 9999
            Double turnover = orderMapper.sumByMap(map);
            //处理营业额为空的数据
            turnover = turnover == null ? 0.0 : turnover;
            turnoverStatistics.add(turnover);
        });
        //封装并返回
        return TurnoverReportVO.builder()
                .dateList(StringUtils.join(dateList, ","))
                .turnoverList(StringUtils.join(turnoverStatistics, ","))
                .build();
    }

    /**
     * 用户统计
     * @param begin
     * @param end
     * @return
     */
    @Override
    public UserReportVO userStatistics(LocalDate begin, LocalDate end) {
        //补充日期列表
        List<LocalDate> dateList = getDateList(begin, end);
        //补充新增用户数列表
        List newUsers = new ArrayList();
        List totalUsers = new ArrayList();
        dateList.forEach(date->{
            Map map = new HashMap();
            map.put("beginTime", LocalDateTime.of(date, LocalTime.MIN));
            map.put("endTime",LocalDateTime.of(date, LocalTime.MAX));
            Integer number = userMapper.countByMap(map);
            newUsers.add(number);
            Map map2 = new HashMap();
            map2.put("beginTime", null);
            map2.put("endTime", LocalDateTime.of(date, LocalTime.MAX));
            Integer number2 = userMapper.countByMap(map2);
            totalUsers.add(number2);
        });
        //总用户量列表
        return UserReportVO.builder()
                .dateList(StringUtils.join(dateList, ","))
                .newUserList(StringUtils.join(newUsers, ","))
                .totalUserList(StringUtils.join(totalUsers, ","))
                .build();
    }

    /**
     * 订单统计
     *
     * @param begin
     * @param end
     * @return
     */
    @Override
    public OrderReportVO ordersStatistics(LocalDate begin, LocalDate end) {
        //日期列表数据
        List<LocalDate> dateList = getDateList(begin, end);
        //每日订单总数
        List totalOrdersByDay = new ArrayList();
        //每日有效订单数
        List totalValidOrdersByDay = new ArrayList();
        //订单总数
        Integer totalOrders = 0;
        //有效订单总数
        Integer totalValidOrders = 0;
        for (LocalDate date : dateList) {
            Map map = new HashMap();
            map.put("beginTime", LocalDateTime.of(date, LocalTime.MIN));
            map.put("endTime",LocalDateTime.of(date, LocalTime.MAX));

            Integer number1 = orderMapper.countByMap(map);
            totalOrdersByDay.add(number1);
            totalOrders += number1;

            map.put("status", Orders.COMPLETED);
            Integer number2 = orderMapper.countByMap(map);
            totalValidOrdersByDay.add(number2);
            totalValidOrders += number2;
        }
        //订单完成率
        Double ordersCompletionRate = 0.0;
        if (totalOrders != 0){
            ordersCompletionRate = ( totalValidOrders + 0.0) / totalOrders;
        }
        return OrderReportVO.builder()
                .dateList(StringUtils.join(dateList, ","))
                .orderCompletionRate(ordersCompletionRate)
                .orderCountList(StringUtils.join(totalOrdersByDay, ","))
                .totalOrderCount(totalOrders)
                .validOrderCount(totalValidOrders)
                .validOrderCountList(StringUtils.join(totalValidOrdersByDay, ","))
                .build();
    }

    /**
     * 查询销量排名top10
     * @param begin
     * @param end
     * @return
     */
    @Override
    public SalesTop10ReportVO top10(LocalDate begin, LocalDate end) {
        List nameList = new ArrayList();
        List numberList = new ArrayList();
        Map map = new HashMap();
        map.put("beginTime", LocalDateTime.of(begin, LocalTime.MIN));
        map.put("endTime",LocalDateTime.of(end, LocalTime.MAX));
        map.put("status", Orders.COMPLETED);
        List<GoodsSalesDTO> list = orderMapper.sumTop10ByMap(map);
        for (GoodsSalesDTO goodsSalesDTO: list) {
            String name = (String) goodsSalesDTO.getName();
            nameList.add(name);
            Object number = goodsSalesDTO.getNumber();
            numberList.add(number);
        }
        return SalesTop10ReportVO.builder()
                .nameList(StringUtils.join(nameList, ","))
                .numberList(StringUtils.join(numberList, ","))
                .build();
    }

    /**
     * 导出运营数据报表
     * @param response
     */
    @Override
    public void exportBusinessData(HttpServletResponse response) {
        //1.查询数据库获取数据
        LocalDate begin = LocalDate.now().minusDays(30);
        LocalDate end = LocalDate.now().minusDays(1);
        BusinessDataVO businessDataVO = workspaceService.businessData(LocalDateTime.of(begin, LocalTime.MIN), LocalDateTime.of(end, LocalTime.MAX));
        //2.通过poi写入到excel文件
        //
        InputStream in = this.getClass().getClassLoader().getResourceAsStream("template/运营数据报表模板.xlsx");
        try {
            //基于模板文件创建新的excel
            XSSFWorkbook workbook = new XSSFWorkbook(in);
            //填充数据
            XSSFSheet sheet1 = workbook.getSheet("Sheet1");
            XSSFRow row2 = sheet1.getRow(1);
            row2.getCell(1).setCellValue("时间:" + begin + "到" + end);
            XSSFRow row4 = sheet1.getRow(3);
            row4.getCell(2).setCellValue(businessDataVO.getTurnover());
            row4.getCell(4).setCellValue(businessDataVO.getOrderCompletionRate());
            row4.getCell(6).setCellValue(businessDataVO.getNewUsers());
            XSSFRow row5 = sheet1.getRow(4);
            row5.getCell(2).setCellValue(businessDataVO.getValidOrderCount());
            row5.getCell(4).setCellValue(businessDataVO.getUnitPrice());
            //填充明细数据
            for (int i = 0; i < 30; i ++){
                LocalDate date = begin.plusDays(i);
               //查询某一天的营业额
                BusinessDataVO businessDataVO1 = workspaceService.businessData(LocalDateTime.of(date, LocalTime.MIN), LocalDateTime.of(date, LocalTime.MAX));
                XSSFRow row = sheet1.getRow(i + 7);
                row.getCell(1).setCellValue(date.toString());
                row.getCell(2).setCellValue(businessDataVO1.getTurnover());
                row.getCell(3).setCellValue(businessDataVO1.getValidOrderCount());
                row.getCell(4).setCellValue(businessDataVO1.getOrderCompletionRate());
                row.getCell(5).setCellValue(businessDataVO1.getNewUsers());
                row.getCell(6).setCellValue(businessDataVO1.getUnitPrice());
            }
            //3.通过输出流输出到浏览器
            ServletOutputStream outputStream = response.getOutputStream();
            workbook.write(outputStream);
            //关闭资源
            outputStream.close();
            workbook.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 根据开始和结束日期获取日期列表方法
     * @param begin
     * @param end
     * @return
     */
    private static List<LocalDate> getDateList(LocalDate begin, LocalDate end) {
        //准备日期列表数据
        List<LocalDate> dateList = new ArrayList<>();
        while (begin.isBefore(end)|| begin.isEqual(end)) {
            dateList.add(begin);
            begin = begin.plusDays(1);
        }
        return dateList;
    }
}
