package com.learn.controller;

import com.learn.common.R;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.UUID;


/*
文件上传和下载
* */

@RestController
@Slf4j
@RequestMapping("/common")
public class CommonController {


    @Value("${reggie.path}")
    private String basePath;
    /*
    文件上传：文件从页面到服务器
    前段提交的内容有如下要求：
    method="post"    post方式提交
    enctype="multipart/form-data"   multipart格式上传
    type="file"        input的file控件上传

    服务端接受会使用apache的两个组件：commons-fileupload  commons-io


    文件下载：文件从服务器传输到本地计算机过程

    * */

    //上传
    @PostMapping("/upload")
    public R<String> upload(MultipartFile file){  //参数名必须和页面请求的名字相同
        log.info("接收到文件{}",file.toString());

        //获取文件原始名称
        String originalFilename = file.getOriginalFilename();
        //获取文件后缀
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));

        //使用UUID生成文件名
        String fileName = UUID.randomUUID().toString()+suffix;

        //判断当前目录是否存在，不存在则创建
        File dir=new File(basePath);
        if(!dir.exists()){
            dir.mkdirs();
        }

        //将file转存到指定位置
        try {
            file.transferTo(new File(basePath+fileName));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return R.success(fileName);
    }

    //下载
    @GetMapping("/download")
    public void download(String name, HttpServletResponse response){

        log.info("获取的name是{}",name);


        try {

            //通过输入流读取文件
            FileInputStream fileInputStream=new FileInputStream(new File(basePath+name));

            //通过输出流将文件写回浏览器，在浏览器显示图片
            ServletOutputStream outputStream= response.getOutputStream();

            int len=0;
            byte[] bytes=new byte[1024];

            while((len=fileInputStream.read(bytes) )!=-1){

                outputStream.write(bytes,0,len);
                outputStream.flush();
            }


        } catch (Exception e) {
            throw new RuntimeException(e);
        }



    }
}
