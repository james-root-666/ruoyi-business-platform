package com.ruoyi.common.config;

public class ComponentInfo {

    public final String className;

    public final String beanName;

    public final String reason;

    public ComponentInfo(Class<?> clazz, String beanName, String reason) {
        this.className = clazz.getSimpleName();
        this.beanName = beanName;
        this.reason = reason;
    }

}
