package com.learn.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.learn.common.R;
import com.learn.dto.OrderDto;
import com.learn.entiy.OrderDetail;
import com.learn.entiy.Orders;
import com.learn.service.OrderDetailService;
import com.learn.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/*
订单
* */
@RestController
@RequestMapping("/order")
@Slf4j
public class OrderController {

    @Autowired
    private OrderService orderService;
    @Autowired
    private OrderDetailService orderDetailService;

/*
用户下单——支付
* */
    @PostMapping("/submit")
    public R<String> submit(@RequestBody Orders orders){

        orderService.submit(orders);
        return R.success("下单成功");
    }


    /*
    用户端查看订单详情
    * */
    @GetMapping("/userPage")
    public R<Page<OrderDto>> userPage(Integer page, Integer pageSize){

        Page<Orders> ordersPage=new Page<>(page,pageSize);
        LambdaQueryWrapper<Orders> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Orders::getOrderTime);
        orderService.page(ordersPage,queryWrapper);

        //获取当前页的数据列表
        List<Orders> ordersList = ordersPage.getRecords();
        List<OrderDto> list = ordersList.stream().map(item -> {

            OrderDto orderDto = new OrderDto();
            BeanUtils.copyProperties(item, orderDto);
            Long orderId = item.getId();
            LambdaQueryWrapper<OrderDetail> queryWrapper1 = new LambdaQueryWrapper<>();
            queryWrapper1.eq(OrderDetail::getOrderId, orderId);
            List<OrderDetail> orderDetailList = orderDetailService.list(queryWrapper1);
            // 计算商品总数
            int sumNum = orderDetailList.stream()
                    .mapToInt(OrderDetail::getNumber)
                    .sum();
            orderDto.setSumNum(sumNum);
            orderDto.setOrderDetails(orderDetailList);
            return orderDto;


        }).collect(Collectors.toList());

        Page<OrderDto> orderDtoPage=new Page<>();
        BeanUtils.copyProperties(ordersPage,orderDtoPage,"records");
        orderDtoPage.setRecords(list);

        return R.success(orderDtoPage);
    }

    /*
    服务端查看订单明细
    * */
    @GetMapping("/page")
    public R<Page<Orders>> page(@RequestParam Integer page,Integer pageSize,String number,String beginTime,String endTime){

        Page<Orders> page1=new Page<>(page,pageSize);
        LambdaQueryWrapper<Orders> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.eq(number!=null,Orders::getNumber,number);
        queryWrapper.between(beginTime != null && endTime != null, Orders::getOrderTime, beginTime, endTime);
        orderService.page(page1,queryWrapper);
        return R.success(page1);
    }

    /*
    服务端修改订单状态：派送---->完成
    * */
    @PutMapping
    public R<String> order(@RequestBody Orders orders){

       // log.info(orders.toString());
        LambdaUpdateWrapper<Orders> updateWrapper=new LambdaUpdateWrapper<>();
        updateWrapper.eq(Orders::getNumber,orders.getId());
        updateWrapper.set(Orders::getStatus,orders.getStatus());
        orderService.update(updateWrapper);

        return R.success("修改成功!");

    }

}
