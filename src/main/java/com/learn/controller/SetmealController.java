package com.learn.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.learn.common.R;
import com.learn.dto.DishDto;
import com.learn.dto.SetmealDto;
import com.learn.entiy.Category;
import com.learn.entiy.Dish;
import com.learn.entiy.Setmeal;
import com.learn.entiy.SetmealDish;
import com.learn.service.CategoryService;
import com.learn.service.DishService;
import com.learn.service.SetmealDishService;
import com.learn.service.SetmealService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/*
套餐管理
* */
@RestController
@Slf4j
@RequestMapping("/setmeal")
public class SetmealController {

    @Autowired
    private SetmealService setmealService;

    @Autowired
    private SetmealDishService setmealDishService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private DishService dishService;


    /*
    新增套餐
    * */
    @PostMapping
    public R<String> save(@RequestBody SetmealDto setmealDto){

        setmealService.saveWithDish(setmealDto);

        return R.success("添加成功!");
    }

    /*
    分页查询
    * */
    @GetMapping("/page")
    public R<Page> page(int page,int pageSize,String name){

        Page<Setmeal> page1=new Page<>(page,pageSize);
        LambdaQueryWrapper<Setmeal> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.eq(name!=null,Setmeal::getName,name);
        setmealService.page(page1,queryWrapper);

        Page<SetmealDto> page2=new Page<>();
        BeanUtils.copyProperties(page1,page2,"records");
        List<Setmeal> records = page1.getRecords();
        List<SetmealDto> list = records.stream().map(item->{

            SetmealDto setmealDto=new SetmealDto();
            BeanUtils.copyProperties(item,setmealDto);
            Category category=categoryService.getById(item.getCategoryId());
            String categoryName=category!=null ? category.getName() : "未知分类";
            setmealDto.setCategoryName(categoryName);
            return setmealDto;

        }).collect(Collectors.toList());


        page2.setRecords(list);


        return R.success(page2);
    }

    /*
    修改套餐
    * */
    //第一步，返回数据进行回显
    @GetMapping("/{setmealId}")
    public R<SetmealDto> update(@PathVariable Long setmealId){

        SetmealDto setmealDto = setmealService.getByIdWithDish(setmealId);
        if(setmealDto!=null){
            return R.success(setmealDto);
        }

        return R.error("该套餐不存在");
    }
    //第二步，更新数据
    @PutMapping
    public R<String> update(@RequestBody SetmealDto setmealDto){

        setmealService.updateWithDish(setmealDto);
        return R.success("修改成功！");
    }

    /*
    删除和批量删除
    * */
    @DeleteMapping
    public R<String> delete(@RequestParam List<Long> ids){

        for(Long setmealId:ids){
            Setmeal setmeal = setmealService.getById(setmealId);
            if(setmeal.getStatus()!=0){
               return R.error("有套餐正在售卖，不可删除！！！");

            }
        }
        setmealService.removeWithDish(ids);
        return R.success("删除成功！");
    }

    /*
    停售和起售
    * */
    @PostMapping("/status/{status}")
    public R<String> status(@PathVariable Integer status,@RequestParam List<Long> ids){


        //获取菜品的状态
        for(Long setmealId:ids){

            // 1. 查询该套餐包含的所有菜品
            LambdaQueryWrapper<SetmealDish> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SetmealDish::getSetmealId, setmealId);
            List<SetmealDish> setmealDishes = setmealDishService.list(queryWrapper);

            // 2. 检查是否有停售的菜品
            boolean hasDisabledDish = false;
            for (SetmealDish setmealDish : setmealDishes) {
                Dish dish = dishService.getById(setmealDish.getDishId());
                if (dish != null && dish.getStatus() == 0) {  // 0=停售
                    hasDisabledDish = true;
                    break;
                }
            }

            // 3. 如果起售套餐但包含停售菜品，则不允许
            if (status == 1 && hasDisabledDish) {
                return R.error("套餐包含已停售菜品，无法起售");
            }

            // 4. 更新套餐状态
            LambdaUpdateWrapper<Setmeal> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Setmeal::getId, setmealId);
            updateWrapper.set(Setmeal::getStatus, status);
            setmealService.update(updateWrapper);

        }

        return R.success("状态修改成功！");


    }



    @GetMapping("list")
    public R<List<Setmeal>> list( Setmeal setmeal){
        LambdaQueryWrapper<Setmeal> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.eq(setmeal.getCategoryId()!=null,Setmeal::getCategoryId,setmeal.getCategoryId());
        queryWrapper.eq(Setmeal::getStatus,setmeal.getStatus());
        List<Setmeal> setmealList = setmealService.list(queryWrapper);

        return R.success(setmealList);
    }

}
