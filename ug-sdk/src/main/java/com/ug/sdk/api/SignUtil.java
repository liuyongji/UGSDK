package com.ug.sdk.api;

import com.ug.common.EncryptUtil;

import java.util.Map;
import java.util.TreeMap;

/**
 * 请求签名工具
 * 注意：新的API使用AES+RSA加密，不再使用签名方式
 * 此类保留仅为了兼容旧版本
 */
public class SignUtil {

    private static String sAppKey = "";

    /**
     * 初始化签名密钥
     */
    public static void init(String appKey) {
        sAppKey = appKey;
    }

    /**
     * 对请求参数进行签名
     *
     * @param params   请求参数Map
     * @param timestamp 时间戳
     * @return 签名字符串
     */
    public static String sign(Map<String, String> params, long timestamp) {
        if (sAppKey.isEmpty()) {
            return "";
        }

        // 使用TreeMap保证key的自然排序（字典序）
        TreeMap<String, String> sortedParams = new TreeMap<>(params);
        sortedParams.put("timestamp", String.valueOf(timestamp));

        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : sortedParams.entrySet()) {
            if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
            }
        }

        // 追加app_key
        sb.append("key=").append(sAppKey);

        // MD5签名
        return EncryptUtil.md5(sb.toString());
    }

    /**
     * 验证响应签名
     */
    public static boolean verifySign(Map<String, String> params, String sign, long timestamp) {
        String localSign = sign(params, timestamp);
        return localSign != null && localSign.equalsIgnoreCase(sign);
    }
}
