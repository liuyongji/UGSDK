# Bugly 插件接入指南

## 概述

`ug-support-bugly` 是基于 UGSDK 插件化架构实现的腾讯 Bugly 异常上报插件，支持可插拔方式集成。

**核心功能：**
- ✅ Java Crash 自动捕获和上报
- ✅ Native Crash 自动捕获和上报
- ✅ ANR (应用无响应) 检测
- ✅ 自定义异常上报
- ✅ 自定义日志
- ✅ 用户标签设置
- ✅ 合规支持（设备ID、设备型号设置）

**SDK版本：** 4.1.9.3

---

## 接入步骤

### 1. 添加模块依赖

在应用模块的 `build.gradle` 中添加：

```gradle
dependencies {
    implementation project(':ug-support-bugly')
}
```

### 2. 初始化插件

#### 方式一：通过 UGPlatform 统一初始化（推荐）

UGPlatform 使用**反射方式**自动加载插件，无需直接依赖插件类：

```java
import com.ug.sdk.UGPlatform;
import com.ug.common.data.InitParams;

InitParams params = new InitParams.Builder("gameId", "gameKey")
    .setDebug(true)
    .setEnableBugly(true)  // 启用Bugly插件
    .setBuglyAppId("YOUR_BUGLY_APP_ID")
    .build();

UGPlatform.getInstance().init(context, params, callback);
```

> **优势**：UGSDK 会通过反射自动加载 `com.ug.support.bugly.BuglyPlugin`，如果未添加依赖则跳过，不会报错。

#### 方式二：通过 PluginManager 初始化

```java
import com.ug.common.plugin.PluginManager;
import com.ug.support.bugly.BuglyPlugin;
import com.ug.support.bugly.BuglyConfig;

// 创建配置
BuglyConfig config = new BuglyConfig("YOUR_BUGLY_APP_ID")
    .setDebugMode(true)  // 调试模式，发布时设置为false
    .setEnableNativeCrashReport(true)  // 启用Native崩溃上报
    .setChannel("default")  // 渠道号（可选）
    .setAppVersion("1.0.0");  // 版本号（可选）

// 合规设置（可选，建议在用户授权后设置）
// config.setDeviceId("custom_device_id");
// config.setDeviceModel("custom_device_model");

// 创建并注册插件
BuglyPlugin buglyPlugin = new BuglyPlugin();
PluginManager.getInstance().registerPlugin("bugly", buglyPlugin);

// 初始化插件
PluginManager.getInstance().initPlugin("bugly", config.toJson());

// 启动插件
PluginManager.getInstance().startPlugin("bugly");
```

#### 方式三：直接初始化

```java
import com.ug.support.bugly.BuglyPlugin;
import com.ug.support.bugly.BuglyConfig;

BuglyPlugin buglyPlugin = new BuglyPlugin();

// 创建配置并转为JSON
BuglyConfig config = new BuglyConfig("YOUR_BUGLY_APP_ID")
    .setDebugMode(true);

// 初始化
buglyPlugin.init(context, config.toJson());
buglyPlugin.start();
```

---

## 获取 Bugly App ID

