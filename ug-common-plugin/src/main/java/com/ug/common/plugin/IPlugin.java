package com.ug.common.plugin;

import android.content.Context;

/**
 * 插件接口
 * 所有SDK插件（如AppsFlyer、Adjust、Firebase等）需要实现此接口
 */
public interface IPlugin {

    /**
     * 插件初始化
     *
     * @param context 上下文
     * @param config  插件配置（JSON格式字符串）
     */
    void init(Context context, String config);

    /**
     * 启动插件
     */
    void start();

    /**
     * 停止插件
     */
    void stop();

    /**
     * 获取插件名称
     */
    String getPluginName();

    /**
     * 获取插件版本
     */
    String getPluginVersion();

    /**
     * 是否已初始化
     */
    boolean isInitialized();

    /**
     * 插件释放资源
     */
    void destroy();
}
