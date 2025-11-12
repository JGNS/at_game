package com.antong.keyboard.sa.utils;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.LruCache;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 简单的图片加载工具类
 * 支持网络图片加载和缓存
 */
public class ImageLoader {
    
    private static ImageLoader instance;
    private LruCache<String, Bitmap> memoryCache;
    private ExecutorService executorService;
    private Handler mainHandler;
    
    private ImageLoader() {
        // 获取应用可用内存的1/8作为缓存大小
        final int maxMemory = (int) (Runtime.getRuntime().maxMemory() / 1024);
        final int cacheSize = maxMemory / 8;
        
        memoryCache = new LruCache<String, Bitmap>(cacheSize) {
            @Override
            protected int sizeOf(String key, Bitmap bitmap) {
                return bitmap.getByteCount() / 1024;
            }
        };
        
        executorService = Executors.newFixedThreadPool(3);
        mainHandler = new Handler(Looper.getMainLooper());
    }
    
    public static ImageLoader getInstance() {
        if (instance == null) {
            synchronized (ImageLoader.class) {
                if (instance == null) {
                    instance = new ImageLoader();
                }
            }
        }
        return instance;
    }
    
    /**
     * 加载图片
     * @param url 图片URL
     * @param callback 加载回调
     */
    public void loadImage(String url, ImageLoadCallback callback) {
        if (TextUtils.isEmpty(url)) {
            if (callback != null) {
                mainHandler.post(() -> callback.onLoadFailed("URL is empty"));
            }
            return;
        }
        
        // 先从缓存中获取
        Bitmap cachedBitmap = memoryCache.get(url);
        if (cachedBitmap != null && !cachedBitmap.isRecycled()) {
            if (callback != null) {
                mainHandler.post(() -> callback.onLoadSuccess(cachedBitmap));
            }
            return;
        }
        
        // 从网络加载
        executorService.execute(() -> {
            try {
                Bitmap bitmap = downloadBitmap(url);
                if (bitmap != null) {
                    // 放入缓存
                    memoryCache.put(url, bitmap);
                    if (callback != null) {
                        mainHandler.post(() -> callback.onLoadSuccess(bitmap));
                    }
                } else {
                    if (callback != null) {
                        mainHandler.post(() -> callback.onLoadFailed("Download failed"));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                if (callback != null) {
                    mainHandler.post(() -> callback.onLoadFailed(e.getMessage()));
                }
            }
        });
    }
    
    /**
     * 从网络下载图片
     */
    private Bitmap downloadBitmap(String urlString) {
        HttpURLConnection connection = null;
        InputStream inputStream = null;
        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);
            connection.setRequestMethod("GET");
            connection.connect();
            
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                inputStream = connection.getInputStream();
                return BitmapFactory.decodeStream(inputStream);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            if (connection != null) {
                connection.disconnect();
            }
        }
        return null;
    }
    
    /**
     * 清除缓存
     */
    public void clearCache() {
        memoryCache.evictAll();
    }
    
    /**
     * 图片加载回调接口
     */
    public interface ImageLoadCallback {
        void onLoadSuccess(Bitmap bitmap);
        void onLoadFailed(String error);
    }
}

