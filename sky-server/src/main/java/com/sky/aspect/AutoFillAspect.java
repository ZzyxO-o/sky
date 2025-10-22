package com.sky.aspect;

import com.sky.anno.AutoFill;
import com.sky.constant.AutoFillConstant;
import com.sky.context.BaseContext;
import com.sky.enumeration.OperationType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 公共字段自动填充切面类
 */
@Slf4j
@Component
@Aspect
public class AutoFillAspect {

    @Before("@annotation(com.sky.anno.AutoFill)")
    public void AutoFill(JoinPoint joinPoint) {
        log.info("开启进行公共字段填充...");
        //1.获取目标方法上的注解并拿到注解里的属性值
        //拿到方法签名
         MethodSignature methodSignature = (MethodSignature)joinPoint.getSignature();
         //拿到方法对象
        Method method = methodSignature.getMethod();
        //拿到注解
        AutoFill annotation = method.getAnnotation(AutoFill.class);
        //拿到值
        OperationType value = annotation.value();
        //2.获取到目标方法的参数对象
        //拿到参数对象数组
        Object[] args = joinPoint.getArgs();
        //参数为空不做操作
        if (args == null || args.length == 0) {
            return;
        }
        //拿第一个参数对象
        Object arg = args[0];
        //3.判断注解中属性值 如果是INSERT补充四个字段(创建时间 修改时间 创建人 修改人)
        try {
            if(value == OperationType.INSERT){
                //通过反射补充属性值
                Method setCreateTime = arg.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_TIME, LocalDateTime.class);
                setCreateTime.invoke(arg, LocalDateTime.now());
                Method setUpdateTime = arg.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                setUpdateTime.invoke(arg, LocalDateTime.now());
                Method setCreateUser = arg.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_USER, Long.class);
                setCreateUser.invoke(arg, BaseContext.getCurrentId());
                Method setUpdateUser = arg.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);
                setUpdateUser.invoke(arg, BaseContext.getCurrentId());

            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        try {
            //4.如果的UPDATE补充俩个字段(修改时间 修改人)
            if (value == OperationType.UPDATE){
                Method setUpdateTime = arg.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                setUpdateTime.invoke(arg, LocalDateTime.now());
                Method setUpdateUser = arg.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);
                setUpdateUser.invoke(arg, BaseContext.getCurrentId());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
