package com.learn.config;


import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {




//    设置浏览器访问/backend/**时，自动映射到类路径下的/backend/；
//    设置浏览器访问/front/**时，自动映射到类路径下的/front/；

    public void addResourceHandlers(ResourceHandlerRegistry registry){
        registry.addResourceHandler("/backend/**").addResourceLocations("classpath:/backend/");
        registry.addResourceHandler("/front/**").addResourceLocations("classpath:/front/");

    }




}
