package com.learn.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learn.common.CustomException;
import com.learn.entiy.Category;
import com.learn.entiy.Dish;
import com.learn.entiy.Employee;
import com.learn.entiy.Setmeal;
import com.learn.mapper.CategoryMapper;
import com.learn.mapper.DishMapper;
import com.learn.mapper.EmployeeMapper;
import com.learn.service.CategoryService;
import com.learn.service.DishService;
import com.learn.service.EmployeeService;
import com.learn.service.SetmealService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Autowired
    private DishService dishService;
    @Autowired
    private SetmealService setmealService;

    @Override
    public void remove(Long id) {


        //查询当前分类是否关联菜品，如关联抛出异常
        //统计dish表中，category_id=传入的id的记录数，如果记录数>0，代表dish表中有与菜品分类相关的菜
        LambdaQueryWrapper<Dish> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.eq(Dish::getCategoryId,id);
        long count = dishService.count(queryWrapper);
        if(count>0){
            //抛出异常，需要自定义异常
            throw new CustomException("当前分类关联了具体菜品，不能删除！！！");
        }


        //查询当前分类是否关联套餐，如关联抛出异常
        //统计setmeal表中，category_id=传入的id的记录数，如果记录数>0，代表setmeal表中有与套餐分类相关的套餐
        LambdaQueryWrapper<Setmeal> queryWrapper1=new LambdaQueryWrapper<>();
        queryWrapper1.eq(Setmeal::getCategoryId,id);
        long count1 = setmealService.count(queryWrapper1);
        if(count1>0){
            throw new CustomException("当前分类关联了具体套餐，不能删除！！！");
        }

        //删除分类
        super.removeById(id);
    }
}
