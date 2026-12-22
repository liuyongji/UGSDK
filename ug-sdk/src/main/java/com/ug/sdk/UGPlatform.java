package com.ug.sdk;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;

import com.ug.common.DeviceUtil;
import com.ug.common.UGLog;
import com.ug.common.ThreadManager;
import com.ug.common.data.InitParams;
import com.ug.common.data.LoginResult;
import com.ug.common.data.OrderInfo;
import com.ug.common.data.PayResult;
import com.ug.common.data.UGCallback;
import com.ug.common.data.UGInitCallback;
import com.ug.common.data.UserInfo;
import com.ug.common.plugin.PluginManager;
import com.ug.sdk.api.ApiConfig;
import com.ug.sdk.api.SignUtil;
import com.ug.sdk.api.UGApiClient;
import com.ug.sdk.api.UGApiResponse;
import com.ug.sdk.service.LoginService;
import com.ug.sdk.service.PayService;
import com.ug.sdk.service.RegisterService;
import com.ug.sdk.service.UserService;
import com.ug.sdk.service.GameService;
import com.ug.sdk.store.UGStore;
import com.ug.sdk.ui.activities.LoginActivity;
import com.ug.sdk.ui.activities.PayActivity;
import com.ug.sdk.ui.activities.GuestUpgradeActivity;
import com.ug.sdk.ui.activities.WebViewActivity;

/**
 * UGPlatform - UGSDK 对外统一API单例类
 * <p>
 * 游戏层唯一需要调用的类，提供简洁直观的API接口。
 * 设计原则：简单、直观，让接入方快速集成。
 * </p>
 *
 * <h3>典型接入流程：</h3>
 * <pre>
 * // 1. 初始化SDK
 * UGPlatform.getInstance().init(this, new InitParams.Builder("gameId", "gameKey").build());
 *
 * // 2. 登录
 * UGPlatform.getInstance().login(this, new UGCallback&lt;LoginResult&gt;() { ... });
 *
 * // 3. 支付
 * UGPlatform.getInstance().pay(this, productId, productName, price, ..., callback);
 *
 * // 4. 登出
 * UGPlatform.getInstance().logout(callback);
 * </pre>
 */
public class UGPlatform {

    private static volatile UGPlatform sInstance;

    private Context mContext;
    private InitParams mInitParams;
    private boolean mIsInitialized = false;

    // SDK版本号
    public static final String SDK_VERSION = "1.0.0";

    private UGPlatform() {}

    public static UGPlatform getInstance() {
        if (sInstance == null) {
            synchronized (UGPlatform.class) {
                if (sInstance == null) {
                    sInstance = new UGPlatform();
                }
            }
        }
        return sInstance;
    }

    // ==================== 初始化 ====================

    /**
     * 初始化SDK（游戏启动时调用，必须在其他API之前调用）
     *
     * @param context Application Context
     * @param params  初始化参数
     */
    public void init(Context context, InitParams params) {
        if (mIsInitialized) {
            UGLog.w("UGPlatform already initialized");
            return;
        }

        if (context == null || params == null) {
            UGLog.e("UGPlatform init: context or params is null");
            return;
        }

        mContext = context.getApplicationContext();
        mInitParams = params;

        // 1. 设置日志开关
        UGLog.setDebug(params.isDebug());

        UGLog.i("UGPlatform init start, version=" + SDK_VERSION);
        UGLog.d("gameId=" + params.getGameId() + ", channelId=" + params.getChannelId());

        // 2. 初始化服务端地址
        if (!TextUtils.isEmpty(params.getServerUrl())) {
            ApiConfig.setApiBaseUrl(params.getServerUrl());
        }

        // 3. 初始化签名密钥（保留以兼容）
        SignUtil.init(params.getGameKey());

        // 4. 初始化网络客户端
        String deviceId = DeviceUtil.getDeviceId(mContext);
        UGApiClient.getInstance().init(deviceId, params.getGameId(), params.getChannelId());
        
        // 4.1 初始化加密参数
        UGApiClient.getInstance().setEncryptionParams(
                params.getGameKey(),
                SDK_VERSION,
                params.getGameVersion()
        );

        // 5. 初始化数据存储
        UGStore.getInstance(mContext);
        UGStore.getInstance(mContext).saveGameId(params.getGameId());
        UGStore.getInstance(mContext).saveChannelId(params.getChannelId());

        // 6. 初始化Service层
        LoginService.getInstance().init(mContext);
        GameService.getInstance().init(mContext);

        // 7. 初始化插件管理器
        PluginManager.getInstance().init(mContext);

        // 8. 尝试自动登录
        String cachedToken = UGStore.getInstance(mContext).getToken();
        if (!TextUtils.isEmpty(cachedToken)) {
            UGApiClient.getInstance().setToken(cachedToken);
            UGLog.d("Found cached token, will try auto login");
        }

        mIsInitialized = true;
        UGLog.i("UGPlatform local init success");
    }

