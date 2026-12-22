package com.ug.common;

import android.util.Base64;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * 加密工具类
 * 支持 MD5 / SHA1 / SHA256 / HMAC-SHA256 / AES / Base64
 */
public class EncryptUtil {

    private static final char[] HEX_DIGITS = {
            '0', '1', '2', '3', '4', '5', '6', '7',
            '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'
    };

    /**
     * MD5 加密
     */
    public static String md5(String input) {
        return hash(input, "MD5");
    }

    /**
     * SHA1 加密
     */
    public static String sha1(String input) {
        return hash(input, "SHA-1");
    }

    /**
     * SHA256 加密
     */
    public static String sha256(String input) {
        return hash(input, "SHA-256");
    }

    /**
     * HmacSHA256 签名
     */
    public static String hmacSha256(String data, String key) {
        try {
            SecretKeySpec signingKey = new SecretKeySpec(key.getBytes("UTF-8"), "HmacSHA256");
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(signingKey);
            byte[] rawHmac = mac.doFinal(data.getBytes("UTF-8"));
            return bytesToHex(rawHmac);
        } catch (NoSuchAlgorithmException | InvalidKeyException | UnsupportedEncodingException e) {
            throw new RuntimeException("HMAC-SHA256 error: " + e.getMessage(), e);
        }
    }

    /**
     * Base64 编码
     */
    public static String base64Encode(String input) {
        try {
            return Base64.encodeToString(input.getBytes("UTF-8"), Base64.NO_WRAP);
        } catch (UnsupportedEncodingException e) {
            return Base64.encodeToString(input.getBytes(), Base64.NO_WRAP);
        }
    }

    /**
     * Base64 解码
     */
    public static String base64Decode(String input) {
        try {
            return new String(Base64.decode(input, Base64.NO_WRAP), "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return new String(Base64.decode(input, Base64.NO_WRAP));
        }
    }

    /**
     * URL 编码
     */
    public static String urlEncode(String input) {
        try {
            return URLEncoder.encode(input, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return input;
        }
    }

    /**
     * 通用哈希
     */
    private static String hash(String input, String algorithm) {
        if (input == null) return null;
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm);
            digest.update(input.getBytes("UTF-8"));
            return bytesToHex(digest.digest());
        } catch (NoSuchAlgorithmException | UnsupportedEncodingException e) {
            throw new RuntimeException(algorithm + " error: " + e.getMessage(), e);
        }
    }

    /**
     * 字节数组转十六进制字符串
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(HEX_DIGITS[(b >> 4) & 0x0f]);
            sb.append(HEX_DIGITS[b & 0x0f]);
        }
        return sb.toString();
    }
}
