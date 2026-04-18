package com.learn.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.learn.Utils.CodeGeneratorUtil;
import com.learn.Utils.MailMsg;
import com.learn.common.R;
import com.learn.entiy.User;
import com.learn.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/user")
@Slf4j
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private MailMsg mailMsg;

    /*
    发送验证码
    * */
    @PostMapping("/sendMsg")
    public R<String> sendMsg(@RequestBody User user,HttpSession session) {
        //获取邮箱号
        String email = user.getQqEmail();
        if (StringUtils.isNotEmpty(email)) {

            //发送验证码,验证码在发送的方法中生成
            try {
                String code = mailMsg.sendCode(email);
                return R.success("验证码发送成功");

            } catch (Exception e) {

                e.printStackTrace();
                return R.error("验证码发送失败：" + e.getMessage());
            }


        }

        return R.error("邮箱不能为空");
    }



    /*
    移动端登录
    * */
    @PostMapping("/login")
    public R<User> login(HttpSession session, @RequestBody Map map){
        //log.info(map.toString());

        //获取邮箱号
        String email=map.get("qqEmail").toString();
        //获取页面提交验证码
        String code=map.get("code").toString();
        //判断验证码是否错误和过期
        boolean ver = mailMsg.verifyCode(email, code);
        if(!ver){
            R.error("验证码已过期或错误！");
        }
        //判断当前邮箱号是否为新用户，新用户自动完成注册
        LambdaQueryWrapper<User> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getQqEmail,email);
        User user = userService.getOne(queryWrapper);
        if(user==null){
                //是新用户,自动完成注册
                user=new User();
                user.setQqEmail(email);
                userService.save(user);

            }

            session.setAttribute("user",user.getId());
            return R.success(user);

    }
}
