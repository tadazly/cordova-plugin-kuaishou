package com.tadazly.kuaishou;

import android.app.Activity;
import android.util.Log;

import com.kwai.monitor.log.TurboAgent;
import com.kwai.monitor.log.TurboConfig;

import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaArgs;
import org.apache.cordova.CordovaPlugin;
import org.json.JSONException;

/**
 * 快手监测 SDK Cordova 插件
 *
 * JS service name: Kuaishou
 *
 */
public class KuaishouCordovaPlugin extends CordovaPlugin {
    public final static String LOG_TAG = "plugin.Kuaishou";
    private static String APP_ID;
    private static String APP_NAME = "seerqihang";

    // 标记是否初始化过 SDK
    private static boolean hasInitSdk = false;

    @Override
    protected void pluginInitialize() {
        super.pluginInitialize();
        APP_ID = webView.getPreferences().getString("KUAISHOU_APPID", "");
        Log.d(LOG_TAG, "Kuaishou pluginInitialize");
    }

    @Override
    public boolean execute(String action, CordovaArgs args, CallbackContext callbackContext) throws JSONException {
        Log.d(LOG_TAG, "Kuaishou Action " + action);

        if (action.equals("init")) {
            return this.init(args, callbackContext);
        }

        if (!hasInitSdk) {
            Log.e(LOG_TAG, "Kuaishou not Init !");
            callbackContext.error("Kuaishou not Init ! Please Call init First !");
            return false;
        }

        if (action.equals("onRegister")) {
            return this.onRegister(args, callbackContext);
        }
        else if (action.equals("onPay")) {
            return this.onPay(args, callbackContext);
        }
        else if (action.equals("onPageResume")) {
            return this.onPageResume(args, callbackContext);
        }
        else if (action.equals("onPagePause")) {
            return this.onPagePause(args, callbackContext);
        }

        return false;
    }

    /**
     * 初始化快手监测 SDK
     *
     * args:
     * 0 appId       快手平台申请的 appId
     * 1 appName     申请 appId 时填写的英文 appName
     * 2 appChannel  渠道号
     * 3 enableDebug 是否开启日志
     */
    private boolean init(CordovaArgs args, CallbackContext callbackContext) throws JSONException {
        if (hasInitSdk) {
            callbackContext.success();
            return true;
        }

        String appId = args.getString(0);
        String appName = args.getString(1);
        String appChannel = args.getString(2);
        boolean enableDebug = args.getBoolean(3);

        if (isEmpty(appId)) {
            appId = APP_ID;
        }
        if (isEmpty(appName)) {
            appName = APP_NAME;
        }
        if (appChannel == null) {
            appChannel = "";
        }

        try {
            final Activity activity = cordova.getActivity();

            TurboConfig config = TurboConfig.TurboConfigBuilder.create(activity)
                    .setAppId(appId)
                    .setAppName(appName)
                    .setAppChannel(appChannel)
                    .setEnableDebug(enableDebug)
                    .build();

            TurboAgent.init(config);

            TurboAgent.onAppActive();

            hasInitSdk = true;
            callbackContext.success();
        } catch (Exception e) {
            Log.e(LOG_TAG, "Kuaishou init Error: Failed to init !", e);
            callbackContext.error("Kuaishou init Error: Failed to Init, " + e.toString());
        }

        return true;
    }

    /**
     * 注册账号事件
     *
     * 快手 SDK 标准接口没有 userId 参数，这里保留 JS 层 userId 入参但不传给 SDK，
     * 方便和项目内其它渠道插件保持调用风格一致。
     */
    private boolean onRegister(CordovaArgs args, CallbackContext callbackContext) {
        try {
            TurboAgent.onRegister();
            callbackContext.success();
        } catch (Exception e) {
            Log.e(LOG_TAG, "Kuaishou onRegister Error", e);
            callbackContext.error("Kuaishou onRegister Error: " + e.toString());
        }
        return true;
    }

    /**
     * 付费事件
     *
     * args:
     * 0 amount 付费金额，单位元
     */
    private boolean onPay(CordovaArgs args, CallbackContext callbackContext) throws JSONException {
        double amount = args.getDouble(0);

        try {
            TurboAgent.onPay(amount);
            callbackContext.success();
        } catch (Exception e) {
            Log.e(LOG_TAG, "Kuaishou onPay Error", e);
            callbackContext.error("Kuaishou onPay Error: " + e.toString());
        }

        return true;
    }

    /**
     * 请求进入游戏的时候调用
     */
    private boolean onPageResume(CordovaArgs args, CallbackContext callbackContext) {
        try {
            TurboAgent.onPageResume();
            callbackContext.success();
        } catch (Exception e) {
            Log.e(LOG_TAG, "Kuaishou onPageResume Error", e);
            callbackContext.error("Kuaishou onPageResume Error: " + e.toString());
        }

        return true;
    }

    /**
     * 离开游戏页面时调用
     */
    private boolean onPagePause(CordovaArgs args, CallbackContext callbackContext) {
        try {
            TurboAgent.onPagePause();
            callbackContext.success();
        } catch (Exception e) {
            Log.e(LOG_TAG, "Kuaishou onPagePause Error", e);
            callbackContext.error("Kuaishou onPagePause Error: " + e.toString());
        }

        return true;
    }

    private static boolean isEmpty(String value) {
        return value == null || value.length() == 0;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}