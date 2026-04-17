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
                //生成的验证码保存，后续验证，验证码是否正确
                session.setAttribute("emailCode", code);
                session.setAttribute("email", email);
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
        //获取验证码
        String code=map.get("code").toString();
        //从session中获取验证码
        Object codeInSession = session.getAttribute("emailCode");
        //log.info(codeInSession.toString());
        //页面提交验证码和session验证码比对
        if(codeInSession!=null &&codeInSession.equals(code)){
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

            return R.error("登录失败！");

    }
}
