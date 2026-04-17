package com.learn.common;

/*
通用返回结果类，服务端响应的所有结果都会包装成此类型返回给前端页面.
* */

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class R<T> {

    private Integer code;  //编码：1-->成功；0和其他--->失败
    private String msg;    //错误信息
    private T data;        //数据
    private Map map=new HashMap(); //动态数据

    public static <T> R<T> success(T object){
        R<T> r=new R<T>();
        r.data=object;
        r.code=1;
        return  r;
    }

    public static <T> R<T> error(String msg){
        R<T> r=new R<T>();
        r.msg=msg;
        r.code=0;
        return  r;
    }

    public R<T> add(String key,Object value){
        this.map.put(key,value);
        return this;
    }
}
