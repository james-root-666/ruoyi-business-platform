package com.ruoyi.common.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DelayedTask {
    /**
     * 延迟时间
     */
    long time();

    /**
     * 时间单位，默认分钟
     */
    TimeUnit unit() default TimeUnit.MINUTES;

    /**
     * 任务组名，用于区分不同业务
     */
    String group() default "default";
}