package com.learn.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learn.dto.SetmealDto;
import com.learn.entiy.Setmeal;
import com.learn.entiy.SetmealDish;
import com.learn.mapper.SetmealMapper;
import com.learn.service.SetmealDishService;
import com.learn.service.SetmealService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class SetmealServiceImpl extends ServiceImpl<SetmealMapper,Setmeal> implements SetmealService {

    @Autowired
    private SetmealDishService setmealDishService;

    @Override
    public void saveWithDish(SetmealDto setmealDto) {

        //保存套餐基础信息，setmeal表

        this.save(setmealDto);

        //保存setmealDish表
        List<SetmealDish> setmealDishes = setmealDto.getSetmealDishes();  //获取菜品关联信息

        Long setmealId = setmealDto.getId(); //获取setmealId

        log.info("套餐id是:{}",setmealId.toString());

        for(SetmealDish setmealDish:setmealDishes){
            setmealDish.setSetmealId(setmealId);
        }


        setmealDishService.saveBatch(setmealDishes);     //保存，但setmealDish列表对于数据库中setmealDish表还少保存了setmeal_id的信息



    }

    @Override
    public SetmealDto getByIdWithDish(Long id) {

        Setmeal setmeal=this.getById(id);
        SetmealDto setmealDto=new SetmealDto();
        BeanUtils.copyProperties(setmeal,setmealDto);

        LambdaQueryWrapper<SetmealDish> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.eq(id!=null,SetmealDish::getSetmealId,id);
        List<SetmealDish> list = setmealDishService.list(queryWrapper);

        setmealDto.setSetmealDishes(list);

        return setmealDto;
    }

    @Override
    public void updateWithDish(SetmealDto setmealDto) {
        //更新setmeal表
        this.updateById(setmealDto);

        //更新setmealDish表
        LambdaUpdateWrapper<SetmealDish> updateWrapper=new LambdaUpdateWrapper<>();
        updateWrapper.eq(SetmealDish::getSetmealId,setmealDto.getId());
        setmealDishService.remove(updateWrapper);

        List<SetmealDish> setmealDishes = setmealDto.getSetmealDishes();
        Long setmealId = setmealDto.getId();
        for(SetmealDish setmealDish:setmealDishes){
            setmealDish.setSetmealId(setmealId);
        }

        setmealDishService.saveBatch(setmealDishes);



    }

    @Override
    public void removeWithDish(List<Long> ids) {
        LambdaQueryWrapper<Setmeal> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.eq(Setmeal::getStatus,0);
        queryWrapper.in(Setmeal::getId,ids);
        this.remove(queryWrapper);

        LambdaQueryWrapper<SetmealDish> queryWrapper1=new LambdaQueryWrapper<>();
        queryWrapper1.in(SetmealDish::getSetmealId,ids);

        setmealDishService.remove(queryWrapper1);
    }
}
