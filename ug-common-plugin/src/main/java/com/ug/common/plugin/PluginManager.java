package com.ug.common.plugin;

import android.content.Context;
import android.text.TextUtils;

import com.ug.common.UGLog;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 插件管理器
 * 负责插件的注册、注销、加载和管理
 * 采用单例模式，保证全局唯一
 */
public class PluginManager {

    private static volatile PluginManager sInstance;

    private final Map<String, IPlugin> mPluginMap = new ConcurrentHashMap<>();
    private final Map<String, String> mPluginConfigMap = new ConcurrentHashMap<>();
    private Context mContext;
    private boolean mIsInitialized = false;

    private PluginManager() {}

    public static PluginManager getInstance() {
        if (sInstance == null) {
            synchronized (PluginManager.class) {
                if (sInstance == null) {
                    sInstance = new PluginManager();
                }
            }
        }
        return sInstance;
    }

    /**
     * 初始化插件管理器
     */
    public void init(Context context) {
        if (mIsInitialized) return;
        mContext = context.getApplicationContext();
        mIsInitialized = true;
        UGLog.d("PluginManager initialized");
    }

    /**
     * 注册插件
     *
     * @param plugin 插件实例
     * @param config 插件配置JSON字符串
     */
    public void registerPlugin(IPlugin plugin, String config) {
        if (plugin == null) {
            UGLog.e("registerPlugin: plugin is null");
            return;
        }
        String name = plugin.getPluginName();
        if (TextUtils.isEmpty(name)) {
            UGLog.e("registerPlugin: plugin name is empty");
            return;
        }

        if (mPluginMap.containsKey(name)) {
            UGLog.w("registerPlugin: plugin [" + name + "] already registered, replacing...");
            unregisterPlugin(name);
        }

        mPluginMap.put(name, plugin);
        mPluginConfigMap.put(name, config);
        UGLog.d("Plugin registered: " + name + " v" + plugin.getPluginVersion());
    }

    /**
     * 加载并初始化指定插件
     *
     * @param pluginName 插件名称
     */
    public void loadPlugin(String pluginName) {
        IPlugin plugin = mPluginMap.get(pluginName);
        if (plugin == null) {
            UGLog.e("loadPlugin: plugin [" + pluginName + "] not registered");
            return;
        }

        if (plugin.isInitialized()) {
            UGLog.w("loadPlugin: plugin [" + pluginName + "] already initialized");
            return;
        }

        String config = mPluginConfigMap.get(pluginName);
        plugin.init(mContext, config != null ? config : "");
        plugin.start();
        UGLog.d("Plugin loaded and started: " + pluginName);
    }

    /**
     * 停止并卸载指定插件
     *
     * @param pluginName 插件名称
     */
    public void unloadPlugin(String pluginName) {
        IPlugin plugin = mPluginMap.get(pluginName);
        if (plugin == null) {
            UGLog.e("unloadPlugin: plugin [" + pluginName + "] not found");
            return;
        }

        plugin.stop();
        UGLog.d("Plugin unloaded: " + pluginName);
    }

    /**
     * 注销（移除）指定插件
     *
     * @param pluginName 插件名称
     */
    public void unregisterPlugin(String pluginName) {
        IPlugin plugin = mPluginMap.remove(pluginName);
        mPluginConfigMap.remove(pluginName);
        if (plugin != null) {
            plugin.destroy();
            UGLog.d("Plugin unregistered: " + pluginName);
        }
    }

    /**
     * 获取指定插件
     *
     * @param pluginName 插件名称
     * @return 插件实例，未找到返回null
     */
    public IPlugin getPlugin(String pluginName) {
        return mPluginMap.get(pluginName);
    }

    /**
     * 加载所有已注册的插件
     */
    public void loadAllPlugins() {
        for (String name : mPluginMap.keySet()) {
            loadPlugin(name);
        }
    }

    /**
     * 停止所有插件
     */
    public void stopAllPlugins() {
        for (IPlugin plugin : mPluginMap.values()) {
            if (plugin.isInitialized()) {
                plugin.stop();
            }
        }
    }

    /**
     * 销毁所有插件并清空管理器
     */
    public void destroyAll() {
        for (IPlugin plugin : mPluginMap.values()) {
            plugin.destroy();
        }
        mPluginMap.clear();
        mPluginConfigMap.clear();
        mIsInitialized = false;
        UGLog.d("PluginManager destroyed");
    }

    /**
     * 判断指定插件是否已注册
     */
    public boolean isPluginRegistered(String pluginName) {
        return mPluginMap.containsKey(pluginName);
    }

    /**
     * 判断指定插件是否已加载
     */
    public boolean isPluginLoaded(String pluginName) {
        IPlugin plugin = mPluginMap.get(pluginName);
        return plugin != null && plugin.isInitialized();
    }
}
