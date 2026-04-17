package com.learn.dto;

import com.learn.entiy.DishFlavor;
import com.learn.entiy.Setmeal;
import com.learn.entiy.SetmealDish;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class SetmealDto extends Setmeal {

    //套餐关联的菜品
    private List<SetmealDish> setmealDishes = new ArrayList<>();
    private String categoryName;
}
