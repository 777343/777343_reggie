package com.learn.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.learn.dto.DishDto;
import com.learn.entiy.Dish;
import com.learn.entiy.DishFlavor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public interface DishService extends IService<Dish> {

    //新增菜品时，同时插入菜品对应的口味数据
    public void saveWithFlavor(DishDto dto);
    public DishDto getByIdWithFlavor(Long id);
    public void updateWithFlavor(DishDto dto);
    public void removeByIdWithFlavor(List<Long> id);
}
