package com.ruoyi.aliyun.config;

import com.ruoyi.aliyun.aliyun_oss_sdk.impl.AliyunOssUploadSignatureSdkImpl;
import com.ruoyi.common.config.ComponentInfo;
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
public class AliyunOssLoadReporter implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AliyunOssLoadReporter.class);

    @Autowired
    private ApplicationContext applicationContext;

    private final List<ComponentInfo> components = Arrays.asList(
            new ComponentInfo(
                    AliyunOssUploadSignatureSdkImpl.class,
                    "aliyunOssUploadSignatureSdkImpl",
                    "需要配置 aliyun.oss.accessKeyId 和 aliyun.oss.accessKeySecret " +
                            "和 aliyun.oss.roleArnForOssUpload 和 aliyun.oss.bucketName " +
                            "和 aliyun.oss.region 和 aliyun.oss.host " +
                            "和 aliyun.oss.upload_dir 和 aliyun.oss.endpoint" +
                            "和 aliyun.oss.expire_time:3600 和 aliyun.oss.max_file_size"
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
