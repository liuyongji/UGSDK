package com.ug.common.plugin;

/**
 * 插件配置项
 */
public class PluginConfig {

    private String pluginName;
    private String pluginClass;         // 插件实现类全限定名
    private String pluginVersion;
    private boolean enabled;
    private String configJson;          // 插件自定义配置JSON

    public PluginConfig() {}

    public PluginConfig(String pluginName, String pluginClass, String pluginVersion, boolean enabled) {
        this.pluginName = pluginName;
        this.pluginClass = pluginClass;
        this.pluginVersion = pluginVersion;
        this.enabled = enabled;
    }

    public String getPluginName() { return pluginName; }
    public String getPluginClass() { return pluginClass; }
    public String getPluginVersion() { return pluginVersion; }
    public boolean isEnabled() { return enabled; }
    public String getConfigJson() { return configJson; }

    public void setPluginName(String pluginName) { this.pluginName = pluginName; }
    public void setPluginClass(String pluginClass) { this.pluginClass = pluginClass; }
    public void setPluginVersion(String pluginVersion) { this.pluginVersion = pluginVersion; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void setConfigJson(String configJson) { this.configJson = configJson; }

    @Override
    public String toString() {
        return "PluginConfig{" +
                "pluginName='" + pluginName + '\'' +
                ", pluginVersion='" + pluginVersion + '\'' +
                ", enabled=" + enabled +
                '}';
    }
}
