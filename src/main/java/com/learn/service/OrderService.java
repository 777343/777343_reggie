package com.learn.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.learn.entiy.Orders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public interface OrderService extends IService<Orders> {

    public void submit(Orders orders);
}