    /**
     * 游戏初始化（包含SDK初始化和后端配置加载）
     * 游戏启动时调用此方法即可，无需单独调用init
     *
     * @param params   初始化参数
     * @param context  Context
     * @param callback 初始化结果回调
     */
    public void gameInit(final InitParams params, final Context context, final UGInitCallback callback) {
        if (mIsInitialized) {
            UGLog.w("UGPlatform already initialized, skipping gameInit");
            if (callback != null) {
                callback.onSuccess();
            }
            return;
        }

        if (context == null || params == null) {
            UGLog.e("UGPlatform gameInit: context or params is null");
            if (callback != null) {
                callback.onError(-1, "context or params is null");
            }
            return;
        }

        UGLog.i("UGPlatform gameInit start, version=" + SDK_VERSION);

        // 1. 执行本地初始化
        mContext = context.getApplicationContext();
        mInitParams = params;

        // 1.1 设置日志开关
        UGLog.setDebug(params.isDebug());
        UGLog.d("gameId=" + params.getGameId() + ", channelId=" + params.getChannelId());

        // 1.2 初始化服务端地址
        if (!TextUtils.isEmpty(params.getServerUrl())) {
            ApiConfig.setApiBaseUrl(params.getServerUrl());
        }

        // 1.3 初始化签名密钥（保留以兼容）
        SignUtil.init(params.getGameKey());

        // 1.4 初始化网络客户端
        String deviceId = DeviceUtil.getDeviceId(mContext);
        UGApiClient.getInstance().init(deviceId, params.getGameId(), params.getChannelId());
        
        // 1.5 初始化加密参数
        UGApiClient.getInstance().setEncryptionParams(
                params.getGameKey(),
                SDK_VERSION,
                params.getGameVersion()
        );

        // 1.6 初始化数据存储
        UGStore.getInstance(mContext);
        UGStore.getInstance(mContext).saveGameId(params.getGameId());
        UGStore.getInstance(mContext).saveChannelId(params.getChannelId());

        // 1.7 初始化Service层
        LoginService.getInstance().init(mContext);
        GameService.getInstance().init(mContext);

        // 1.8 初始化插件管理器
        PluginManager.getInstance().init(mContext);
        
        // 1.8.1 自动加载AppsFlyer插件（如果启用）- 使用反射方式
        if (params.isEnableAppsFlyer() && !TextUtils.isEmpty(params.getAppsFlyerKey())) {
            loadPluginByReflection(
                "com.ug.support.appsflyer.AppsFlyerPlugin",
                "AppsFlyer",
                "{\"dev_key\":\"" + params.getAppsFlyerKey() + "\"," +
                "\"app_id\":\"" + mContext.getPackageName() + "\"," +
                "\"debug\":" + params.isDebug() + "}"
            );
        }
        
        // 1.8.2 自动加载Bugly插件（如果启用）- 使用反射方式
        if (params.isEnableBugly() && !TextUtils.isEmpty(params.getBuglyAppId())) {
            loadPluginByReflection(
                "com.ug.support.bugly.BuglyPlugin",
                "Bugly",
                "{\"appId\":\"" + params.getBuglyAppId() + "\"," +
                "\"debugMode\":" + params.isDebug() + "," +
                "\"enableNativeCrashReport\":true}"
            );
        }

        // 1.9 尝试自动登录
        String cachedToken = UGStore.getInstance(mContext).getToken();
        if (!TextUtils.isEmpty(cachedToken)) {
            UGApiClient.getInstance().setToken(cachedToken);
            UGLog.d("Found cached token, will try auto login");
        }

        mIsInitialized = true;
        UGLog.i("UGPlatform local init success");

        // 2. 调用后端游戏初始化接口
        UGLog.d("Calling game init API...");
        GameService.getInstance().gameInit(new UGCallback<UGApiResponse>() {
            @Override
            public void onSuccess(UGApiResponse data) {
                UGLog.d("Game init API success");
                if (callback != null) {
                    callback.onSuccess();
                }
            }

            @Override
            public void onError(int code, String msg) {
                UGLog.e("Game init API error: " + msg);
                if (callback != null) {
                    callback.onError(code, msg);
                }
            }
        });
    }

