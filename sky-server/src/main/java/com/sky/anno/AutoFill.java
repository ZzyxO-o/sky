package com.sky.anno;

import com.sky.enumeration.OperationType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 自定义公共字段自动填充注解
 */
//@Target元注解用于声明自定义注解可以作用得范围
@Target(ElementType.METHOD)
//@Retention元注解用于声明自定义注解得生命周期 比如RUNTIME就是运行时还保留
@Retention(RetentionPolicy.RUNTIME)
public @interface AutoFill {
    OperationType value();
}
