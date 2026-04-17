package com.learn.Utils;

import com.learn.Utils.CodeGeneratorUtil;
import jakarta.annotation.Resource;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class MailMsg {

    @Resource
    private JavaMailSenderImpl mailSender;

    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * 发送验证码邮件
     * @param email 目标邮箱
     * @return 生成的验证码（用于返回给Controller保存到Session）
     */
    public String sendCode(String email) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();

        // 生成6位验证码
        String code = CodeGeneratorUtil.generateCode(1);

        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        helper.setText("<p style='color: blue'>[7749客服] 您本次的验证码为：<b>" + code + "</b> (有效期为一分钟)</p>", true);
        helper.setSubject("Reggie验证码");
        helper.setTo(email);
        helper.setFrom("3536741151@qq.com");

        // 发送邮件
        mailSender.send(mimeMessage);

        // 存入Redis，key加前缀防止冲突，1分钟过期
        redisTemplate.opsForValue().set("email:code:" + email, code, Duration.ofMinutes(1));

        return code;
    }

    /**
     * 验证验证码
     * @param email 邮箱
     * @param code 用户输入的验证码
     * @return 是否正确
     */
    public boolean verifyCode(String email, String code) {
        String key = "email:code:" + email;
        String savedCode = redisTemplate.opsForValue().get(key);

        if (savedCode != null && savedCode.equals(code)) {
            // 验证成功后删除，防止重复使用
            redisTemplate.delete(key);
            return true;
        }
        return false;
    }
}