package com.traecheckin.mobile;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * 开机 / 应用更新后自启：重新注册每日自动签到闹钟（闹钟在重启后会丢失）。
 */
public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent == null ? null : intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)) {
            // 开机 / 升级 / 用户改时间：原闹钟会错位或被清除，统一重新校准。
            AutoScheduler.rescheduleForce(context.getApplicationContext());
        }
    }
}
