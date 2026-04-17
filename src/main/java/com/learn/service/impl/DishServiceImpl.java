package com.learn.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learn.dto.DishDto;
import com.learn.entiy.Dish;
import com.learn.entiy.DishFlavor;
import com.learn.entiy.SetmealDish;
import com.learn.mapper.DishMapper;
import com.learn.service.DishFlavorService;
import com.learn.service.DishService;
import com.learn.service.SetmealDishService;
import com.learn.service.SetmealService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DishServiceImpl extends ServiceImpl<DishMapper, Dish> implements DishService {

    @Autowired
    private DishFlavorService dishFlavorService;
    @Autowired
    private SetmealService setmealService;
    @Autowired
    private SetmealDishService setmealDishService;
    @Override
    public void saveWithFlavor(DishDto dishDto) {
        this.save(dishDto);

        Long disId = dishDto.getId();
        List<DishFlavor> flavors=dishDto.getFlavors();
        for(DishFlavor flavor:flavors){
            flavor.setDishId(disId);
        }

        dishFlavorService.saveBatch(dishDto.getFlavors());

    }

    @Override
    public DishDto getByIdWithFlavor(Long id) {

        Dish dish = this.getById(id);

        DishDto dishDto=new DishDto();
        BeanUtils.copyProperties(dish,dishDto);

        LambdaQueryWrapper<DishFlavor> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.eq(DishFlavor::getDishId,id);
        List<DishFlavor> list = dishFlavorService.list(queryWrapper);
        dishDto.setFlavors(list);

        return dishDto;
    }

    @Override
    public void updateWithFlavor(DishDto dishDto) {

        //更新dish表
        this.updateById(dishDto);

        //清理当前菜品的口味
        LambdaQueryWrapper<DishFlavor>queryWrapper=new LambdaQueryWrapper<>();
       queryWrapper.eq(DishFlavor::getDishId,dishDto.getId());
       dishFlavorService.remove(queryWrapper);

       //添加新口味数据
        Long disId = dishDto.getId();
        List<DishFlavor> flavors=dishDto.getFlavors();
        for(DishFlavor flavor:flavors){
            flavor.setDishId(disId);
        }

        dishFlavorService.saveBatch(dishDto.getFlavors());

    }

    @Override
    public void removeByIdWithFlavor(List<Long> ids) {
        //删除dish表中的数据
        for(Long id:ids){
            this.removeById(id);
        }

        //删除dish_flavor表中的数据
        LambdaQueryWrapper<DishFlavor>queryWrapper=new LambdaQueryWrapper<>();
        for (Long id:ids){
            queryWrapper.eq(DishFlavor::getDishId,id);
            dishFlavorService.remove(queryWrapper);
        }


        //删除套餐
        //  查询包含这些菜品的套餐ID列表
        LambdaQueryWrapper<SetmealDish> setmealDishWrapper = new LambdaQueryWrapper<>();
        setmealDishWrapper.in(SetmealDish::getDishId, ids);
        List<SetmealDish> setmealDishes = setmealDishService.list(setmealDishWrapper);

        // 提取套餐ID（去重）
        List<Long> setmealIds = setmealDishes.stream()
                .map(SetmealDish::getSetmealId)
                .distinct()
                .collect(Collectors.toList());

        //  删除套餐菜品关联数据
        if (!setmealIds.isEmpty()) {
            LambdaQueryWrapper<SetmealDish> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.in(SetmealDish::getSetmealId, setmealIds);
            setmealDishService.remove(deleteWrapper);

            //  删除套餐本身
            setmealService.removeByIds(setmealIds);
        }


    }
}