    /**
     * SDK是否已初始化
     */
    public boolean isInitialized() {
        return mIsInitialized;
    }

    // ==================== 登录相关 ====================

    /**
     * 显示登录界面
     *
     * @param activity 当前Activity
     * @param callback 登录结果回调
     */
    public void login(Activity activity, final UGCallback<LoginResult> callback) {
        checkInitialized();
        if (activity == null) {
            if (callback != null) callback.onError(-1, "Activity is null");
            return;
        }

        Intent intent = new Intent(activity, LoginActivity.class);
        activity.startActivity(intent);

        // TODO: 通过Activity Result或EventBus接收登录结果
        // 这里简化处理，实际项目建议使用startActivityForResult或LiveData
    }

    /**
     * 自动登录（使用本地缓存的token，无需UI交互）
     *
     * @param callback 登录结果回调
     */
    public void autoLogin(final UGCallback<LoginResult> callback) {
        checkInitialized();
        ThreadManager.execute(new Runnable() {
            @Override
            public void run() {
                LoginService.getInstance().autoLogin(new UGCallback<LoginResult>() {
                    @Override
                    public void onSuccess(LoginResult data) {
                        ThreadManager.runOnMainThread(new Runnable() {
                            @Override
                            public void run() {
                                if (callback != null) callback.onSuccess(data);
                            }
                        });
                    }

                    @Override
                    public void onError(int code, String msg) {
                        ThreadManager.runOnMainThread(new Runnable() {
                            @Override
                            public void run() {
                                if (callback != null) callback.onError(code, msg);
                            }
                        });
                    }
                });
            }
        });
    }

    /**
     * 游客登录（无需UI交互，直接发起游客登录请求）
     *
     * @param callback 登录结果回调
     */
    public void guestLogin(final UGCallback<LoginResult> callback) {
        checkInitialized();
        ThreadManager.execute(new Runnable() {
            @Override
            public void run() {
                LoginService.getInstance().guestLogin(new UGCallback<LoginResult>() {
                    @Override
                    public void onSuccess(LoginResult data) {
                        ThreadManager.runOnMainThread(new Runnable() {
                            @Override
                            public void run() {
                                if (callback != null) callback.onSuccess(data);
                            }
                        });
                    }

                    @Override
                    public void onError(int code, String msg) {
                        ThreadManager.runOnMainThread(new Runnable() {
                            @Override
                            public void run() {
                                if (callback != null) callback.onError(code, msg);
                            }
                        });
                    }
                });
            }
        });
    }

