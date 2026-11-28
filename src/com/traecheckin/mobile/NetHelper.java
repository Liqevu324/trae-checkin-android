package com.traecheckin.mobile;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.NetworkRequest;
import android.os.Build;

import org.json.JSONObject;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/** 网络就绪预检与网络错误归类；不替代真实 HTTPS 请求。 */
public final class NetHelper {

    private NetHelper() {
    }

    /**
     * 系统是否报告当前网络可承载互联网请求。
     * 不把 VALIDATED 当成硬条件：部分国内 ROM 的网络探测不可达时，实际业务域名仍可访问。
     */
    public static boolean isConnected(Context ctx) {
        try {
            ConnectivityManager cm = (ConnectivityManager) ctx.getApplicationContext()
                    .getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            if (Build.VERSION.SDK_INT >= 23) {
                Network network = cm.getActiveNetwork();
                if (network == null) return false;
                NetworkCapabilities caps = cm.getNetworkCapabilities(network);
                return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
            }
            NetworkInfo info = cm.getActiveNetworkInfo();
            return info != null && info.isConnected();
        } catch (SecurityException e) {
            // 权限被 ROM 异常限制时交给真实请求判断，避免预检误伤正常网络。
            return true;
        } catch (Throwable t) {
            return true;
        }
    }

    /**
     * 签到前等待网络就绪。等价于原版 WorkManager 的 NetworkType.CONNECTED 约束，
     * 但用 Android SDK 自带的 NetworkCallback 实现，不引入 androidx。
     *
     * 回调比 2 秒轮询更早感知 Wi-Fi / 数据恢复，也减少后台唤醒次数；
     * 到时仍未联网就如实返回 false，交给有限重试与补签闹钟处理。
     */
    public static boolean awaitNetwork(Context ctx, long maxWaitMs) {
        if (isConnected(ctx)) return true;
        if (maxWaitMs <= 0) return false;
        if (Build.VERSION.SDK_INT < 23) return pollNetwork(ctx, maxWaitMs);

        ConnectivityManager cm = (ConnectivityManager) ctx.getApplicationContext()
                .getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        final CountDownLatch ready = new CountDownLatch(1);
        NetworkRequest request = new NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build();
        ConnectivityManager.NetworkCallback callback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                ready.countDown();
            }
        };
        boolean registered = false;
        try {
            cm.registerNetworkCallback(request, callback);
            registered = true;
        } catch (Throwable ignored) {
        }
        if (registered) {
            try {
                ready.await(maxWaitMs, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            } catch (Throwable ignored) {
            } finally {
                try {
                    cm.unregisterNetworkCallback(callback);
                } catch (Throwable ignored) {
                }
            }
            return isConnected(ctx);
        }
        return pollNetwork(ctx, maxWaitMs);
    }

    /** 老设备 / 回调注册失败时的轮询兜底。 */
    private static boolean pollNetwork(Context ctx, long maxWaitMs) {
        long deadline = System.currentTimeMillis() + maxWaitMs;
        while (System.currentTimeMillis() < deadline) {
            try {
                Thread.sleep(2000L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
            if (isConnected(ctx)) return true;
        }
        return isConnected(ctx);
    }

    /** 引擎输出中的稳定网络错误标记。 */
    public static boolean isNetworkError(JSONObject result) {
        return result != null && result.optBoolean("network_error", false);
    }

    /** 429/408/5xx/上游拥塞：可延后补签，但不能当成账号/设备失败。 */
    public static boolean isRetryable(JSONObject result) {
        return result != null && (result.optBoolean("retryable", false)
                || "retryable".equals(result.optString("error_type")));
    }

    /** 兼容旧历史记录：旧版没有 error_type，只能由错误文案归类。 */
    public static boolean isNetworkMessage(String message) {
        return message != null && message.startsWith("网络错误");
    }
}
