package com.learn.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.learn.common.R;
import com.learn.entiy.Employee;
import com.learn.service.EmployeeService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/*
员工管理
* */
@RestController
@Slf4j
@RequestMapping("/employee")    //指定该类后端接口路径
public class EmployeeController {

    @Autowired      //依赖注入，指向实现类
    private EmployeeService employeeService;

    /*
    登录功能
    登录步骤：
    1.根据页面提交的用户名查询数据库
    2.如没有查询到该用户名则登录失败，否则进行下一步
    3.将页面提交的密码进行md5处理
    4.将加密的密码与数据库中密码比对，若失败登录失败，否则下一步
    5.查看员工状态，若为禁用状态，返回员工禁用信息
    6.登录成功，将员工id存入Session并返回登录成功
    * */

    @PostMapping("/login")   //指定该方法的后端接口路径，
    public R<Employee> login(HttpServletRequest request, @RequestBody Employee employee){
        //@RequestBody表示接收 HTTP 请求体中的 JSON/XML 数据，并自动转换为 Employee 对象

        /*
        第一步,Employee::getUsername数据库中用户名（Lambda表示方法），employee.getUsername()页面传入的用户名
        eq()是设置等值条件，where username=?
        one接收返回结果
        */

        LambdaQueryWrapper<Employee> queryWrapper=new LambdaQueryWrapper<Employee>();
        queryWrapper.eq(Employee::getUsername,employee.getUsername());
        Employee emp = employeeService.getOne(queryWrapper);

        /*
        第二步,如果返回结果为空，返回登录失败
        * */
        if(emp==null){
            return R.error("登录失败");
        }

        /*
        第三步,页面提交的密码已经封装在employee中， DigestUtils.md5DigestAsHex()进行加密
        * */
        String password=employee.getPassword();
        password = DigestUtils.md5DigestAsHex(password.getBytes());

        /*
        第四步, emp接收返回结果
        * */
        if(!emp.getPassword().equals(password)){
            return R.error("密码或账号错误，请重新登录！！！");
        }

        /*
        第五步, emp接收返回结果
        * */
        if(emp.getStatus()==0){
            return R.error("该账号处于禁用态，无法登录！！！");
        }

        /*
        第六步,id放入Session
        * */
        request.getSession().setAttribute("employee",emp.getId());
        return R.success(emp);
    }


    /*
    退出功能
    退出步骤：
        1.清楚Session中id
        2.返回结果
    * */
    @PostMapping("/logout")
    public R<String> logout(HttpServletRequest request){

        //第一步
        request.getSession().removeAttribute("employee");
        //第二步
        return R.success("退出成功");
    }


    /*
    新增员工功能
    需要定义全局异常类
    * */

    @PostMapping
    public R<String> save(HttpServletRequest request,@RequestBody Employee employee){

        employee.setPassword(DigestUtils.md5DigestAsHex("123456".getBytes()));

        //employee.setCreateTime(LocalDateTime.now());
        //employee.setUpdateTime(LocalDateTime.now());
       // long empId = (long)request.getSession().getAttribute("employee");
        //employee.setCreateUser(empId);
       // employee.setUpdateUser(empId);

        employeeService.save(employee);
        log.info("成功添加：{}",employee.toString());
        return R.success("添加成功");

    }


    /*
    员工信息分页查询功能
    需要开启拦截器
    * */

    @GetMapping("/page")
    public R<Page> page(int page,int pageSize,String name){

        //验证前端数据是否传过来
        log.info("page={};pageSize={};name={}",page,pageSize,name);

        //分页构造器
        Page page1=new Page(page,pageSize);

        //条件构造器
        LambdaQueryWrapper<Employee> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.isNotEmpty(name),Employee::getName,name);
        queryWrapper.orderByDesc(Employee::getUpdateTime);

        employeeService.page(page1,queryWrapper);

        return R.success(page1);
    }


    /*
    根据id修改员工信息(只有管理员可以操作)
    * */

    @PutMapping
    public R<String> update(HttpServletRequest request,@RequestBody  Employee employee){

        log.info("{}",employee.toString());

       // Long empId =(Long) request.getSession().getAttribute("employee");
       // employee.setUpdateUser(empId);
       // employee.setUpdateTime(LocalDateTime.now());
        employeeService.updateById(employee);  //具体修改在前端进行,后端只需要提交更新记录

        return R.success("修改成功！");
    }


    /*
    编辑员工功能
    前段点击编辑时会向后端服务器发起GET请求调用该方法，后端返回employee，
    前端会将后端返回的初始employee信息填写在前段表单中，
    然后只需修改要修改的部分，修改完点击保存的时候前端会向后端发出PUT请求调用update方法进行更新信息
    * */

    @GetMapping("/{id}")
    public R<Employee> getById(@PathVariable Long id){


        Employee employee = employeeService.getById(id);
        if(employee!=null){

            return R.success(employee);
        }
        return R.error("未查询到该员工");

    }




}
