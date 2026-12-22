package com.ug.common;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.text.TextUtils;

import java.util.UUID;

/**
 * 设备信息工具类
 * 获取IMEI / ANDROID_ID / OAID 等设备标识
 */
public class DeviceUtil {

    private static String sDeviceId;

    /**
     * 获取设备唯一标识
     * 优先级：ANDROID_ID > 自生成UUID
     */
    @SuppressLint("HardwareIds")
    public static String getDeviceId(Context context) {
        if (!TextUtils.isEmpty(sDeviceId)) {
            return sDeviceId;
        }

        // 优先使用 ANDROID_ID
        String androidId = "";
        try {
            androidId = Settings.Secure.getString(
                    context.getContentResolver(),
                    Settings.Secure.ANDROID_ID);
        } catch (Exception e) {
            // ignore
        }

        if (!TextUtils.isEmpty(androidId) && !"9774d56d682e549c".equals(androidId)) {
            sDeviceId = androidId;
            return sDeviceId;
        }

        // 回退：使用自生成UUID，持久化到 SharedPreferences
        sDeviceId = SharedPrefUtil.getString(context, "ug_device_id", "");
        if (TextUtils.isEmpty(sDeviceId)) {
            sDeviceId = UUID.randomUUID().toString().replace("-", "");
            SharedPrefUtil.putString(context, "ug_device_id", sDeviceId);
        }

        return sDeviceId;
    }

    /**
     * 获取设备型号
     */
    public static String getDeviceModel() {
        return Build.MODEL;
    }

    /**
     * 获取设备品牌
     */
    public static String getDeviceBrand() {
        return Build.BRAND;
    }

    /**
     * 获取系统版本
     */
    public static String getOSVersion() {
        return Build.VERSION.RELEASE;
    }

    /**
     * 获取SDK版本号
     */
    public static int getSDKVersion() {
        return Build.VERSION.SDK_INT;
    }

    /**
     * 获取包名
     */
    public static String getPackageName(Context context) {
        return context.getPackageName();
    }

    /**
     * 获取应用版本名
     */
    public static String getAppVersionName(Context context) {
        try {
            return context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0)
                    .versionName;
        } catch (Exception e) {
            return "unknown";
        }
    }

    /**
     * 获取 IMEI（需要 READ_PHONE_STATE 权限）
     */
    @SuppressLint({"HardwareIds", "MissingPermission"})
    public static String getIMEI(Context context) {
        try {
            TelephonyManager tm = (TelephonyManager) context
                    .getSystemService(Context.TELEPHONY_SERVICE);
            if (tm != null && Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                @SuppressLint("HardwareIds")
                String imei = tm.getDeviceId();
                return imei != null ? imei : "";
            }
        } catch (Exception e) {
            // ignore
        }
        return "";
    }

    /**
     * 获取设备基础信息字符串（用于网络请求参数）
     */
    public static String getDeviceInfo(Context context) {
        return "model=" + getDeviceModel() +
                "&brand=" + getDeviceBrand() +
                "&os_version=" + getOSVersion() +
                "&device_id=" + getDeviceId(context);
    }
}
