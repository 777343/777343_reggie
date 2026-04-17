package com.learn.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.learn.common.R;
import com.learn.entiy.Category;
import com.learn.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/*
分类管理
* */
@RestController
@Slf4j
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;


    /*
    新增菜品分类和套餐分类，发出的请求页面相同，json格式相同
    * */

    @PostMapping
    public R<String> save(@RequestBody Category category){

        log.info("进入添加页面,获取到{}",category.toString());
        categoryService.save(category);
        return R.success("新增分类成功！");
    }


    /*
    分页查询
    * */

    @GetMapping("/page")
    public R<Page> page(int page,int pageSize){

        Page<Category> page1=new Page<>(page,pageSize);

        LambdaQueryWrapper<Category> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(Category::getType);
        queryWrapper.orderByAsc(Category::getSort);
        categoryService.page(page1,queryWrapper);

        return R.success(page1);
    }



    /*
    删除分类根据id
    * */
    @DeleteMapping
    public R<String> delete(Long ids){

        log.info("接收到的id值: {}", ids);
        //categoryService.removeById(ids);

        categoryService.remove(ids);

        return R.success("删除成功");
    }

    @PutMapping
    public R<String> update(@RequestBody Category category){

        Long id = category.getId();
       // log.info("id是{};接受的是{}",id,category.toString());
        categoryService.updateById(category);

        return R.success("修改成功!");
    }

    @GetMapping("/list")
    public R<List<Category>> list(String type){

        LambdaQueryWrapper<Category> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.eq(type!=null,Category::getType,type);
        queryWrapper.orderByDesc(Category::getSort).orderByDesc(Category::getUpdateTime);
        List<Category> list = categoryService.list(queryWrapper);

        return R.success(list);
    }
}
