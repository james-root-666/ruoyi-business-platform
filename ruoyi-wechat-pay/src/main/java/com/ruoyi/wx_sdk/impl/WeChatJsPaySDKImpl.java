package com.ruoyi.wx_sdk.impl;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.util.WXPayUtility;
import com.ruoyi.wx_sdk.WeChatJsPaySDK;
import com.wechat.pay.java.service.payments.jsapi.JsapiService;
import com.wechat.pay.java.service.payments.jsapi.model.Amount;
import com.wechat.pay.java.service.payments.jsapi.model.Payer;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayRequest;
import com.wechat.pay.java.service.payments.jsapi.model.QueryOrderByOutTradeNoRequest;
import com.wechat.pay.java.service.payments.model.Transaction;
import com.wechat.pay.java.service.refund.model.AmountReq;
import com.wechat.pay.java.service.refund.model.CreateRequest;
import com.wechat.pay.java.service.refund.model.Refund;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

@Service
@ConditionalOnProperty({"wx.appid", "wx.merchantId","wx.notifyUrl","wx.merchantSerialNumber","wx.privateKeyPath","wx.publicKeyId","wx.publicKeyPath","wx.refundUrl"})
public class WeChatJsPaySDKImpl implements WeChatJsPaySDK {

    private static final Logger log = LoggerFactory.getLogger(WeChatJsPaySDKImpl.class);

    // 微信支付API基础URL
    private static final String HOST = "https://api.mch.weixin.qq.com";

    // HTTP请求方法
    private static final String METHOD = "POST";

    // 退款申请API的路径
    private static final String PATH = "/v3/refund/domestic/refunds";

    @Autowired
    private JsapiService jsapiService;

    @Value("${wx.appid}")
    private String appid;

    @Value("${wx.merchantId}")
    private String merchantId;

    @Value("${wx.notifyUrl}")
    private String notifyUrl;

    @Value("${wx.merchantSerialNumber}")
    private String certificateSerialNo; // 商户API证书序列号

    @Value("${wx.privateKeyPath}")
    private String privateKey; // 商户API证书私钥

    @Value("${wx.publicKeyId}")
    private String wechatPayPublicKeyId; // 微信支付平台公钥证书序列号

    @Value("${wx.publicKeyPath}")
    private String wechatPayPublicKey; // 微信支付平台公钥

    @Value("${wx.refundUrl}")
    private String refundUrl;

    @Override
    public String jsPrePay(Integer price, String number, String openid, String description) {
        return jsPrePay(price, number, openid, description, null);
    }

    @Override
    public String jsPrePay(Integer price, String number, String openid, String description, String time_expire) {
        PrepayRequest request = new PrepayRequest();
        Amount amount = new Amount();
        amount.setTotal(price);
        request.setAmount(amount);
        request.setMchid(merchantId);
        request.setNotifyUrl(notifyUrl);
        request.setAppid(appid);
        request.setDescription(description);
        request.setOutTradeNo(number);
        Payer payer = new Payer();
        payer.setOpenid(openid);
        request.setPayer(payer);
        if (time_expire != null) {
            request.setTimeExpire(time_expire);
        }
        return jsapiService.prepay(request).getPrepayId();
    }

    @Override
    public Transaction getOrderByOutTradeNo(String outTradeNo) {
        QueryOrderByOutTradeNoRequest request = new QueryOrderByOutTradeNoRequest();
        request.setOutTradeNo(outTradeNo);
        request.setMchid(merchantId);
        return jsapiService.queryOrderByOutTradeNo(request);
    }

    @Override
    public String refund(Long orderId,String reason) {
        // 1. todo 查询订单


        // 2. todo 校验订单状态：已退款的订单不能重复退款

        // 3. 构建退款请求数据
        CreateRequest request = new CreateRequest();
        //todo 设置订单号
//        request.setOutTradeNo(order.getNumber());
        request.setOutRefundNo(generateOrderNumber());
        if (reason == null || reason.trim().isEmpty()) {
            reason = "退款";
        }
        request.setReason(reason);
        request.setNotifyUrl(refundUrl);

        // 5. 设置退款金额信息（全额退款）
        AmountReq amountReq = new AmountReq();
        //todo 设置订单金额
//        long payment = order.getPayment().multiply(new BigDecimal("100")).longValue();
//        amountReq.setRefund(payment);   // 退款金额，单位为分
//        amountReq.setTotal(payment);    // 原订单总金额，单位为分
        amountReq.setCurrency("CNY");
        request.setAmount(amountReq);

        try {
            // 6. 执行退款请求
            Refund response = run(request);

            log.info("退款申请成功 - 微信退款单号: {}, 商户退款单号: {}, 退款状态: {}, 退款金额: {}分",
                    response.getRefundId(), response.getOutRefundNo(),
                    response.getStatus(), response.getAmount().getRefund());

            // 7. todo 退款成功后更新订单状态为"已退款"

            return response.getStatus().toString();
        } catch (WXPayUtility.ApiException e) {
            //todo 日志打印
//            log.error("退款申请失败 - 订单号: {}, 状态码: {}, 错误信息: {}",
//                    order.getNumber(), e.getErrorCode(), e.getMessage());
            throw new ServiceException("退款申请失败! 状态码: " + e.getErrorCode() + ", 错误信息: " + e.getMessage());
        }
    }

    public Refund run(CreateRequest request) {
        String uri = PATH; // API路径
        String reqBody = WXPayUtility.toJson(request); // 将请求对象序列化为JSON字符串

        // 构建HTTP请求
        Request.Builder reqBuilder = new Request.Builder().url(HOST + uri);
        reqBuilder.addHeader("Accept", "application/json");
        reqBuilder.addHeader("Wechatpay-Serial", wechatPayPublicKeyId);
        // 构建 Authorization 签名头，签名基于: HTTP方法、请求路径、请求时间戳、随机串、请求体
        reqBuilder.addHeader("Authorization", WXPayUtility.buildAuthorization(merchantId, certificateSerialNo, WXPayUtility.loadPrivateKeyFromPath(privateKey), METHOD, uri, reqBody));
        reqBuilder.addHeader("Content-Type", "application/json");
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), reqBody);
        reqBuilder.method(METHOD, requestBody);
        Request httpRequest = reqBuilder.build();

        // 发送HTTP请求
        OkHttpClient client = new OkHttpClient.Builder().build();
        try (Response httpResponse = client.newCall(httpRequest).execute()) {
            String respBody = WXPayUtility.extractBody(httpResponse); // 提取响应体

            // 检查HTTP状态码
            if (httpResponse.code() >= 200 && httpResponse.code() < 300) {
                // 2XX 成功，验证应答签名，防止中间人攻击
                WXPayUtility.validateResponse(this.wechatPayPublicKeyId, WXPayUtility.loadPublicKeyFromPath(this.wechatPayPublicKey),
                        httpResponse.headers(), respBody);
                return WXPayUtility.fromJson(respBody, Refund.class);
            } else {
                throw new WXPayUtility.ApiException(httpResponse.code(), respBody, httpResponse.headers());
            }
        } catch (IOException e) {
            // 网络IO异常 (如连接超时、读取超时)
            throw new UncheckedIOException("发送请求到 " + uri + " 失败.", e);
        }
    }

    private String generateOrderNumber() {
        // 获取当前时间戳
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = now.format(formatter);
        // 生成6位随机数
        Random random = new Random();
        int randomNumber = random.nextInt(9000000) + 1000000;
        // 拼接订单编号
        String orderNumber = timestamp + "-" + randomNumber;
        return orderNumber;
    }

}
