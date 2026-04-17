package com.learn.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.learn.entiy.Category;
import com.learn.entiy.Employee;
import org.springframework.stereotype.Service;

@Service
public interface CategoryService extends IService<Category> {

    public void remove(Long id);
}
