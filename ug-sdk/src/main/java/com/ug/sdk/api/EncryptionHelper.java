package com.ug.sdk.api;

import android.text.TextUtils;
import android.util.Log;

import com.ug.common.UGLog;
import com.ug.encrypt.AESUtil;
import com.ug.encrypt.EncryptUtil;
import com.ug.encrypt.RSAUtils;
import com.ug.encrypt.RandomStrUtil;

import org.json.JSONObject;

import java.net.URLEncoder;
import java.security.interfaces.RSAPublicKey;
import java.util.Map;

/**
 * 加密请求工具类
 * 根据API文档实现AES+RSA加密流程
 */
public class EncryptionHelper {

    private static final String TAG = "EncryptionHelper";
    
    // RSA公钥（从EncryptUtil中获取）
    private static final String PUB_KEY = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCI/zQZg/XrtPhDVWak5/nIU+mc" +
            "PrriEw8KNgi/t23HoFGWNbTykhZ/zTMVlnqs6dpo1Z88Je0cHq2Ea5uX90f1jhEC" +
            "W/dcE79WEzwfseHlGyF2++dYmqxWOC14aS6CqjGXH+NBr7w07NvuU4Ydq39hltFL" +
            "GBfTzmaqkTtmZdy+FQIDAQAB";
    
    // Android固定密钥
    private static final String ANDROID_KEY = "pRBGynGzA11PTIi6T7xBlR7DlLqCmqarpxevBAm1TtuoEQSCnekCXQeqW0lZ2pyz";
    
    // 加密变量
    private static String aesKey;
    private static String timeStamp;
    private static String randomStr32;
    private static String ivKey;
    private static String d;  // AES加密的业务参数
    private static String t;  // RSA加密的AES密钥

    /**
     * 加密请求参数（登录前）
     * 
     * @param businessParams 业务参数
     * @param appKey 应用密钥
     * @param appId 应用ID
     * @param sdkVersion SDK版本
     * @param gameVersion 游戏版本
     * @return 加密后的完整请求参数
     */
    public static Map<String, String> encryptRequest(
            Map<String, String> businessParams,
            String appKey,
            String appId,
            String sdkVersion,
            String gameVersion) {
        
        try {
            // 1. 构建业务参数字符串
            StringBuilder sbD = new StringBuilder();
            for (Map.Entry<String, String> entry : businessParams.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue();
                if (!TextUtils.isEmpty(value)) {
                    sbD.append(key).append("=").append(value).append("&");
                }
            }
            
            // 2. 生成时间戳和随机字符串
            timeStamp = System.currentTimeMillis() / 1000 + "";
            randomStr32 = RandomStrUtil.getRandomString(32);
            
            // 3. 生成AES密钥和IV
            aesKey = EncryptUtil.md5(timeStamp + randomStr32 + ANDROID_KEY).substring(8, 24);
            ivKey = EncryptUtil.sha256(randomStr32 + timeStamp + ANDROID_KEY + appKey).substring(0, 16);
            
            // 4. AES加密业务参数
            String businessData = sbD.toString();
            if (businessData.endsWith("&")) {
                businessData = businessData.substring(0, businessData.length() - 1);
            }
            
            Log.d(TAG, "加密前业务参数: " + businessData);
            Log.d(TAG, "timeStamp: " + timeStamp);
            Log.d(TAG, "randomStr32: " + randomStr32);
            Log.d(TAG, "aesKey: " + aesKey);
            Log.d(TAG, "ivKey: " + ivKey);
            
            UGLog.d("[加密-登录前] 原始参数: " + businessData);
            UGLog.d("[加密-登录前] timeStamp: " + timeStamp);
            UGLog.d("[加密-登录前] randomStr32: " + randomStr32);
            UGLog.d("[加密-登录前] aesKey: " + aesKey);
            UGLog.d("[加密-登录前] ivKey: " + ivKey);
            
            d = AESUtil.Encrypt(businessData, aesKey, ivKey);
            
            // 5. RSA加密时间戳和随机字符串
            String rsaPlainText = timeStamp + "_" + randomStr32;
            t = RSAUtils.encryptByPublicKey(rsaPlainText, (RSAPublicKey) RSAUtils.getPublicKey(PUB_KEY));
            
            Log.d(TAG, "RSA加密前: " + rsaPlainText);
            Log.d(TAG, "AES加密后d: " + d);
            Log.d(TAG, "RSA加密后t: " + t);
            
            UGLog.d("[加密-登录前] RSA明文: " + rsaPlainText);
            UGLog.d("[加密-登录前] AES加密结果 d: " + d);
            UGLog.d("[加密-登录前] RSA加密结果 t: " + t);
            
            // 6. 组装最终请求参数
            businessParams.put("a", appId);
            businessParams.put("v", sdkVersion);
            businessParams.put("g", gameVersion);
            businessParams.put("e", "2");  // 安卓=2
            businessParams.put("y", "1");  // POST=1
            businessParams.put("d", d);
            businessParams.put("t", t);
            
        } catch (Exception e) {
            UGLog.e("加密请求参数失败: " + e.getMessage(), e);
            e.printStackTrace();
        }
        
        return businessParams;
    }

