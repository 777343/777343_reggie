package com.learn.dto;

import com.learn.entiy.Dish;
import com.learn.entiy.DishFlavor;
import com.learn.entiy.Dish;
import com.learn.entiy.DishFlavor;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class DishDto extends Dish {

    private List<DishFlavor> flavors = new ArrayList<>();

    private String categoryName;

    private Integer copies;
}
