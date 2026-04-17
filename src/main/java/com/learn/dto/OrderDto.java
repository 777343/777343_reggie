package com.learn.dto;

import com.learn.entiy.OrderDetail;
import com.learn.entiy.Orders;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class OrderDto extends Orders {

    private List<OrderDetail> orderDetails=new ArrayList<>();
    private Integer sumNum;
}