    /**
     * 加密请求参数（登录后，包含token和uid）
     * 
     * @param businessParams 业务参数
     * @param appKey 应用密钥
     * @param appId 应用ID
     * @param sdkVersion SDK版本
     * @param gameVersion 游戏版本
     * @param uid 用户ID
     * @param token 用户token
     * @return 加密后的完整请求参数
     */
    public static Map<String, String> encryptRequestAfterLogin(
            Map<String, String> businessParams,
            String appKey,
            String appId,
            String sdkVersion,
            String gameVersion,
            String uid,
            String token) {
        
        try {
            // 1. 构建业务参数字符串（URL编码）
            StringBuilder sbD = new StringBuilder();
            for (Map.Entry<String, String> entry : businessParams.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue();
                if (!TextUtils.isEmpty(value)) {
                    sbD.append(key).append("=").append(URLEncoder.encode(value, "UTF-8")).append("&");
                }
            }
            
            // 2. 生成时间戳和随机字符串
            timeStamp = System.currentTimeMillis() / 1000 + "";
            randomStr32 = RandomStrUtil.getRandomString(32);
            
            // 3. 生成AES密钥和IV（包含uid和token）
            aesKey = EncryptUtil.md5(timeStamp + uid + randomStr32 + token + ANDROID_KEY).substring(8, 24);
            ivKey = EncryptUtil.sha256(randomStr32 + timeStamp + ANDROID_KEY + appKey + token).substring(0, 16);
            
            // 4. AES加密业务参数
            String businessData = sbD.toString();
            if (businessData.endsWith("&")) {
                businessData = businessData.substring(0, businessData.length() - 1);
            }
            
            Log.d(TAG, "登录后加密 - uid: " + uid);
            Log.d(TAG, "登录后加密 - token: " + token);
            Log.d(TAG, "登录后加密 - aesKey: " + aesKey);
            Log.d(TAG, "登录后加密 - ivKey: " + ivKey);
            
            d = AESUtil.Encrypt(businessData, aesKey, ivKey);
            
            // 5. RSA加密时间戳、uid和随机字符串
            String rsaPlainText = timeStamp + "_" + uid + "_" + randomStr32;
            t = RSAUtils.encryptByPublicKey(rsaPlainText, (RSAPublicKey) RSAUtils.getPublicKey(PUB_KEY));
            
            Log.d(TAG, "RSA加密前: " + rsaPlainText);
            Log.d(TAG, "AES加密后d: " + d);
            Log.d(TAG, "RSA加密后t: " + t);
            
            // 6. 组装最终请求参数
            businessParams.put("a", appId);
            businessParams.put("v", sdkVersion);
            businessParams.put("g", gameVersion);
            businessParams.put("e", "2");  // 安卓=2
            businessParams.put("y", "1");  // POST=1
            businessParams.put("d", d);
            businessParams.put("t", t);
            
        } catch (Exception e) {
            UGLog.e("加密请求参数失败(登录后): " + e.getMessage(), e);
            e.printStackTrace();
        }
        
        return businessParams;
    }

