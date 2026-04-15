package com.ruoyi.aliyun.aliyun_oss_controller;

import com.aliyuncs.exceptions.ClientException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.ruoyi.aliyun.aliyun_oss_sdk.AliyunOSSUploadSignatureSdk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/wxapp/upload")
@ConditionalOnBean(AliyunOSSUploadSignatureSdk.class)
public class WxAppAliyunOssUploadcontroller {

    @Autowired
    private AliyunOSSUploadSignatureSdk ramGenerateSignature;

    /**
     * 使用环境变量中的AK获取临时访问凭证，计算签名信息，返回小程序端。
     * @return
     * @throws JsonProcessingException
     */
    @GetMapping("/aliyun/oss/v4/wxapp/generate_signature")
    public String generate_signature() throws JsonProcessingException, ClientException {
        return ramGenerateSignature.getSignature();
    }

    @DeleteMapping("/delete")
    public void delete(@RequestParam List<String> names) {
        ramGenerateSignature.delete(names);
    }

}