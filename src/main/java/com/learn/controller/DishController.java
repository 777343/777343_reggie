package com.learn.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.learn.common.R;
import com.learn.dto.DishDto;
import com.learn.entiy.Category;
import com.learn.entiy.Dish;
import com.learn.entiy.DishFlavor;
import com.learn.service.CategoryService;
import com.learn.service.DishFlavorService;
import com.learn.service.DishService;
import io.micrometer.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collector;
import java.util.stream.Collectors;


/*
菜品管理
* */
@RestController
@Slf4j
@RequestMapping("/dish")
public class DishController {

    @Autowired
    private DishService dishService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private DishFlavorService dishFlavorService;
    @Autowired
    private RedisTemplate redisTemplate;

    /*
    分页查看
    前端还需要查看某种菜的菜品分类
    * */

    @GetMapping("/page")
    public R<Page> get(int page,int pageSize,String name){

        //如果用Dish，则后端给前端返回的是catrgoryId,但前端要的是categoryName;
        Page<Dish> page1=new Page<>(page,pageSize);

        Page<DishDto>page2=new Page<>();

        LambdaQueryWrapper<Dish> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.eq(StringUtils.isNotEmpty(name),Dish::getName,name);
        queryWrapper.orderByDesc(Dish::getUpdateTime);

        dishService.page(page1,queryWrapper);
        //对象拷贝
        BeanUtils.copyProperties(page1,page2,"records");

        //records代表一条记录
        List<Dish> records = page1.getRecords();
        List<DishDto> list=records.stream().map(item->{

            DishDto dishDto=new DishDto();
            BeanUtils.copyProperties(item,dishDto);
            Long categoryId = item.getCategoryId();
            Category category=categoryService.getById(categoryId);
            String categoryName = category != null ? category.getName() : "未知分类";
            dishDto.setCategoryName(categoryName);
            return dishDto;
        }).collect(Collectors.toList());


        page2.setRecords(list);

        log.info("page2是：{}",page2);

        return R.success(page2);

    }

    /*
    新增菜品
    需要给两张表中添加数据，所以需要新增save方法
    需要清理redis缓存
    * */

   /* @PostMapping
    public R<Dish> save(@RequestBody Dish dish){

    如果用Dish对象时，前段还提交了口味相关数据单Dish对象中没有该属性
    所以需要封装一个对象来对应页面提交的json数据

        log.info("接收到的是{}",dish.toString());
        dishService.save(dish);
        return R.success(dish);
    }*/

    @PostMapping
    public R<String> save(@RequestBody DishDto dto){
        log.info("dto是{}",dto.toString());

        Set key = redisTemplate.keys("dish_*");
        redisTemplate.delete(key);

        dishService.saveWithFlavor(dto);
        return R.success("添加成功");
    }

    /*
    修改菜品第一步
    根据id查询菜品信息进行回显
    * */
    @GetMapping("/{id}")
    public R<DishDto> update(@PathVariable Long id){

        DishDto dishDto = dishService.getByIdWithFlavor(id);
        if(dishDto !=null){
            return R.success(dishDto);
        }

        return R.error("该菜品不存在");
    }

    /*
    修改菜品第二步
    提交update
    需要清理redis缓存
    * */

    @PutMapping 
    public R<String> update(@RequestBody DishDto dto){
        log.info("dto是{}",dto.toString());

        Set key = redisTemplate.keys("dish_*");
        redisTemplate.delete(key);

        dishService.updateWithFlavor(dto);
        return R.success("修改成功");
    }

    /*
    删除和批量删除菜品
    需要清理redis缓存
    * */

