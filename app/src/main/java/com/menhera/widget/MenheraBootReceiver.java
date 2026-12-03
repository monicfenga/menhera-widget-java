package com.menhera.widget;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * 开机 / 应用更新后恢复走时与轮播闹钟。
 */
public class MenheraBootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        boolean boot = Intent.ACTION_BOOT_COMPLETED.equals(action);
        boolean replaced = Intent.ACTION_MY_PACKAGE_REPLACED.equals(action);
        if (boot || replaced) {
            MenheraBaseWidgetProvider.startTickAlarm(context);
            WidgetPrefs prefs = new WidgetPrefs(context);
            if (prefs.isCycleEnabled()) {
                MenheraBaseWidgetProvider.startCycleAlarm(context);
            }
        }
    }
}
