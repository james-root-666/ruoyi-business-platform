package com.ruoyi.wx_sdk;

import com.wechat.pay.java.service.payments.model.Transaction;

public interface WeChatJsPaySDK {

    /**
     * 发起JS支付请求（使用默认的支付超时时间->7天）。
     *
     * @param price       支付总金额，单位为分
     * @param number      商品编号或订单编号，用于标识本次支付的商品或订单信息
     * @param openid      用户唯一标识，用于指定支付用户
     * @param description 商品或订单的描述信息，用于展示在支付页面
     * @return 返回支付所需的参数字符串，前端可用于唤起微信支付窗口
     */
    String jsPrePay(Integer price, String number, String openid, String description);

    /**
     * 发起JS支付请求（自定义支付超时时间）。
     *
     * @param price       支付总金额，单位为分
     * @param number      商品编号或订单编号，用于标识本次支付的商品或订单信息
     * @param openid      用户唯一标识，用于指定支付用户
     * @param description 商品或订单的描述信息，用于展示在支付页面
     * @param time_expire 支付订单的过期时间，格式应为ISO8601时间格式（如："2025-07-12T12:00:00"）
     * @return 返回支付所需的参数字符串，前端可用于唤起微信支付窗口
     */
    String jsPrePay(Integer price, String number, String openid, String description, String time_expire);

    /**
     * 根据商户订单号查询交易订单信息。该方法通过调用微信支付 JSAPI 服务，根据商户系统内部的订单号（outTradeNo）查询对应的交易订单详情，例如订单状态、金额、支付时间等信息。
     *
     * @param outTradeNo 商户订单号，对应微信支付中的 {@code out_trade_no} 字段，用于唯一标识一笔订单，必填。
     * @return 返回查询到的 Transaction 对象，包含订单的详细交易信息；
     * 如果未查询到对应订单或发生错误，返回 null 或由底层服务决定。
     * @throws RuntimeException 如果请求参数缺失、网络异常或服务调用失败，可能会抛出运行时异常。
     */
    Transaction getOrderByOutTradeNo(String outTradeNo);

    String refund(Long orderId,String reason);

}
