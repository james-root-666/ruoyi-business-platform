package com.ruoyi.aliyun.aliyun_oss_sdk;

import com.aliyuncs.exceptions.ClientException;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

/**
 * @ClassName AliyunOssService
 * @Description 接口描述
 * @Author 詹炜祖
 * @Date 2026-02-26 17:04
 */
public interface AliyunOSSUploadSignatureSdk {

    String getSignature() throws JsonProcessingException, ClientException;

    void delete(List<String> names);

    ResponseEntity<Map<String, String>> getPostSignatureForOssUpload() throws Exception;

}
