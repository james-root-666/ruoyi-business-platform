package com.ruoyi.aliyun.aliyun_oss_controller;

import com.ruoyi.aliyun.aliyun_oss_sdk.AliyunOSSUploadSignatureSdk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/upload")
@ConditionalOnBean(AliyunOSSUploadSignatureSdk.class)
public class WebAliyunOssUploadController {

    @Autowired
    private AliyunOSSUploadSignatureSdk ramGenerateSignature;

    @GetMapping("/aliyun/oss/v4/web/generate_signature")
    public ResponseEntity<Map<String, String>> getPostSignatureForOssUpload() throws Exception {
        return ramGenerateSignature.getPostSignatureForOssUpload();
    }

    @DeleteMapping("/delete")
    public void delete(@RequestParam List<String> names) {
        ramGenerateSignature.delete(names);
    }

}