    @DeleteMapping
    public R<String> delete(@RequestParam List<Long> ids){

        /*
        注意@RequestParam和@RequestBody
        @RequestParam：
        DELETE /dish?ids=1&ids=2&ids=3 HTTP/1.1

        @RequestBody：
        POST /dish HTTP/1.1
        Host: localhost:8080
        Content-Type: application/json
            {
                 "name": "宫保鸡丁",
                 "price": 38.5,
                 "flavors": [{"name": "辣度", "value": "中辣"} ]
                }
        * */

        log.info("ids是：{}",ids);

        Set key = redisTemplate.keys("dish_*");
        redisTemplate.delete(key);

        dishService.removeByIdWithFlavor(ids);
        return R.success("删除成功！");
    }

    /*
    起售和停售
    需要清理redis缓存
    * */

    @PostMapping("/status/{status}")
    public R<String> status(@PathVariable Integer status,@RequestParam List<Long> ids){


        Set key = redisTemplate.keys("dish_*");
        redisTemplate.delete(key);

        LambdaUpdateWrapper<Dish> updateWrapper=new LambdaUpdateWrapper<>();

        updateWrapper.in(Dish::getId,ids);
        updateWrapper.set(Dish::getStatus,status);
        dishService.update(updateWrapper);

        String msg = status == 1 ? "启售成功！" : "停售成功！";
        return R.success(msg);
    }


   /* @GetMapping("/list")
    public R<List<Dish>> list(Dish dish){   // @RequestParam 只能接收简单类型（String, Long, Integer）

        LambdaQueryWrapper<Dish> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.eq(dish.getCategoryId()!=null,Dish::getCategoryId,dish.getCategoryId());
        queryWrapper.eq(StringUtils.isNotEmpty(dish.getName()),Dish::getName,dish.getName());
        queryWrapper.eq(Dish::getStatus,1);
        queryWrapper.orderByAsc(Dish::getSort).orderByDesc(Dish::getUpdateTime);
        List<Dish> list = dishService.list(queryWrapper);
        return R.success(list);
    }*/


    /*
    菜品查看——优化：菜品查看缓存
    先从redis中获取数据
    如果存在，直接返回
    不存在，查询数据库,将查询结果返回redis
    * */
    @GetMapping("/list")
    public R<List<DishDto>> list(Dish dish) {   // @RequestParam 只能接收简单类型（String, Long, Integer）

        List<DishDto> dishDtoList = null;
        //构造key
        String key = "dish_" + dish.getCategoryId() + "_" + dish.getStatus();
        //从redis中获取
        dishDtoList = (List<DishDto>) redisTemplate.opsForValue().get(key);

        if (dishDtoList != null) {
            //查询存在
            return R.success(dishDtoList);
        } else {

            //查询不存在,查数据库
            LambdaQueryWrapper<Dish> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(dish.getCategoryId() != null, Dish::getCategoryId, dish.getCategoryId());
            queryWrapper.eq(StringUtils.isNotEmpty(dish.getName()), Dish::getName, dish.getName());
            queryWrapper.eq(Dish::getStatus, 1);
            queryWrapper.orderByAsc(Dish::getSort).orderByDesc(Dish::getUpdateTime);
            List<Dish> list = dishService.list(queryWrapper);
            dishDtoList = list.stream().map(item -> {

                DishDto dishDto = new DishDto();
                BeanUtils.copyProperties(item, dishDto);
                //根据categoryId转换成菜品种类名
                Long categoryId = item.getCategoryId();
                Category category = categoryService.getById(categoryId);
                String categoryName = category != null ? category.getName() : "未知分类";
                dishDto.setCategoryName(categoryName);
                //给DishDto的口味注入值
                LambdaQueryWrapper<DishFlavor> queryWrapper1 = new LambdaQueryWrapper<>();
                queryWrapper1.eq(DishFlavor::getDishId, dishDto.getId());
                List<DishFlavor> list1 = dishFlavorService.list(queryWrapper1);
                dishDto.setFlavors(list1);
                return dishDto;
            }).collect(Collectors.toList());

            redisTemplate.opsForValue().set(key,dishDtoList,60, TimeUnit.SECONDS);
            return R.success(dishDtoList);
        }
    }
}

