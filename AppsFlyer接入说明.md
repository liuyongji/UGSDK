# UGSDK AppsFlyer 插件接入完成说明

## ✅ 接入完成情况

根据 AppsFlyer 官方文档 (https://dev.appsflyer.com/hc/docs/android-sdk)，已完成 AppsFlyer 插件的完整接入。

---

## 📦 已完成的修改

### 1. ug-support-appsflyer 模块

#### 1.1 build.gradle - 添加依赖

```gradle
dependencies {
    // AppsFlyer SDK
    implementation 'com.appsflyer:af-android-sdk:6.12.1'
    
    // Google Play Install Referrer (提高归因准确性)
    implementation 'com.android.installreferrer:installreferrer:2.2'
}
```

#### 1.2 AndroidManifest.xml - 添加权限和组件

```xml
<!-- 所需权限 -->
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

<!-- AppsFlyer Install Referrer Receiver -->
<receiver
    android:name="com.appsflyer.SingleInstallBroadcastReceiver"
    android:exported="true">
    <intent-filter>
        <action android:name="com.android.vending.INSTALL_REFERRER" />
    </intent-filter>
</receiver>
```

#### 1.3 AppsFlyerPlugin.java - 完整实现

**核心功能：**
- ✅ SDK初始化（init方法）
- ✅ SDK启动（start方法）
- ✅ SDK停止（stop方法）
- ✅ 资源释放（destroy方法）
- ✅ 转化数据监听（AppsFlyerConversionListener）

**事件追踪方法：**
- ✅ `trackEvent()` - 自定义事件
- ✅ `trackLogin()` - 登录事件 (af_login)
- ✅ `trackRegistration()` - 注册事件 (af_complete_registration)
- ✅ `trackPurchase()` - 购买事件 (af_purchase)
- ✅ `trackCreateRole()` - 创建角色事件
- ✅ `trackLevelUp()` - 角色升级事件 (af_level_achieved)
- ✅ `trackEnterGame()` - 进入游戏事件
- ✅ `setCustomerUserId()` - 设置用户ID
- ✅ `getAppsFlyerUID()` - 获取AppsFlyer设备ID

### 2. ug-sdk 模块

#### 2.1 build.gradle - 添加插件依赖

```gradle
dependencies {
    // AppsFlyer插件支持（可选）
    implementation project(':ug-support-appsflyer')
}
```

#### 2.2 UGPlatform.java - 自动加载插件

在 `gameInit()` 方法中添加了自动加载逻辑：

```java
// 1.8.1 自动加载AppsFlyer插件（如果启用）
if (params.isEnableAppsFlyer() && !TextUtils.isEmpty(params.getAppsFlyerKey())) {
    // 创建插件实例
    AppsFlyerPlugin appsFlyerPlugin = new AppsFlyerPlugin();
    
    // 构建配置JSON
    String appsFlyerConfig = "{\"dev_key\":\"" + params.getAppsFlyerKey() + "\"," +
            "\"app_id\":\"" + mContext.getPackageName() + "\"," +
            "\"debug\":" + params.isDebug() + "}";
    
    // 注册并加载插件
    PluginManager.getInstance().registerPlugin(appsFlyerPlugin, appsFlyerConfig);
    PluginManager.getInstance().loadPlugin("AppsFlyer");
}
```

### 3. ug-common-data 模块

InitParams 已包含 AppsFlyer 配置字段：
- ✅ `enableAppsFlyer` - 是否启用
- ✅ `appsFlyerKey` - Dev Key

---

## 🚀 使用方式

### 游戏方接入示例

```java
// 1. 配置初始化参数
InitParams params = new InitParams.Builder("200139", "game_key_123")
    .setChannelId("google_play")
    .setGameVersion("1.0.0")
    .setEnableAppsFlyer(true)              // 启用AppsFlyer
    .setAppsFlyerKey("your_appsflyer_key") // 设置Dev Key
    .setDebug(true)                        // 开启调试模式
    .build();

// 2. 初始化SDK（内部自动加载AppsFlyer插件）
UGPlatform.getInstance().gameInit(params, context, new UGInitCallback() {
    @Override
    public void onSuccess() {
        Log.d("UGSDK", "初始化成功，AppsFlyer已自动加载");
    }

    @Override
    public void onError(int code, String msg) {
        Log.e("UGSDK", "初始化失败: " + msg);
    }
});
```

### 使用AppsFlyer插件

```java
// 获取插件实例
AppsFlyerPlugin plugin = (AppsFlyerPlugin) PluginManager.getInstance()
    .getPlugin("AppsFlyer");

if (plugin != null && plugin.isInitialized()) {
    // 上报登录事件
    plugin.trackLogin();
    
    // 上报注册事件
    plugin.trackRegistration(1); // 1=账号注册
    
    // 上报购买事件
    plugin.trackPurchase(999, "USD", "order_123", "商品内容");
    
    // 上报角色创建
    plugin.trackCreateRole("role_001", "战士", 1);
    
    // 上报角色升级
    plugin.trackLevelUp(10);
    
    // 上报进入游戏
    plugin.trackEnterGame("server_01", "第一服务器", "role_001");
    
    // 设置用户ID
    plugin.setCustomerUserId("user_12345");
    
    // 获取AppsFlyer ID
    String afId = plugin.getAppsFlyerUID();
    Log.d("AppsFlyer", "AF ID: " + afId);
}
```

---

## 📋 事件类型对照表

| 业务场景 | 方法 | AppsFlyer事件名 | 说明 |
|---------|------|----------------|------|
| 登录 | `trackLogin()` | `af_login` | 用户登录成功 |
| 注册 | `trackRegistration()` | `af_complete_registration` | 用户注册成功 |
| 购买 | `trackPurchase()` | `af_purchase` | 完成支付 |
| 创建角色 | `trackCreateRole()` | `af_create_role` | 自定义事件 |
| 角色升级 | `trackLevelUp()` | `af_level_achieved` | 等级提升 |
| 进入游戏 | `trackEnterGame()` | `af_enter_game` | 自定义事件 |
| 自定义事件 | `trackEvent()` | 自定义 | 任意自定义事件 |

---

## 🔧 配置说明

### JSON配置格式

```json
{
    "dev_key": "your_appsflyer_dev_key",
    "app_id": "com.your.package.name",
    "debug": true
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| dev_key | String | ✅ | AppsFlyer后台获取的Dev Key |
| app_id | String | ❌ | 应用包名，默认自动获取 |
| debug | Boolean | ❌ | 是否开启调试日志，默认false |

---

## 📝 注意事项

### 1. SDK版本兼容性

- 当前使用：AppsFlyer SDK **6.12.1**
- `stopTracking()` 方法在 6.14.0+ 版本中才支持
- 当前版本使用状态标记实现停止功能

### 2. Install Referrer

已添加 Google Play Install Referrer 依赖，提高归因准确性：
```gradle
implementation 'com.android.installreferrer:installreferrer:2.2'
```

### 3. AD_ID 权限

SDK 6.8.0+ 自动添加 AD_ID 权限。如果应用面向儿童，需要在 AndroidManifest.xml 中移除：
```xml
<uses-permission android:name="com.google.android.gms.permission.AD_ID"
    tools:node="remove"/>
```

### 4. ProGuard 混淆

已添加消费者规则（consumer-rules.pro）：
```proguard
-keep class com.appsflyer.** { *; }
-keep class kotlin.jvm.internal.** { *; }
-keep public class com.android.installreferrer.** { *; }
```

### 5. 转化数据监听

插件已内置 `AppsFlyerConversionListener`，自动处理：
- `onConversionDataSuccess()` - 转化数据获取成功
- `onConversionDataFail()` - 转化数据获取失败
- `onAppOpenAttribution()` - 深度链接数据
- `onAttributionFailure()` - 深度链接失败

---

## 🎯 插件化优势

### 1. 可插拔设计

如果游戏方不需要AppsFlyer，只需：
```java
.setEnableAppsFlyer(false)  // 不启用即可
```

### 2. 动态替换

可以方便地替换为其他归因插件（如Adjust）：
```java
// 注销AppsFlyer
PluginManager.getInstance().unregisterPlugin("AppsFlyer");

// 注册Adjust
PluginManager.getInstance().registerPlugin(adjustPlugin, config);
PluginManager.getInstance().loadPlugin("Adjust");
```

### 3. 统一管理

所有插件通过 `PluginManager` 统一管理：
- 注册/注销
- 加载/卸载
- 状态查询

---

## 📊 数据流向

```
游戏启动
    ↓
UGPlatform.gameInit()
    ↓
├─ 解析InitParams
│   └─ 检查 enableAppsFlyer
    ↓
├─ 创建 AppsFlyerPlugin
│   └─ 构建配置JSON
    ↓
├─ PluginManager.registerPlugin()
│   └─ 保存插件实例和配置
    ↓
├─ PluginManager.loadPlugin()
│   ├─ 调用 plugin.init()
│   │   └─ AppsFlyerLib.getInstance().init(devKey, listener, context)
│   └─ 调用 plugin.start()
│       └─ AppsFlyerLib.getInstance().start(context)
    ↓
└─ 初始化完成，可以开始追踪
    ↓
游戏事件触发
    ↓
调用 plugin.trackXxx()
    ↓
AppsFlyerLib.getInstance().logEvent()
    ↓
AppsFlyer服务器接收数据
```

---

## 🧪 测试建议

### 1. 开启调试模式

```java
.setDebug(true)  // 在InitParams中设置
```

### 2. 查看日志

过滤日志关键字：`AppsFlyer` 或 `UGSDK`

### 3. 验证事件上报

在 AppsFlyer 后台查看：
- Dashboard → Activity Feed → 实时查看事件
- Integrated Partners → 查看归因数据

### 4. 测试深度链接

使用 AppsFlyer 的 OneLink 测试深度链接功能。

---

## 📚 参考文档

- [AppsFlyer Android SDK 官方文档](https://dev.appsflyer.com/hc/docs/android-sdk)
- [AppsFlyer SDK 安装指南](https://dev.appsflyer.com/hc/docs/install-android-sdk)
- [应用内事件文档](https://dev.appsflyer.com/hc/docs/in-app-events-android)
- [深度链接文档](https://dev.appsflyer.com/hc/docs/android)
- [转化数据文档](https://dev.appsflyer.com/hc/docs/conversion-data-android)
- [UGSDK 插件接入指南](./插件接入指南.md)

---

## ✨ 总结

✅ **已完成：**
1. AppsFlyer SDK 6.12.1 依赖集成
2. 完整的插件实现（init/start/stop/destroy）
3. 9种事件追踪方法
4. 转化数据监听
5. Install Referrer 支持
6. UGPlatform 自动加载逻辑
7. ProGuard 混淆规则
8. AndroidManifest.xml 配置

✅ **游戏方只需：**
```java
InitParams params = new InitParams.Builder(gameId, gameKey)
    .setEnableAppsFlyer(true)
    .setAppsFlyerKey("your_key")
    .build();

UGPlatform.getInstance().gameInit(params, context, callback);
```

✅ **即可自动完成：**
- SDK初始化
- 插件注册和加载
- Install Referrer配置
- 转化数据监听
- 事件追踪准备

---

**接入完成日期：** 2026-05-18  
**SDK版本：** AppsFlyer 6.12.1  
**UGSDK版本：** 1.0.0
