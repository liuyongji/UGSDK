package com.ug.sdk.api;

import java.util.HashMap;
import java.util.Map;

/**
 * 网络请求封装
 * 支持加密请求模式
 */
public class UGApiRequest {

    private String url;
    private String method;               // GET / POST
    private Map<String, String> headers;
    private Map<String, String> params;
    private String jsonBody;             // POST JSON Body
    private boolean needSign;            // 是否需要签名
    private boolean needEncryption;      // 是否需要加密
    private long timestamp;
    
    // 加密相关参数
    private String appId;                // 游戏appid
    private String sdkVersion;           // SDK版本号
    private String gameVersion;          // 游戏版本号
    private String appKey;               // 应用密钥
    private String uid;                  // 用户ID（登录后）
    private String token;                // 用户token（登录后）

    public UGApiRequest(String url, String method) {
        this.url = url;
        this.method = method != null ? method.toUpperCase() : "GET";
        this.headers = new HashMap<>();
        this.params = new HashMap<>();
        this.needSign = false;  // 默认不签名，使用加密
        this.needEncryption = true;  // 默认启用加密
        this.timestamp = System.currentTimeMillis() / 1000;
    }

    public String getUrl() { return url; }
    public String getMethod() { return method; }
    public Map<String, String> getHeaders() { return headers; }
    public Map<String, String> getParams() { return params; }
    public String getJsonBody() { return jsonBody; }
    public boolean isNeedSign() { return needSign; }
    public boolean isNeedEncryption() { return needEncryption; }
    public long getTimestamp() { return timestamp; }
    public String getAppId() { return appId; }
    public String getSdkVersion() { return sdkVersion; }
    public String getGameVersion() { return gameVersion; }
    public String getAppKey() { return appKey; }
    public String getUid() { return uid; }
    public String getToken() { return token; }

    public void setUrl(String url) { this.url = url; }
    public void setMethod(String method) { this.method = method; }
    public void setJsonBody(String jsonBody) { this.jsonBody = jsonBody; }
    public void setNeedSign(boolean needSign) { this.needSign = needSign; }
    public void setNeedEncryption(boolean needEncryption) { this.needEncryption = needEncryption; }
    
    /**
     * 设置加密参数
     */
    public UGApiRequest setEncryptionParams(String appId, String sdkVersion, String gameVersion, String appKey) {
        this.appId = appId;
        this.sdkVersion = sdkVersion;
        this.gameVersion = gameVersion;
        this.appKey = appKey;
        return this;
    }
    
    /**
     * 设置登录后加密参数
     */
    public UGApiRequest setEncryptionParamsAfterLogin(String appId, String sdkVersion, String gameVersion, 
                                                       String appKey, String uid, String token) {
        this.appId = appId;
        this.sdkVersion = sdkVersion;
        this.gameVersion = gameVersion;
        this.appKey = appKey;
        this.uid = uid;
        this.token = token;
        return this;
    }

    /**
     * 添加请求头
     */
    public UGApiRequest addHeader(String key, String value) {
        headers.put(key, value);
        return this;
    }

    /**
     * 添加请求参数
     */
    public UGApiRequest addParam(String key, String value) {
        params.put(key, value);
        return this;
    }

    /**
     * 批量添加请求参数
     */
    public UGApiRequest addParams(Map<String, String> map) {
        if (map != null) {
            params.putAll(map);
        }
        return this;
    }

    /**
     * 使用JSON字符串作为请求体
     */
    public UGApiRequest setBody(String jsonBody) {
        this.jsonBody = jsonBody;
        return this;
    }

    /**
     * 构建完整的URL（含查询参数，用于GET请求）
     */
    public String buildFullUrl() {
        if (params.isEmpty()) return url;
        StringBuilder sb = new StringBuilder(url);
        sb.append("?");
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (entry.getValue() != null) {
                sb.append(entry.getKey())
                  .append("=")
                  .append(entry.getValue())
                  .append("&");
            }
        }
        String result = sb.toString();
        return result.endsWith("&") ? result.substring(0, result.length() - 1) : result;
    }

    /**
     * 静态工厂方法
     */
    public static UGApiRequest get(String url) {
        return new UGApiRequest(url, "GET");
    }

    public static UGApiRequest post(String url) {
        return new UGApiRequest(url, "POST");
    }
}
