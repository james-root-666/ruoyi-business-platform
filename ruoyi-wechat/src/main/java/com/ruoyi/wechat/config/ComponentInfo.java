package com.ruoyi.wechat.config;

public class ComponentInfo {

    final String className;

    final String beanName;

    final String reason;

    ComponentInfo(Class<?> clazz, String beanName, String reason) {
        this.className = clazz.getSimpleName();
        this.beanName = beanName;
        this.reason = reason;
    }

}
