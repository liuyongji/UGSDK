package com.ug.sdk.service;

import com.ug.common.UGLog;
import com.ug.common.data.OrderInfo;
import com.ug.common.data.PayResult;
import com.ug.common.data.UGCallback;
import com.ug.sdk.api.ApiConfig;
import com.ug.sdk.api.UGApiCallback;
import com.ug.sdk.api.UGApiClient;
import com.ug.sdk.api.UGApiRequest;
import com.ug.sdk.api.UGApiResponse;
import com.ug.common.JsonUtil;
import com.ug.sdk.store.UGStore;

/**
 * 支付业务服务
 * 负责创建订单、查询订单、补单
 */
public class PayService {

    private static PayService sInstance;
    private UGApiClient mApiClient;

    private PayService() {
        mApiClient = UGApiClient.getInstance();
    }

    public static PayService getInstance() {
        if (sInstance == null) {
            synchronized (PayService.class) {
                if (sInstance == null) {
                    sInstance = new PayService();
                }
            }
        }
        return sInstance;
    }

    /**
     * 创建支付订单
     *
     * @param productId  商品ID
     * @param productName 商品名称
     * @param price      价格
     * @param currency   货币类型
     * @param cpOrderId  游戏方订单号
     * @param cpExtData  游戏方扩展数据
     * @param serverId   服务器ID
     * @param roleId     角色ID
     * @param roleName   角色名称
     * @param roleLevel  角色等级
     */
    public void createOrder(String productId, String productName, double price,
                            String currency, String cpOrderId, String cpExtData,
                            String serverId, String roleId, String roleName,
                            int roleLevel, final UGCallback<PayResult> callback) {
        UGApiRequest request = UGApiRequest.post(ApiConfig.getCreateOrderUrl())
                .addParam("product_id", productId)
                .addParam("product_name", productName)
                .addParam("price", String.valueOf(price))
                .addParam("currency", currency)
                .addParam("cp_order_id", cpOrderId)
                .addParam("cp_ext_data", cpExtData)
                .addParam("server_id", serverId)
                .addParam("role_id", roleId)
                .addParam("role_name", roleName)
                .addParam("role_level", String.valueOf(roleLevel));

        mApiClient.post(request, new UGApiCallback() {
            @Override
            public void onSuccess(UGApiResponse response) {
                if (response.isSuccess()) {
                    OrderInfo orderInfo = JsonUtil.fromJson(
                            response.getData().toString(), OrderInfo.class);
                    PayResult result = new PayResult(0, "success", orderInfo);
                    if (orderInfo != null) {
                        result.setCpExtData(orderInfo.getCpExtData());
                    }
                    if (callback != null) callback.onSuccess(result);
                } else {
                    if (callback != null) callback.onError(response.getCode(), response.getMsg());
                }
            }

            @Override
            public void onError(int code, String message) {
                UGLog.e("createOrder error: " + message);
                if (callback != null) callback.onError(code, message);
            }
        });
    }

    /**
     * 查询订单状态
     *
     * @param orderId UGSDK订单号
     */
    public void queryOrder(String orderId, final UGCallback<PayResult> callback) {
        UGApiRequest request = UGApiRequest.get(ApiConfig.getQueryOrderUrl())
                .addParam("order_id", orderId);

        mApiClient.get(request, new UGApiCallback() {
            @Override
            public void onSuccess(UGApiResponse response) {
                if (response.isSuccess()) {
                    OrderInfo orderInfo = JsonUtil.fromJson(
                            response.getData().toString(), OrderInfo.class);
                    PayResult result = new PayResult(0, "success", orderInfo);
                    if (callback != null) callback.onSuccess(result);
                } else {
                    if (callback != null) callback.onError(response.getCode(), response.getMsg());
                }
            }

            @Override
            public void onError(int code, String message) {
                if (callback != null) callback.onError(code, message);
            }
        });
    }

    /**
     * 通知服务端支付结果（补单机制）
     * 当客户端已知支付成功但服务端未收到回调时使用
     *
     * @param orderId     UGSDK订单号
     * @param receiptData 支付凭证数据
     */
    public void notifyPayResult(String orderId, String receiptData,
                                final UGCallback<PayResult> callback) {
        UGApiRequest request = UGApiRequest.post(ApiConfig.getNotifyPayUrl())
                .addParam("order_id", orderId)
                .addParam("receipt_data", receiptData);

        mApiClient.post(request, new UGApiCallback() {
            @Override
            public void onSuccess(UGApiResponse response) {
                if (response.isSuccess()) {
                    OrderInfo orderInfo = JsonUtil.fromJson(
                            response.getData().toString(), OrderInfo.class);
                    PayResult result = new PayResult(0, "success", orderInfo);
                    if (callback != null) callback.onSuccess(result);
                } else {
                    if (callback != null) callback.onError(response.getCode(), response.getMsg());
                }
            }

            @Override
            public void onError(int code, String message) {
                if (callback != null) callback.onError(code, message);
            }
        });
    }
}
