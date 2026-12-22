package com.ug.sdk.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.ug.common.UGLog;

/**
 * 网络响应封装
 */
public class UGApiResponse {

    private int code;           // 状态码：1=成功，其他=失败（根据API文档）
    private String msg;         // 提示信息
    private String rawJson;     // 原始JSON字符串
    private JsonObject data;    // 响应数据

    public UGApiResponse() {}

    /**
     * 从原始JSON字符串解析为响应对象
     */
    public static UGApiResponse fromJson(String json) {
        UGApiResponse response = new UGApiResponse();
        response.rawJson = json;

        if (json == null || json.isEmpty()) {
            response.code = -1;
            response.msg = "Empty response";
            return response;
        }

        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            
            // 优先从 state 对象中获取 code 和 msg
            if (root.has("state") && root.get("state").isJsonObject()) {
                JsonObject state = root.getAsJsonObject("state");
                response.code = state.has("code") ? state.get("code").getAsInt() : -1;
                response.msg = state.has("msg") ? state.get("msg").getAsString() : "";
            } else {
                // 兼容旧格式：直接从根节点获取
                response.code = root.has("code") ? root.get("code").getAsInt() : -1;
                response.msg = root.has("msg") ? root.get("msg").getAsString() : "";
            }

            if (root.has("data") && !root.get("data").isJsonNull()) {
                JsonElement dataElement = root.get("data");
                if (dataElement.isJsonObject()) {
                    response.data = dataElement.getAsJsonObject();
                }
            }
        } catch (Exception e) {
            UGLog.e("UGApiResponse parse error: " + e.getMessage());
            response.code = -1;
            response.msg = "Parse error: " + e.getMessage();
        }

        return response;
    }

    public int getCode() { return code; }
    public String getMsg() { return msg; }
    public String getRawJson() { return rawJson; }
    public JsonObject getData() { return data; }

    /**
     * 从data中获取字段值
     */
    public String getDataString(String key) {
        if (data != null && data.has(key)) {
            return data.get(key).getAsString();
        }
        return "";
    }

    public int getDataInt(String key) {
        if (data != null && data.has(key)) {
            return data.get(key).getAsInt();
        }
        return 0;
    }

    public long getDataLong(String key) {
        if (data != null && data.has(key)) {
            return data.get(key).getAsLong();
        }
        return 0;
    }

    public boolean getDataBoolean(String key) {
        if (data != null && data.has(key)) {
            return data.get(key).getAsBoolean();
        }
        return false;
    }

    public boolean isSuccess() {
        return code == 1;  // 根据API文档，code=1表示成功
    }

    @Override
    public String toString() {
        return "UGApiResponse{" +
                "code=" + code +
                ", msg='" + msg + '\'' +
                '}';
    }
}
