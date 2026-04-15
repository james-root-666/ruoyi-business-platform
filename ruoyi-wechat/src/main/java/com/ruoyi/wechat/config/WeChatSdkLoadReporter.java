package com.ruoyi.wechat.config;

import com.ruoyi.wechat.sdk.impl.WeChatCommonSdkImpl;
import com.ruoyi.wechat.sdk.impl.WeChatPushMessageSdkImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class WeChatSdkLoadReporter implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(WeChatSdkLoadReporter.class);

    @Autowired
    private ApplicationContext applicationContext;

    private final List<ComponentInfo> components = Arrays.asList(
            new ComponentInfo(
                    WeChatCommonSdkImpl.class,
                    "weChatCommonSdkImpl",
                    "需要配置 wechat.appid 和 wechat.appSecret"
            ),
            new ComponentInfo(
                    WeChatPushMessageSdkImpl.class,
                    "weChatPushMessageSdkImpl",
                    "需要配置 WeChatCommonSdk"
            )
    );

    @Override
    public void run(ApplicationArguments args) {
        List<String> loaded = new ArrayList<>();
        List<String> notLoaded = new ArrayList<>();
        for (ComponentInfo info : components) {
            boolean isLoaded = applicationContext.containsBean(info.beanName);
            String message = info.className + " (" + info.reason + ")";
            if (isLoaded) {
                loaded.add(message);
            } else {
                notLoaded.add(message);
            }
        }
        if (!loaded.isEmpty()) {
            log.info("以下组件已加载：\n   - {}", String.join("\n   - ", loaded));
        }
        if (!notLoaded.isEmpty()) {
            log.info("ℹ以下组件因条件不满足未加载：\n   - {}", String.join("\n   - ", notLoaded));
        }
    }

}
