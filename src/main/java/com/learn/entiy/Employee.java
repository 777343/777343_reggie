package com.learn.entiy;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Data;
import net.sf.jsqlparser.expression.DateTimeLiteralExpression;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

//员工实体类

@Data
@AllArgsConstructor
public class Employee implements Serializable {//实现序列化接口表明该类可以序列化

    //反序列化时验证版本一致性:序列化号，唯一标识
    private static final long serialVersionUID = 1L;

    //Long类型转化为JSON格式时会有精度损失，该注解可以在Long转JSON是转为字符类型
    @JsonFormat(shape =JsonFormat.Shape.STRING)
    private Long id;

    private String name;
    private String username;
    private String password;
    private String phone;
    private String sex;
    private String idNumber;
    private Integer status;

    //以下属性在多张表中都存在，是公共字段，编写处理类给他们自动赋值
    @TableField(fill = FieldFill.INSERT)  //插入时自动填充字段
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)   //插入和更新时填充字段
    private LocalDateTime updateTime;

    @TableField(fill= FieldFill.INSERT)
    private Long createUser;
    @TableField(fill= FieldFill.INSERT_UPDATE)
    private Long updateUser;



}
