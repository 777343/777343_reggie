package com.learn.entiy;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

//分类管理

@Data
@AllArgsConstructor
public class Category implements Serializable {

    private static final long serialVersionUID = 1L;

    @JsonFormat(shape =JsonFormat.Shape.STRING)
    private Long id;
    private Integer type;    //1表示菜品分类，2表示套餐分类
    private String name;
    private Integer sort;


    @TableField(fill = FieldFill.INSERT)  //插入时自动填充字段
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)   //插入和更新时填充字段
    private LocalDateTime updateTime;

    @TableField(fill= FieldFill.INSERT)
    private Long createUser;
    @TableField(fill= FieldFill.INSERT_UPDATE)
    private Long updateUser;
}