    /**
     * 第三方登录
     *
     * @param loginType      平台类型：3=Google 4=Facebook 5=Twitter 6=Apple
     * @param thirdPartyToken 第三方token
     * @param thirdPartyUid   第三方uid
     * @param callback       登录结果回调
     */
    public void thirdPartyLogin(int loginType, String thirdPartyToken, String thirdPartyUid,
                                final UGCallback<LoginResult> callback) {
        checkInitialized();
        ThreadManager.execute(new Runnable() {
            @Override
            public void run() {
                LoginService.getInstance().thirdPartyLogin(loginType, thirdPartyToken, thirdPartyUid,
                        new UGCallback<LoginResult>() {
                    @Override
                    public void onSuccess(LoginResult data) {
                        ThreadManager.runOnMainThread(new Runnable() {
                            @Override
                            public void run() {
                                if (callback != null) callback.onSuccess(data);
                            }
                        });
                    }

                    @Override
                    public void onError(int code, String msg) {
                        ThreadManager.runOnMainThread(new Runnable() {
                            @Override
                            public void run() {
                                if (callback != null) callback.onError(code, msg);
                            }
                        });
                    }
                });
            }
        });
    }

    /**
     * 登出
     *
     * @param callback 登出结果回调
     */
    public void logout(final UGCallback<Void> callback) {
        checkInitialized();
        ThreadManager.execute(new Runnable() {
            @Override
            public void run() {
                LoginService.getInstance().logout(new UGCallback<Void>() {
                    @Override
                    public void onSuccess(Void data) {
                        ThreadManager.runOnMainThread(new Runnable() {
                            @Override
                            public void run() {
                                if (callback != null) callback.onSuccess(null);
                            }
                        });
                    }

                    @Override
                    public void onError(int code, String msg) {
                        ThreadManager.runOnMainThread(new Runnable() {
                            @Override
                            public void run() {
                                if (callback != null) callback.onError(code, msg);
                            }
                        });
                    }
                });
            }
        });
    }

    /**
     * 切换账号（先登出，再打开登录界面）
     */
    public void switchAccount(Activity activity) {
        logout(null);
        login(activity, null);
    }

    // ==================== 支付相关 ====================

    /**
     * 发起支付
     *
     * @param activity    当前Activity
     * @param productId   商品ID
     * @param productName 商品名称
     * @param price       价格
     * @param currency    货币类型
     * @param cpOrderId   游戏方订单号
     * @param cpExtData   游戏方扩展数据（支付结果中原样返回）
     * @param serverId    服务器ID
     * @param roleId      角色ID
     * @param roleName    角色名称
     * @param roleLevel   角色等级
     * @param callback    支付结果回调
     */
    public void pay(Activity activity, String productId, String productName,
                    double price, String currency, String cpOrderId,
                    String cpExtData, String serverId, String roleId,
                    String roleName, int roleLevel,
                    final UGCallback<PayResult> callback) {
        checkInitialized();

        if (activity == null) {
            if (callback != null) callback.onError(-1, "Activity is null");
            return;
        }

        // 先创建订单，再打开支付页面
        ThreadManager.execute(new Runnable() {
            @Override
            public void run() {
                PayService.getInstance().createOrder(productId, productName, price,
                        currency, cpOrderId, cpExtData, serverId, roleId,
                        roleName, roleLevel, new UGCallback<PayResult>() {
                    @Override
                    public void onSuccess(final PayResult result) {
                        ThreadManager.runOnMainThread(new Runnable() {
                            @Override
                            public void run() {
                                // 创建订单成功，打开支付确认页面
                                PayActivity.start(activity, productId, productName,
                                        price, currency, cpOrderId, cpExtData,
                                        serverId, roleId, roleName, roleLevel);
                                if (callback != null) callback.onSuccess(result);
                            }
                        });
                    }

                    @Override
                    public void onError(final int code, final String msg) {
                        ThreadManager.runOnMainThread(new Runnable() {
                            @Override
                            public void run() {
                                if (callback != null) callback.onError(code, msg);
                            }
                        });
                    }
                });
            }
        });
    }

