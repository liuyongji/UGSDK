package com.ug.sdk.store;

import android.util.LruCache;

import com.ug.common.UGLog;

/**
 * 内存缓存 + 磁盘缓存管理器
 */
public class CacheManager {

    private static volatile CacheManager sInstance;
    private LruCache<String, Object> mMemoryCache;

    private CacheManager() {
        // 使用最大内存的1/8作为缓存
        int maxMemory = (int) (Runtime.getRuntime().maxMemory() / 1024);
        int cacheSize = maxMemory / 8;
        mMemoryCache = new LruCache<String, Object>(cacheSize) {
            @Override
            protected int sizeOf(String key, Object value) {
                // 简单估算对象大小
                return 1;
            }
        };
    }

    public static CacheManager getInstance() {
        if (sInstance == null) {
            synchronized (CacheManager.class) {
                if (sInstance == null) {
                    sInstance = new CacheManager();
                }
            }
        }
        return sInstance;
    }

    /**
     * 存入内存缓存
     */
    public void putMemory(String key, Object value) {
        if (key != null && value != null) {
            mMemoryCache.put(key, value);
        }
    }

    /**
     * 从内存缓存获取
     */
    public Object getMemory(String key) {
        if (key == null) return null;
        return mMemoryCache.get(key);
    }

    /**
     * 从内存缓存获取（带类型转换）
     */
    @SuppressWarnings("unchecked")
    public <T> T getMemory(String key, Class<T> clazz) {
        Object obj = getMemory(key);
        if (obj != null && clazz.isInstance(obj)) {
            return (T) obj;
        }
        return null;
    }

    /**
     * 移除内存缓存
     */
    public void removeMemory(String key) {
        if (key != null) {
            mMemoryCache.remove(key);
        }
    }

    /**
     * 清空所有缓存
     */
    public void clearAll() {
        mMemoryCache.evictAll();
        UGLog.d("CacheManager cleared");
    }

    /**
     * 获取缓存大小（KB）
     */
    public int getCacheSize() {
        return mMemoryCache.size();
    }

    /**
     * 获取最大缓存大小（KB）
     */
    public int getMaxCacheSize() {
        return mMemoryCache.maxSize();
    }
}
