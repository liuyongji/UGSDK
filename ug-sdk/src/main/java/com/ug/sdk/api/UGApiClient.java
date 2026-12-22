package com.ug.sdk.api;

import com.ug.common.UGLog;

import org.json.JSONObject;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * HTTP网络请求客户端
 * 基于OkHttp封装，支持GET/POST请求
 */
public class UGApiClient {

    private static final MediaType MEDIA_TYPE_JSON = MediaType.parse("application/json; charset=utf-8");
    private static final int CONNECT_TIMEOUT = 30;   // 秒
    private static final int READ_TIMEOUT = 30;      // 秒
    private static final int WRITE_TIMEOUT = 30;     // 秒

    private static volatile UGApiClient sInstance;
    private final OkHttpClient mHttpClient;

    private String mDeviceId;
    private String mGameId;
    private String mChannelId;
    private String mToken;
    private String mAppKey;
    private String mSdkVersion;
    private String mGameVersion;
    private String mUid;

    private UGApiClient() {
        mHttpClient = new OkHttpClient.Builder()
                .connectTimeout(CONNECT_TIMEOUT, TimeUnit.SECONDS)
                .readTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
                .writeTimeout(WRITE_TIMEOUT, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();
    }

    public static UGApiClient getInstance() {
        if (sInstance == null) {
            synchronized (UGApiClient.class) {
                if (sInstance == null) {
                    sInstance = new UGApiClient();
                }
            }
        }
        return sInstance;
    }

    /**
     * 设置公共参数
     */
    public void init(String deviceId, String gameId, String channelId) {
        this.mDeviceId = deviceId;
        this.mGameId = gameId;
        this.mChannelId = channelId;
    }
    
    /**
     * 设置加密相关参数
     */
    public void setEncryptionParams(String appKey, String sdkVersion, String gameVersion) {
        this.mAppKey = appKey;
        this.mSdkVersion = sdkVersion;
        this.mGameVersion = gameVersion;
    }
    
    /**
     * 设置用户ID（登录后）
     */
    public void setUid(String uid) {
        this.mUid = uid;
    }

    /**
     * 设置用户Token（登录成功后设置）
     */
    public void setToken(String token) {
        this.mToken = token;
    }

    /**
     * 执行GET请求
     */
    public void get(UGApiRequest apiRequest, final UGApiCallback callback) {
        // 添加公共参数
        addCommonParams(apiRequest);

        // 签名
        if (apiRequest.isNeedSign()) {
            String sign = SignUtil.sign(apiRequest.getParams(), apiRequest.getTimestamp());
            apiRequest.addParam("sign", sign);
        }
        apiRequest.addParam("timestamp", String.valueOf(apiRequest.getTimestamp()));

        String fullUrl = apiRequest.buildFullUrl();
        
        // 打印请求日志
        UGLog.i("==================== HTTP GET 请求 ====================");
        UGLog.i("URL: " + fullUrl);
        UGLog.i("请求参数: " + formatParams(apiRequest.getParams()));
        UGLog.d("GET >>> " + fullUrl);

        Request.Builder builder = new Request.Builder().url(fullUrl).get();
        addCommonHeaders(builder, apiRequest);

        mHttpClient.newCall(builder.build()).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                UGLog.e("GET 请求失败: " + e.getMessage());
                UGLog.e("失败URL: " + fullUrl);
                if (callback != null) {
                    callback.onError(-1, "Network error: " + e.getMessage());
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                handleResponse(response, callback, apiRequest);
            }
        });
    }

    /**
     * 执行POST请求（Form表单）
     */
    public void post(UGApiRequest apiRequest, final UGApiCallback callback) {
        // 打印请求前日志
        UGLog.i("==================== HTTP POST 请求 ====================");
        UGLog.i("URL: " + apiRequest.getUrl());
        UGLog.i("请求前参数: " + formatParams(apiRequest.getParams()));
        
        // 如果需要加密，先加密参数
        if (apiRequest.isNeedEncryption()) {
            encryptRequest(apiRequest);
            UGLog.i("加密后参数: " + formatParams(apiRequest.getParams()));
        } else if (apiRequest.isNeedSign()) {
            // 否则使用签名方式
            String sign = SignUtil.sign(apiRequest.getParams(), apiRequest.getTimestamp());
            apiRequest.addParam("sign", sign);
        }
        apiRequest.addParam("timestamp", String.valueOf(apiRequest.getTimestamp()));

        FormBody.Builder formBuilder = new FormBody.Builder();
        for (Map.Entry<String, String> entry : apiRequest.getParams().entrySet()) {
            if (entry.getValue() != null) {
                formBuilder.add(entry.getKey(), entry.getValue());
            }
        }

        UGLog.d("POST >>> " + apiRequest.getUrl());

        Request.Builder builder = new Request.Builder()
                .url(apiRequest.getUrl())
                .post(formBuilder.build());
        addCommonHeaders(builder, apiRequest);

        mHttpClient.newCall(builder.build()).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                UGLog.e("POST 请求失败: " + e.getMessage());
                UGLog.e("失败URL: " + apiRequest.getUrl());
                if (callback != null) {
                    callback.onError(-1, "Network error: " + e.getMessage());
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                handleResponse(response, callback, apiRequest);
            }
        });
    }

    /**
     * 执行POST请求（JSON Body）
     */
    public void postJson(UGApiRequest apiRequest, final UGApiCallback callback) {
        // 打印请求前日志
        UGLog.i("==================== HTTP POST JSON 请求 ====================");
        UGLog.i("URL: " + apiRequest.getUrl());
        
        addCommonParams(apiRequest);

        String jsonBody = apiRequest.getJsonBody();
        if (jsonBody == null) {
            jsonBody = new JSONObject(apiRequest.getParams()).toString();
        }
        
        UGLog.i("请求JSON: " + jsonBody);

        UGLog.d("POST JSON >>> " + apiRequest.getUrl() + " body:" + jsonBody);

        RequestBody body = RequestBody.create(jsonBody, MEDIA_TYPE_JSON);
        Request.Builder builder = new Request.Builder()
                .url(apiRequest.getUrl())
                .post(body);
        addCommonHeaders(builder, apiRequest);

        mHttpClient.newCall(builder.build()).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                UGLog.e("POST JSON 请求失败: " + e.getMessage());
                UGLog.e("失败URL: " + apiRequest.getUrl());
                if (callback != null) {
                    callback.onError(-1, "Network error: " + e.getMessage());
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                handleResponse(response, callback, apiRequest);
            }
        });
    }

    // ===== 私有方法 =====

    /**
     * 加密请求参数
     */
    private void encryptRequest(UGApiRequest request) {
        if (mAppKey == null || mGameId == null || mSdkVersion == null || mGameVersion == null) {
            UGLog.w("加密参数未初始化，使用普通请求模式");
            return;
        }
        
        // 判断是否已登录
        if (mUid != null && mToken != null) {
            // 登录后加密
            EncryptionHelper.encryptRequestAfterLogin(
                    request.getParams(),
                    mAppKey,
                    mGameId,
                    mSdkVersion,
                    mGameVersion,
                    mUid,
                    mToken
            );
        } else {
            // 登录前加密
            EncryptionHelper.encryptRequest(
                    request.getParams(),
                    mAppKey,
                    mGameId,
                    mSdkVersion,
                    mGameVersion
            );
        }
    }

    private void addCommonParams(UGApiRequest request) {
        if (mGameId != null) request.addParam("game_id", mGameId);
        if (mChannelId != null) request.addParam("channel_id", mChannelId);
        if (mDeviceId != null) request.addParam("device_id", mDeviceId);
        if (mToken != null) request.addParam("token", mToken);
    }

    private void addCommonHeaders(Request.Builder builder, UGApiRequest request) {
        builder.addHeader("User-Agent", "UGSDK-Android/" + "1.0.0");
        builder.addHeader("Accept", "application/json");
        builder.addHeader("Content-Type", "application/x-www-form-urlencoded");

        // 添加自定义请求头
        for (Map.Entry<String, String> entry : request.getHeaders().entrySet()) {
            builder.addHeader(entry.getKey(), entry.getValue());
        }
    }

    private void handleResponse(Response response, UGApiCallback callback, UGApiRequest apiRequest) {
        try {
            if (!response.isSuccessful()) {
                UGLog.e("HTTP 响应错误: " + response.code());
                UGLog.e("错误信息: " + response.message());
                UGLog.e("请求URL: " + (apiRequest != null ? apiRequest.getUrl() : "unknown"));
                if (callback != null) {
                    callback.onError(response.code(), "HTTP error: " + response.message());
                }
                return;
            }

            String body = response.body() != null ? response.body().string() : "";
            
            // 打印原始响应日志
            UGLog.i("==================== HTTP 响应 ====================");
            UGLog.i("请求URL: " + (apiRequest != null ? apiRequest.getUrl() : "unknown"));
            UGLog.i("HTTP状态码: " + response.code());
            UGLog.i("原始响应: " + body);

            // 如果需要解密，先解密响应
            String decryptedBody = body;
            if (apiRequest != null && apiRequest.isNeedEncryption() && mAppKey != null) {
                if (mUid != null && mToken != null) {
                    // 登录后解密
                    decryptedBody = EncryptionHelper.decryptResponseAfterLogin(
                            body, mAppKey, mUid, mToken);
                } else {
                    // 登录前解密
                    decryptedBody = EncryptionHelper.decryptResponse(body, mAppKey);
                }
                
                if (decryptedBody.isEmpty()) {
                    UGLog.w("响应解密失败，使用原始数据");
                    decryptedBody = body;
                } else {
                    UGLog.i("解密后响应: " + decryptedBody);
                }
            }

            UGApiResponse apiResponse = UGApiResponse.fromJson(decryptedBody);
            UGLog.i("响应结果: code=" + apiResponse.getCode() + ", msg=" + apiResponse.getMsg());
            UGLog.i("===================================================");
            
            if (callback != null) {
                callback.onSuccess(apiResponse);
            }
        } catch (Exception e) {
            UGLog.e("处理响应异常: " + e.getMessage());
            e.printStackTrace();
            if (callback != null) {
                callback.onError(-1, "Parse error: " + e.getMessage());
            }
        }
    }
    
    /**
     * 格式化参数为可读字符串
     */
    private String formatParams(Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        boolean first = true;
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (!first) {
                sb.append(", ");
            }
            sb.append(entry.getKey()).append("=").append(entry.getValue());
            first = false;
        }
        sb.append("}");
        return sb.toString();
    }
}
