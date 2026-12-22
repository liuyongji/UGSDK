package com.ug.common;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * JSON 解析工具类
 */
public class JsonUtil {

    private static final Gson sGson = new GsonBuilder()
            .serializeNulls()
            .setDateFormat("yyyy-MM-dd HH:mm:ss")
            .create();

    /**
     * 将对象转换为JSON字符串
     */
    public static String toJson(Object obj) {
        if (obj == null) return "";
        try {
            return sGson.toJson(obj);
        } catch (Exception e) {
            UGLog.e("JsonUtil toJson error: " + e.getMessage());
            return "";
        }
    }

    /**
     * 将JSON字符串解析为指定类型对象
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return sGson.fromJson(json, clazz);
        } catch (JsonSyntaxException e) {
            UGLog.e("JsonUtil fromJson error: " + e.getMessage());
            return null;
        }
    }

    /**
     * 将JSON字符串解析为指定泛型类型对象
     */
    public static <T> T fromJson(String json, Type type) {
        try {
            return sGson.fromJson(json, type);
        } catch (JsonSyntaxException e) {
            UGLog.e("JsonUtil fromJson error: " + e.getMessage());
            return null;
        }
    }

    /**
     * 将JSON字符串解析为List
     */
    public static <T> List<T> fromJsonList(String json, Class<T> clazz) {
        try {
            Type listType = TypeToken.getParameterized(ArrayList.class, clazz).getType();
            return sGson.fromJson(json, listType);
        } catch (JsonSyntaxException e) {
            UGLog.e("JsonUtil fromJsonList error: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * 将JSON字符串解析为Map
     */
    public static Map<String, Object> fromJsonMap(String json) {
        try {
            Type mapType = new TypeToken<Map<String, Object>>() {}.getType();
            return sGson.fromJson(json, mapType);
        } catch (JsonSyntaxException e) {
            UGLog.e("JsonUtil fromJsonMap error: " + e.getMessage());
            return null;
        }
    }
}
