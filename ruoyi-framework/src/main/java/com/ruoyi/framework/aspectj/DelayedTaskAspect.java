package com.ruoyi.framework.aspectj;

import com.ruoyi.common.annotation.DelayedTask;
import com.ruoyi.framework.scheduler.DelayedTaskScheduler;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Aspect
@Component
public class DelayedTaskAspect {

    @Autowired
    private DelayedTaskScheduler scheduler;

    @Around("@annotation(delayedTask)")
    public Object around(ProceedingJoinPoint joinPoint, DelayedTask delayedTask) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Object target = joinPoint.getTarget();
        Object[] args = joinPoint.getArgs();

        // 【核心逻辑】不立即执行方法，而是放入延时队列
        // 注意：被注解的方法返回值必须是 void，或者你希望异步处理返回值
        scheduler.submit(
                delayedTask.group(),
                method.getName(),
                args,
                method,
                target,
                delayedTask.time(),
                delayedTask.unit()
        );

        // 直接返回 null 或原方法的默认值，因为实际逻辑是异步执行的
        return null;
    }
}