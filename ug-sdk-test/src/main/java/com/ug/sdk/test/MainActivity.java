package com.ug.sdk.test;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ug.common.data.InitParams;
import com.ug.common.data.LoginResult;
import com.ug.common.data.PayResult;
import com.ug.common.data.UGCallback;
import com.ug.common.data.UGInitCallback;
import com.ug.common.data.UserInfo;
import com.ug.sdk.UGPlatform;

/**
 * UGSDK Demo 主界面
 * 演示游戏层如何接入和调用 UGSDK 的各 API
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "UGSDK-Demo";

    private TextView mTvStatus;
    private TextView mTvUserInfo;
    private Button mBtnInit;
    private Button mBtnLogin;
    private Button mBtnGuestLogin;
    private Button mBtnAutoLogin;
    private Button mBtnLogout;
    private Button mBtnPay;
    private Button mBtnUserCenter;
    private Button mBtnGuestUpgrade;
    private Button mBtnWebView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setListeners();
    }

    private void initViews() {
        mTvStatus = findViewById(R.id.tv_status);
        mTvUserInfo = findViewById(R.id.tv_user_info);
        mBtnInit = findViewById(R.id.btn_init);
        mBtnLogin = findViewById(R.id.btn_login);
        mBtnGuestLogin = findViewById(R.id.btn_guest_login);
        mBtnAutoLogin = findViewById(R.id.btn_auto_login);
        mBtnLogout = findViewById(R.id.btn_logout);
        mBtnPay = findViewById(R.id.btn_pay);
        mBtnUserCenter = findViewById(R.id.btn_user_center);
        mBtnGuestUpgrade = findViewById(R.id.btn_guest_upgrade);
        mBtnWebView = findViewById(R.id.btn_webview);
    }

    private void setListeners() {
        // 1. 初始化SDK
        mBtnInit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                initSDK();
            }
        });

        // 2. 登录（显示登录UI）
        mBtnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doLogin();
            }
        });

        // 3. 游客登录（无需UI）
        mBtnGuestLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doGuestLogin();
            }
        });

        // 4. 自动登录
        mBtnAutoLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doAutoLogin();
            }
        });

        // 5. 登出
        mBtnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doLogout();
            }
        });

        // 6. 支付
        mBtnPay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doPay();
            }
        });

        // 7. 用户中心
        mBtnUserCenter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UGPlatform.getInstance().openUserCenter(MainActivity.this);
            }
        });

        // 8. 游客升级
        mBtnGuestUpgrade.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UGPlatform.getInstance().openGuestUpgrade(MainActivity.this);
            }
        });

        // 9. WebView
        mBtnWebView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UGPlatform.getInstance().openWebView(MainActivity.this,
                        "https://www.google.com", "Privacy Policy");
            }
        });
    }

    // ===== SDK API 调用示例 =====

    /**
     * 初始化SDK（包含本地初始化和后端游戏配置加载）
     * 游戏启动时首先调用
     */
    private void initSDK() {
        Log.d(TAG, "Initializing UGSDK...");

        String gameId = "200139";
        String gameKey = "1023148ccfd77d4813643a4560644278";
        String gameVersion = "1.0.0";  // 游戏版本号
        InitParams params = new InitParams.Builder(gameId, gameKey)
                .setChannelId("google_play")
                .setGameVersion(gameVersion)                    // 设置游戏版本号
                .setDebug(true)                              // 开启调试日志
                .setEnableGoogleLogin(true)                  // 启用Google登录
                .setEnableFacebookLogin(true)                // 启用Facebook登录
                .setEnableAppsFlyer(false)                    // 启用AppsFlyer
                .setEnableBugly(true)
                .setAppsFlyerKey("your_appsflyer_dev_key")
                .setBuglyAppId("df799d962a")
                .build();

        mTvStatus.setText("Initializing SDK...");
        Log.d(TAG, "Calling UGPlatform.gameInit...");
        
        // 调用gameInit，内部会自动完成init和后端接口调用
        UGPlatform.getInstance().gameInit(params, getApplicationContext(), new UGInitCallback() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "游戏初始化成功");
                
                // 只有成功才显示Toast
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        mTvStatus.setText("SDK Initialized! Game Init Success!");
                        Toast.makeText(MainActivity.this, "UGSDK 初始化成功", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(int code, String msg) {
                Log.e(TAG, "游戏初始化失败: code=" + code + ", msg=" + msg);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        mTvStatus.setText("Game Init Failed: " + msg);
                        // 失败时不显示Toast，只更新状态文本
                    }
                });
            }
        });
    }

    /**
     * 显示登录界面
     */
    private void doLogin() {
        if (!checkInit()) return;

        Log.d(TAG, "Starting login...");
        UGPlatform.getInstance().login(this, new UGCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult data) {
                Log.d(TAG, "Login success: " + data.getUserInfo().getUserName());
                updateUserInfoUI(data.getUserInfo());
            }

            @Override
            public void onError(int code, String msg) {
                Log.e(TAG, "Login error: code=" + code + ", msg=" + msg);
                mTvStatus.setText("Login failed: " + msg);
            }
        });
    }

    /**
     * 游客登录
     */
    private void doGuestLogin() {
        if (!checkInit()) return;

        Log.d(TAG, "Starting guest login...");
        UGPlatform.getInstance().guestLogin(new UGCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult data) {
                Log.d(TAG, "Guest login success");
                updateUserInfoUI(data.getUserInfo());
            }

            @Override
            public void onError(int code, String msg) {
                Log.e(TAG, "Guest login error: " + msg);
                mTvStatus.setText("Guest login failed: " + msg);
            }
        });
    }

    /**
     * 自动登录
     */
    private void doAutoLogin() {
        if (!checkInit()) return;

        Log.d(TAG, "Starting auto login...");
        UGPlatform.getInstance().autoLogin(new UGCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult data) {
                Log.d(TAG, "Auto login success");
                updateUserInfoUI(data.getUserInfo());
            }

            @Override
            public void onError(int code, String msg) {
                Log.e(TAG, "Auto login error: " + msg);
                mTvStatus.setText("Auto login failed: " + msg);
            }
        });
    }

    /**
     * 登出
     */
    private void doLogout() {
        if (!checkInit()) return;

        Log.d(TAG, "Logging out...");
        UGPlatform.getInstance().logout(new UGCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                Log.d(TAG, "Logout success");
                mTvStatus.setText("Logged out");
                mTvUserInfo.setText("Not logged in");
            }

            @Override
            public void onError(int code, String msg) {
                Log.e(TAG, "Logout error: " + msg);
            }
        });
    }

    /**
     * 发起支付
     */
    private void doPay() {
        if (!checkInit()) return;
        if (!UGPlatform.getInstance().isLoggedIn()) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "Starting payment...");
        UGPlatform.getInstance().pay(this,
                "com.game.diamond_100",     // productId
                "100 Diamonds",             // productName
                9.99,                       // price (USD)
                "USD",                      // currency
                "CP_ORDER_" + System.currentTimeMillis(),  // cpOrderId
                "{\"custom\":\"data\"}",    // cpExtData
                "server_01",                // serverId
                "role_001",                 // roleId
                "HeroPlayer",               // roleName
                50,                         // roleLevel
                new UGCallback<PayResult>() {
                    @Override
                    public void onSuccess(PayResult data) {
                        Log.d(TAG, "Pay success: orderId=" + data.getOrderInfo().getOrderId());
                        mTvStatus.setText("Payment success!");
                    }

                    @Override
                    public void onError(int code, String msg) {
                        Log.e(TAG, "Pay error: " + msg);
                        mTvStatus.setText("Payment failed: " + msg);
                    }
                });
    }

    // ===== 辅助方法 =====

    /**
     * 检查SDK是否已初始化
     */
    private boolean checkInit() {
        if (!UGPlatform.getInstance().isInitialized()) {
            Toast.makeText(this, "Please init SDK first!", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    /**
     * 更新UI显示用户信息
     */
    private void updateUserInfoUI(UserInfo userInfo) {
        if (userInfo != null) {
            mTvStatus.setText("Logged in");
            String info = "User: " + userInfo.getUserName() + "\n" +
                    "UID: " + userInfo.getUid() + "\n" +
                    "LoginType: " + getLoginTypeName(userInfo.getLoginType());
            mTvUserInfo.setText(info);
        }
    }

    /**
     * 获取登录类型名称
     */
    private String getLoginTypeName(int loginType) {
        switch (loginType) {
            case 1: return "Guest";
            case 2: return "Account";
            case 3: return "Google";
            case 4: return "Facebook";
            case 5: return "Twitter";
            case 6: return "Apple";
            default: return "Unknown(" + loginType + ")";
        }
    }
}
