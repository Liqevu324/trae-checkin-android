package com.traecheckin.mobile;

import android.content.Context;

/**
 * 凭证保活的一次性执行逻辑（移植自原版 {@code TokenKeepAlive}）。
 *
 * <p>原版在 v1.4.9 发现「后台定时保活」在国产 ROM 上大面积失效后，
 * 把触发点改成每天首次打开 App，并保留一次静默刷新。本类只负责执行，
 * 触发点由 {@link MainActivity#maybeFirstOpenKeepAlive()} 与
 * {@link MaintenanceReceiver}（03:30 兜底）分别承担。</p>
 *
 * <p>不弹通知、不抛异常；单个账号失败不影响其它账号。</p>
 */
public final class KeepAliveHelper {

    private KeepAliveHelper() {
    }

    /** 返回本次成功刷新的账号数；永不为负、不抛异常。 */
    public static int runOnce(Context ctx) {
        if (ctx == null) return 0;
        Context app = ctx.getApplicationContext();
        if (app == null) app = ctx;
        int ok = 0;
        try {
            AccountStore store = AccountStore.get(app);
            for (AccountStore.Account a : store.accounts()) {
                if (Prefs.isExcluded(app, a.id)) continue;
                if (a.refreshToken == null || a.refreshToken.length() < 10) continue;
                try {
                    if (CheckinEngine.ensureFreshToken(store, a)) ok++;
                } catch (Throwable ignored) {
                    // 一个账号刷新失败不影响其它账号，也不打断首开签到
                }
            }
        } catch (Throwable ignored) {
        }
        return ok;
    }
}
