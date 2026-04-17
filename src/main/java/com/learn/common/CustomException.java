package com.learn.common;

public class CustomException extends RuntimeException{

    //构造方法
    public CustomException(String msg){
        super(msg);
    }
}