    // ==================== 用户相关 ====================

    /**
     * 获取当前登录用户信息
     *
     * @return 用户信息，未登录返回null
     */
    public UserInfo getCurrentUser() {
        checkInitialized();
        return LoginService.getInstance().getCurrentUser();
    }

    /**
     * 判断是否已登录
     */
    public boolean isLoggedIn() {
        return isInitialized() && LoginService.getInstance().isLoggedIn();
    }

    /**
     * 提交角色信息（进入游戏服务器时调用）
     *
     * @param serverId  服务器ID
     * @param roleId    角色ID
     * @param roleName  角色名称
     * @param roleLevel 角色等级
     * @param callback  操作结果回调
     */
    public void submitRoleInfo(String serverId, String roleId, String roleName,
                               int roleLevel, final UGCallback<Void> callback) {
        checkInitialized();
        UserService.getInstance().submitRoleInfo(serverId, roleId, roleName, roleLevel, callback);
    }

    // ==================== 辅助功能 ====================

    /**
     * 打开用户中心
     */
    public void openUserCenter(Activity activity) {
        checkInitialized();
        // TODO: 启动UserCenterActivity
    }

    /**
     * 打开游客升级页面
     */
    public void openGuestUpgrade(Activity activity) {
        checkInitialized();
        if (activity == null) return;
        GuestUpgradeActivity.start(activity);
    }

    /**
     * 打开WebView页面（用户协议、隐私政策等）
     */
    public void openWebView(Activity activity, String url, String title) {
        checkInitialized();
        if (activity == null) return;
        WebViewActivity.start(activity, url, title);
    }

    /**
     * 获取SDK版本号
     */
    public String getSDKVersion() {
        return SDK_VERSION;
    }

    /**
     * 获取初始化参数
     */
    public InitParams getInitParams() {
        return mInitParams;
    }

    /**
     * 释放SDK资源
     */
    public void destroy() {
        PluginManager.getInstance().destroyAll();
        mIsInitialized = false;
        UGLog.i("UGPlatform destroyed");
    }

    // ==================== 私有方法 ====================

    /**
     * 使用反射方式加载插件
     * 
     * @param className  插件类全限定名
     * @param pluginName 插件名称
     * @param config     插件配置（JSON字符串）
     */
    private void loadPluginByReflection(String className, String pluginName, String config) {
        try {
            UGLog.d("Loading plugin by reflection: " + className);
            
            // 1. 通过反射加载类
            Class<?> pluginClass = Class.forName(className);
            
            // 2. 创建插件实例
            Object pluginInstance = pluginClass.newInstance();
            
            // 3. 验证是否实现了 IPlugin 接口
            if (!(pluginInstance instanceof com.ug.common.plugin.IPlugin)) {
                UGLog.e("Plugin " + className + " does not implement IPlugin interface");
                return;
            }
            
            // 4. 注册并加载插件
            com.ug.common.plugin.IPlugin plugin = (com.ug.common.plugin.IPlugin) pluginInstance;
            PluginManager.getInstance().registerPlugin(plugin, config);
            PluginManager.getInstance().loadPlugin(pluginName);
            
            UGLog.d("Plugin " + pluginName + " loaded successfully via reflection");
            
        } catch (ClassNotFoundException e) {
            UGLog.w("Plugin class not found: " + className + ", please add dependency: " + 
                    className.substring(0, className.lastIndexOf('.')));
        } catch (InstantiationException e) {
            UGLog.e("Failed to instantiate plugin: " + className + ", error: " + e.getMessage());
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            UGLog.e("Illegal access to plugin: " + className + ", error: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            UGLog.e("Failed to load plugin " + className + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void checkInitialized() {
        if (!mIsInitialized) {
            throw new IllegalStateException(
                    "UGPlatform is not initialized. Call UGPlatform.getInstance().init() first.");
        }
    }
}