1. 登录 [Bugly 官网](https://bugly.qq.com/)
2. 进入"产品设置" → "产品详情"
3. 复制 "App ID"

---

## 常用功能

### 1. 手动上报异常

```java
BuglyPlugin buglyPlugin = (BuglyPlugin) PluginManager.getInstance().getPlugin("bugly");

try {
    // 你的代码
} catch (Exception e) {
    buglyPlugin.reportException(e);
}
```

### 2. 设置用户ID

用于关联 Bugly 用户和 SDK 用户：

```java
buglyPlugin.setUserId("user_12345");
```

### 3. 设置自定义标签

```java
buglyPlugin.setUserTag("server_id", "server_001");
buglyPlugin.setUserTag("role_id", "role_12345");
```

### 4. 打印自定义日志

```java
// 日志级别：0=DEBUG, 1=INFO, 2=WARN, 3=ERROR
buglyPlugin.log(1, "GameTag", "Player entered game");
```

### 5. 设置场景标签

```java
// 用于区分不同的使用场景
buglyPlugin.setSceneTag(1);  // 登录场景
buglyPlugin.setSceneTag(2);  // 支付场景
```

### 6. 触发测试Crash

用于验证 Bugly 是否正常工作：

```java
buglyPlugin.testCrash();
```

---

## 合规处理

### 隐私政策要求

**重要：** 请务必在用户授权《隐私政策》后再初始化 Bugly SDK。

### 设置设备ID

最新版 Bugly SDK 不会自动获取设备唯一标识，建议业务自己设置：

```java
// 在合规获取设备ID后设置
BuglyConfig config = new BuglyConfig("YOUR_BUGLY_APP_ID")
    .setDeviceId("custom_device_id");  // 使用业务自己的设备ID

buglyPlugin.init(context, config.toJson());
```

### 设置设备型号

如需获取手机型号，请在合规后设置：

```java
BuglyConfig config = new BuglyConfig("YOUR_BUGLY_APP_ID")
    .setDeviceModel(Build.MODEL);  // 合规后设置

buglyPlugin.init(context, config.toJson());
```

---

## 配置参数说明

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| appId | String | ✅ | Bugly App ID |
| debugMode | boolean | ❌ | 是否启用调试模式（默认false） |
| enableNativeCrashReport | boolean | ❌ | 是否启用Native崩溃上报（默认true） |
| channel | String | ❌ | 渠道号 |
| appVersion | String | ❌ | 自定义版本号 |
| deviceId | String | ❌ | 自定义设备ID（合规用） |
| deviceModel | String | ❌ | 自定义设备型号（合规用） |

---

## 注意事项

### 1. NDK 架构配置

在 `build.gradle` 中已配置支持的 SO 库架构：

```gradle
android {
    defaultConfig {
        ndk {
            abiFilters 'armeabi-v7a', 'arm64-v8a'
        }
    }
}
```

### 2. ProGuard 混淆

模块已包含 `consumer-rules.pro`，无需额外配置。

如需自定义混淆规则：

```proguard
-dontwarn com.tencent.bugly.**
-keep public class com.tencent.bugly.**{*;}
```

### 3. MultiDex 配置

如果使用了 MultiDex，建议将 Bugly 类放到主 Dex：

```gradle
android {
    buildTypes {
        release {
            multiDexKeepFile file('multidex-config.txt')
        }
    }
}
```

在 `multidex-config.txt` 中添加：

```
com.tencent.bugly.**
```

### 4. 调试模式

调试模式的行为特性：
- 输出详细的 Bugly SDK 的 Log
- 每一条 Crash 都会被立即上报
- 自定义日志将会在 Logcat 中输出

**建议：** 测试阶段设置为 `true`，发布时设置为 `false`。

---

## 完整示例

```java
import android.content.Context;
import com.ug.common.plugin.PluginManager;
import com.ug.support.bugly.BuglyPlugin;
import com.ug.support.bugly.BuglyConfig;

public class MyApplication extends Application {
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        // 1. 用户同意隐私政策后初始化
        if (isPrivacyPolicyAccepted()) {
            initBugly();
        }
    }
    
    private void initBugly() {
        // 2. 创建配置
        BuglyConfig config = new BuglyConfig("YOUR_BUGLY_APP_ID")
            .setDebugMode(BuildConfig.DEBUG)  // 仅调试模式开启
            .setEnableNativeCrashReport(true)
            .setChannel("google_play")
            .setDeviceId(getDeviceId());  // 合规的设备ID
        
        // 3. 创建插件
        BuglyPlugin buglyPlugin = new BuglyPlugin();
        
        // 4. 注册并初始化
        PluginManager.getInstance().registerPlugin("bugly", buglyPlugin);
        PluginManager.getInstance().initPlugin("bugly", config.toJson());
        PluginManager.getInstance().startPlugin("bugly");
        
        // 5. 设置用户信息（登录后）
        // buglyPlugin.setUserId(currentUser.getId());
    }
    
    private boolean isPrivacyPolicyAccepted() {
        // 检查用户是否同意隐私政策
        return false;
    }
    
    private String getDeviceId() {
        // 返回业务自己的设备ID
        return "custom_device_id";
    }
}
```

---

## 测试验证

### 1. 查看初始化日志

```
D/UGSDK: BuglyPlugin init with appId=xxx, debug=true
D/UGSDK: BuglyPlugin initialized successfully
```

### 2. 触发测试Crash

```java
buglyPlugin.testCrash();
```

### 3. 查看 Bugly 控制台

登录 [Bugly 控制台](https://bugly.qq.com/)，查看异常上报数据。

---

## 常见问题

### Q1: 如何区分不同环境的配置？

```java
if (BuildConfig.DEBUG) {
    config.setDebugMode(true);
} else {
    config.setDebugMode(false);
}
```

### Q2: 如何动态设置用户ID？

在用户登录后调用：

```java
buglyPlugin.setUserId(userId);
```

### Q3: 如何上报自定义业务异常？

```java
try {
    // 业务代码
} catch (BusinessException e) {
    buglyPlugin.reportException(e);
}
```

### Q4: 如何关闭 Native Crash 上报？

```java
config.setEnableNativeCrashReport(false);
```

---

## 官方文档

- [Bugly Android SDK 使用指南](https://bugly.qq.com/docs/user-guide/instruction-manual-android/)
- [开发者合规指南](https://bugly.qq.com/docs/user-guide/developer-compliance-guide-android/)
- [Bugly Android 常见问题](https://bugly.qq.com/docs/troubleshooting/faq-android/)

---

## 更新日志

### v1.0.0 (2026-05-18)
- ✅ 初始版本发布
- ✅ 支持 Java/Native Crash 自动上报
- ✅ 支持自定义异常上报
- ✅ 支持用户标签和日志
- ✅ 支持合规设置
