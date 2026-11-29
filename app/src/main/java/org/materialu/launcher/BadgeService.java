package org.materialu.launcher;

import android.os.Handler;
import android.os.Looper;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

import java.util.HashMap;
import java.util.Map;

/** Conta le notifiche per app per mostrare un pallino sull'icona. Si attiva dalle impostazioni di sistema. */
public class BadgeService extends NotificationListenerService {
    private static volatile Map<String, Integer> counts = new HashMap<>();
    private static volatile Runnable listener;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    static boolean has(String pkg) {
        Integer n = counts.get(pkg);
        return n != null && n > 0;
    }

    /** Chiamato sul thread principale ogni volta che i conteggi cambiano. */
    static void setListener(Runnable r) {
        listener = r;
    }

    @Override
    public void onListenerConnected() {
        recount();
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        recount();
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) {
        recount();
    }

    private void recount() {
        Map<String, Integer> m = new HashMap<>();
        try {
            StatusBarNotification[] list = getActiveNotifications();
            if (list != null) {
                for (StatusBarNotification s : list) {
                    if (s.isOngoing() || (s.getNotification().flags & android.app.Notification.FLAG_GROUP_SUMMARY) != 0) continue;
                    m.merge(s.getPackageName(), 1, Integer::sum);
                }
            }
        } catch (Exception ignored) {
        }
        counts = m;
        MAIN.post(() -> {
            Runnable r = listener;
            if (r != null) r.run();
        });
    }
}