    /**
     * 解密响应数据
     * 
     * @param responseData 响应JSON字符串
     * @param appKey 应用密钥
     * @return 解密后的业务数据JSON字符串
     */
    public static String decryptResponse(String responseData, String appKey) {
        try {
            if (TextUtils.isEmpty(responseData)) {
                return "";
            }
            
            JSONObject body = new JSONObject(responseData);
            String d = body.optString("d");
            String t = body.optString("t");
            
            if (TextUtils.isEmpty(d) || TextUtils.isEmpty(t)) {
                // 如果没有加密字段，直接返回原始数据
                return responseData;
            }
            
            Log.d(TAG, "响应解密 - d: " + d);
            Log.d(TAG, "响应解密 - t: " + t);
            
            UGLog.d("[解密-登录前] 响应数据 d: " + d);
            UGLog.d("[解密-登录前] 响应数据 t: " + t);
            
            // 1. RSA解密t，获取时间戳和随机字符串
            String tDecrypt = RSAUtils.decryptByPrivateKey(t, (java.security.interfaces.RSAPrivateKey) RSAUtils.getPrivateKey(RSAUtils.PRI_KEY));
            Log.d(TAG, "RSA解密后: " + tDecrypt);
            
            UGLog.d("[解密-登录前] RSA解密结果: " + tDecrypt);
            
            String[] timeAndRand32 = tDecrypt.split("_");
            if (timeAndRand32.length < 2) {
                UGLog.e("RSA解密格式错误", null);
                return "";
            }
            
            String time = timeAndRand32[0];
            String random32 = timeAndRand32[1];
            
            // 2. 生成AES密钥和IV
            String ivPreStr = random32 + time + ANDROID_KEY + appKey;
            String iv = EncryptUtil.sha256(ivPreStr).substring(0, 16);
            String aesKeySource = time + random32 + ANDROID_KEY;
            String aesKey = EncryptUtil.md5(aesKeySource).substring(8, 24);
            
            Log.d(TAG, "响应解密 - ivPreStr: " + ivPreStr);
            Log.d(TAG, "响应解密 - iv: " + iv);
            Log.d(TAG, "响应解密 - aesKey: " + aesKey);
            
            UGLog.d("[解密-登录前] ivPreStr: " + ivPreStr);
            UGLog.d("[解密-登录前] iv: " + iv);
            UGLog.d("[解密-登录前] aesKey: " + aesKey);
            
            // 3. AES解密d
            String dataDecrypt = AESUtil.Decrypt(d, aesKey, iv);
            
            Log.d(TAG, "响应解密结果: " + dataDecrypt);
            
            UGLog.d("[解密-登录前] 最终解密结果: " + dataDecrypt);
            
            return dataDecrypt;
            
        } catch (Exception e) {
            UGLog.e("解密响应数据失败: " + e.getMessage(), e);
            e.printStackTrace();
            return "";
        }
    }

    /**
     * 解密响应数据（登录后，包含token）
     * 
     * @param responseData 响应JSON字符串
     * @param appKey 应用密钥
     * @param uid 用户ID
     * @param token 用户token
     * @return 解密后的业务数据JSON字符串
     */
    public static String decryptResponseAfterLogin(String responseData, String appKey, String uid, String token) {
        try {
            if (TextUtils.isEmpty(responseData)) {
                return "";
            }
            
            JSONObject body = new JSONObject(responseData);
            String d = body.optString("d");
            String t = body.optString("t");
            
            if (TextUtils.isEmpty(d) || TextUtils.isEmpty(t)) {
                // 如果没有加密字段，直接返回原始数据
                return responseData;
            }
            
            Log.d(TAG, "登录后响应解密 - uid: " + uid);
            Log.d(TAG, "登录后响应解密 - token: " + token);
            
            // 1. RSA解密t，获取时间戳、uid和随机字符串
            String tDecrypt = RSAUtils.decryptByPrivateKey(t, (java.security.interfaces.RSAPrivateKey) RSAUtils.getPrivateKey(RSAUtils.PRI_KEY));
            Log.d(TAG, "RSA解密后: " + tDecrypt);
            
            String[] timeUidAndRand32 = tDecrypt.split("_");
            if (timeUidAndRand32.length < 3) {
                UGLog.e("RSA解密格式错误", null);
                return "";
            }
            
            String time = timeUidAndRand32[0];
            String uidFromT = timeUidAndRand32[1];
            String random32 = timeUidAndRand32[2];
            
            // 2. 生成AES密钥和IV（包含token）
            String ivPreStr = random32 + time + ANDROID_KEY + appKey + token;
            String iv = EncryptUtil.sha256(ivPreStr).substring(0, 16);
            String aesKeySource = time + uidFromT + random32 + token + ANDROID_KEY;
            String aesKey = EncryptUtil.md5(aesKeySource).substring(8, 24);
            
            Log.d(TAG, "登录后响应解密 - ivPreStr: " + ivPreStr);
            Log.d(TAG, "登录后响应解密 - iv: " + iv);
            Log.d(TAG, "登录后响应解密 - aesKey: " + aesKey);
            
            // 3. AES解密d
            String dataDecrypt = AESUtil.Decrypt(d, aesKey, iv);
            
            Log.d(TAG, "登录后响应解密结果: " + dataDecrypt);
            
            return dataDecrypt;
            
        } catch (Exception e) {
            UGLog.e("解密响应数据失败(登录后): " + e.getMessage(), e);
            e.printStackTrace();
            return "";
        }
    }
}
