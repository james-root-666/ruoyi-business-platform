package com.ruoyi.config;

import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.RSAPublicKeyConfig;
import com.wechat.pay.java.service.payments.jsapi.JsapiService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author 詹炜祖
 * @version 1.0
 * @date 2026/3/9 22:11
 * @description 类功能描述
 */
@Configuration
public class JsapiServiceConfig {

    /**
     * 商户号
     */
    @Value("${wx.merchantId}")
    public String merchantId;

    /**
     * 商户API私钥路径
     */
    @Value("${wx.privateKeyPath}")
    public String privateKeyPath;

    /**
     * 商户公钥ID
     */
    @Value("${wx.publicKeyId}")
    public String publicKeyId;

    /**
     * 商户公钥路径
     */
    @Value("${wx.publicKeyPath}")
    public String publicKeyPath;

    /**
     * 商户证书序列号
     */
    @Value("${wx.merchantSerialNumber}")
    public String merchantSerialNumber;

    /**
     * 商户APIV3密钥
     */
    @Value("${wx.apiV3key}")
    public String apiV3key;

    @Bean
    public JsapiService jsapiService() {
        Config config = new RSAPublicKeyConfig.Builder().
                merchantId(merchantId).
                privateKeyFromPath(privateKeyPath).
                publicKeyId(publicKeyId).
                publicKeyFromPath(publicKeyPath).
                merchantSerialNumber(merchantSerialNumber).
                apiV3Key(apiV3key).
                build();
        return new JsapiService.Builder().config(config).build();
    }
}
