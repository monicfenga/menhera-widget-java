package com.menhera.widget;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 小组件核心逻辑：渲染、走时闹钟、轮播、点击切换。
 * 行为与 v3.0 反编译产物逐条对齐，翻译自 MenheraBaseWidgetProvider.smali。
 */
public abstract class MenheraBaseWidgetProvider extends AppWidgetProvider {

    public static final String ACTION_CYCLE = "com.menhera.widget.CYCLE";
    public static final String ACTION_NEXT = "com.menhera.widget.NEXT";
    public static final String ACTION_TICK = "com.menhera.widget.TICK";
    private static final String ACTION_FORMAT = "com.menhera.widget.FORMAT";

    private static final int FORMAT_PI_REQ = 2;
    private static final int CYCLE_PI_REQ = 1;
    private static final int TICK_PI_REQ = 0;

    /** 31 张表情资源：13 原始 + 18 新增（express_09..31）。 */
    public static final int[] EXPRESSIONS = {
            R.drawable.express_01, R.drawable.express_02, R.drawable.express_03,
            R.drawable.express_04, R.drawable.express_05, R.drawable.express_06,
            R.drawable.express_07, R.drawable.express_08, R.drawable.express_09,
            R.drawable.express_10, R.drawable.express_11, R.drawable.express_12,
            R.drawable.express_13, R.drawable.express_14, R.drawable.express_15,
            R.drawable.express_16, R.drawable.express_17, R.drawable.express_18,
            R.drawable.express_19, R.drawable.express_20, R.drawable.express_21,
            R.drawable.express_22, R.drawable.express_23, R.drawable.express_24,
            R.drawable.express_25, R.drawable.express_26, R.drawable.express_27,
            R.drawable.express_28, R.drawable.express_29, R.drawable.express_30,
            R.drawable.express_31,
    };

    // ---------------------------------------------------------------- 子类接口

    public abstract int getLayoutId();

    public abstract boolean showTime();

    // ---------------------------------------------------------------- 渲染

    protected void render(Context ctx, AppWidgetManager awm, int appWidgetId) {
        WidgetPrefs prefs = new WidgetPrefs(ctx);
        RemoteViews rv = new RemoteViews(ctx.getPackageName(), getLayoutId());

        rv.setImageViewResource(R.id.widget_image,
                EXPRESSIONS[prefs.getIndex(appWidgetId, EXPRESSIONS.length)]);

        if (showTime() && prefs.getShowTime(appWidgetId, true)) {
            // 当前时间按制式格式化后直接写入文本
            String fmt = prefs.is24Hour() ? "HH:mm" : "h:mm";
            SimpleDateFormat sdf = new SimpleDateFormat(fmt, Locale.getDefault());
            String timeText = sdf.format(new Date());
            rv.setViewVisibility(R.id.tv_time, View.VISIBLE);
            rv.setTextViewText(R.id.tv_time, timeText);

            // 自适应时间字号：min(宽×24%, 高×30%)，钳制 [15, 64] dp
            int minW = 110, minH = 110;
            Bundle opts = awm.getAppWidgetOptions(appWidgetId);
            if (opts != null) {
                minW = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, minW);
                minH = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, minH);
                int maxW = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, minW);
                int maxH = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, minH);
                if (maxW >= minW) minW = maxW;
                if (maxH >= minH) minH = maxH;
            }
            int timeSize = Math.min(minW * 24 / 100, minH * 30 / 100);
            if (timeSize < 15) timeSize = 15;
            else if (timeSize > 64) timeSize = 64;
            rv.setTextViewTextSize(R.id.tv_time, TypedValue.COMPLEX_UNIT_DIP, timeSize);

            // 日期行：随时间字号缩放，且不得超过小组件宽度，钳制 [8, 18] dp
            int dateSize = timeSize * 34 / 100;
            int byWidth = minW * 8 / 100;
            if (dateSize > byWidth) dateSize = byWidth;
            if (dateSize < 8) dateSize = 8;
            else if (dateSize > 18) dateSize = 18;
            rv.setTextViewTextSize(R.id.tv_date, TypedValue.COMPLEX_UNIT_DIP, dateSize);
            rv.setViewVisibility(R.id.tv_date, View.VISIBLE);

            // 12/24 制式：时间行保持单行，两种 format 属性同步写
            rv.setCharSequence(R.id.tv_time, "setFormat12Hour", fmt);
            rv.setCharSequence(R.id.tv_time, "setFormat24Hour", fmt);
            String dateFmt = "yy 年 MM 月 dd 日";
            rv.setCharSequence(R.id.tv_date, "setFormat12Hour", dateFmt);
            rv.setCharSequence(R.id.tv_date, "setFormat24Hour", dateFmt);

            // 点按时间/日期即时切换 12/24 小时制
            Intent fmtIntent = new Intent(ctx, MenheraTimeWidgetProvider.class);
            fmtIntent.setAction(ACTION_FORMAT);
            PendingIntent fmtPi = PendingIntent.getBroadcast(
                    ctx, FORMAT_PI_REQ, fmtIntent, flag());
            rv.setOnClickPendingIntent(R.id.box_time, fmtPi);
            rv.setOnClickPendingIntent(R.id.tv_time, fmtPi);
            rv.setOnClickPendingIntent(R.id.tv_date, fmtPi);

            // 时间文字颜色：黑 / 白
            int color = prefs.getTimeColor(appWidgetId) == WidgetPrefs.COLOR_BLACK
                    ? 0xFF000000 : 0xFFFFFFFF;
            rv.setTextColor(R.id.tv_time, color);
        } else {
            rv.setViewVisibility(R.id.box_time, View.GONE);
        }

        // 齿轮编辑按钮：全局开关，默认隐藏
        WidgetPrefs global = new WidgetPrefs(ctx);
        rv.setViewVisibility(R.id.btn_edit, global.isEditButtonEnabled()
                ? View.VISIBLE : View.GONE);
        rv.setOnClickPendingIntent(R.id.btn_edit, getEditPi(ctx, appWidgetId));

        // 点按表情图切换：NEXT 广播，带 appWidgetId
        Intent nextIntent = new Intent(ctx, getClass());
        nextIntent.setAction(ACTION_NEXT);
        nextIntent.putExtra("appWidgetId", appWidgetId);
        PendingIntent nextPi = PendingIntent.getBroadcast(
                ctx, appWidgetId, nextIntent, flag());
        rv.setOnClickPendingIntent(R.id.widget_image, nextPi);

        awm.updateAppWidget(appWidgetId, rv);
    }

    /** 渲染当前 Provider 名下的全部小组件；存在小组件时确保走时闹钟在跑。 */
    private void refreshAll(Context ctx, AppWidgetManager awm) {
        ComponentName cn = new ComponentName(ctx, getClass());
        int[] ids = awm.getAppWidgetIds(cn);
        for (int id : ids) {
            render(ctx, awm, id);
        }
        if (ids.length > 0) {
            startTickAlarm(ctx);
        }
    }

    /** 强制刷新两种小组件的全部实例（配置保存后调用）。 */
    public static void forceRefreshAll(Context ctx) {
        AppWidgetManager awm = AppWidgetManager.getInstance(ctx);

        MenheraTimeWidgetProvider timeProvider = new MenheraTimeWidgetProvider();
        int[] timeIds = awm.getAppWidgetIds(
                new ComponentName(ctx, MenheraTimeWidgetProvider.class));
        for (int id : timeIds) {
            timeProvider.render(ctx, awm, id);
        }

        MenheraPlainWidgetProvider plainProvider = new MenheraPlainWidgetProvider();
        int[] plainIds = awm.getAppWidgetIds(
                new ComponentName(ctx, MenheraPlainWidgetProvider.class));
        for (int id : plainIds) {
            plainProvider.render(ctx, awm, id);
        }
    }

    // ---------------------------------------------------------------- 表情推进

    /** 推进一个小组件的表情索引：随机（不重复当前）或顺序循环。 */
    private void advance(Context ctx, int appWidgetId) {
        WidgetPrefs prefs = new WidgetPrefs(ctx);
        int total = EXPRESSIONS.length;
        int index = prefs.getIndex(appWidgetId, total);
        if (prefs.isRandom() && total > 1) {
            int next;
            do {
                next = (int) (Math.random() * total);
            } while (next == index);
            index = next;
        } else {
            index = (index + 1) % total;
        }
        prefs.setIndex(appWidgetId, index);
    }

    // ---------------------------------------------------------------- 闹钟

    /** PendingIntent 标志：与原实现一致（M+ 加 CANCEL_CURRENT）。
     *  注意：未带 IMMUTABLE/MUTABLE，targetSdk 31+ 的 Android 12+ 上创建会被系统拒绝——
     *  此为原包遗留风险点，行为对齐阶段先原样保留。 */
    private static int flag() {
        return Build.VERSION.SDK_INT >= 23
                ? (PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_CANCEL_CURRENT)
                : PendingIntent.FLAG_UPDATE_CURRENT;
    }

    private static PendingIntent getEditPi(Context ctx, int appWidgetId) {
        Intent intent = new Intent(ctx, MenheraConfigActivity.class);
        intent.setAction("com.menhera.widget.EDIT_CONFIG");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra("appWidgetId", appWidgetId);
        return PendingIntent.getActivity(ctx, appWidgetId, intent, flag());
    }

    private static PendingIntent getCyclePi(Context ctx) {
        Intent intent = new Intent(ctx, MenheraTimeWidgetProvider.class);
        intent.setAction(ACTION_CYCLE);
        return PendingIntent.getBroadcast(ctx, CYCLE_PI_REQ, intent, flag());
    }

    private static PendingIntent getTickPi(Context ctx) {
        Intent intent = new Intent(ctx, MenheraTimeWidgetProvider.class);
        intent.setAction(ACTION_TICK);
        return PendingIntent.getBroadcast(ctx, TICK_PI_REQ, intent, flag());
    }

    /** 精确闹钟调度：S+ 无权限降级 setWindow（2 秒窗口）；M+ 用 setExactAndAllowWhileIdle。
     *  type 一律 ELAPSED_REALTIME，与原实现一致。 */
    private static void scheduleExact(AlarmManager am, long triggerAt, PendingIntent pi) {
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
            am.setWindow(AlarmManager.ELAPSED_REALTIME, triggerAt, 2000, pi);
        } else if (Build.VERSION.SDK_INT >= 23) {
            am.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME, triggerAt, pi);
        } else {
            am.setExact(AlarmManager.ELAPSED_REALTIME, triggerAt, pi);
        }
    }

    private static long nextMinuteBoundary() {
        long now = System.currentTimeMillis();
        return (now / 60000L + 1L) * 60000L;
    }

    private static void scheduleNextTick(Context ctx) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        scheduleExact(am, nextMinuteBoundary(), getTickPi(ctx));
    }

    private static void scheduleNextCycle(Context ctx) {
        WidgetPrefs prefs = new WidgetPrefs(ctx);
        long now = System.currentTimeMillis();
        // 记录轮播时间戳：轮播闹钟被省电策略清除后，TICK 兜底可据此恢复轮换
        prefs.setLastCycleAt(now);
        long triggerAt = now + prefs.getCycleIntervalMin() * 60000L;
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        scheduleExact(am, triggerAt, getCyclePi(ctx));
    }

    public static void startTickAlarm(Context ctx) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        scheduleExact(am, nextMinuteBoundary(), getTickPi(ctx));
    }

    public static void startCycleAlarm(Context ctx) {
        scheduleNextCycle(ctx);
    }

    public static void stopTickAlarm(Context ctx) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = getTickPi(ctx);
        am.cancel(pi);
        pi.cancel();
    }

    public static void stopCycleAlarm(Context ctx) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = getCyclePi(ctx);
        am.cancel(pi);
        pi.cancel();
    }

    /** 两种小组件全部移除后停掉闹钟，避免空转耗电。 */
    public static void maybeStopAlarms(Context ctx) {
        AppWidgetManager awm = AppWidgetManager.getInstance(ctx);
        int timeCount = awm.getAppWidgetIds(
                new ComponentName(ctx, MenheraTimeWidgetProvider.class)).length;
        int plainCount = awm.getAppWidgetIds(
                new ComponentName(ctx, MenheraPlainWidgetProvider.class)).length;
        if (timeCount == 0 && plainCount == 0) {
            stopTickAlarm(ctx);
            stopCycleAlarm(ctx);
        }
    }

    // ---------------------------------------------------------------- 生命周期

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            render(context, appWidgetManager, id);
        }
        startTickAlarm(context);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager appWidgetManager,
                                          int appWidgetId, Bundle newOptions) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions);
        render(context, appWidgetManager, appWidgetId);
        startTickAlarm(context);
    }

    @Override
    public void onEnabled(Context context) {
        super.onEnabled(context);
        startTickAlarm(context);
        WidgetPrefs prefs = new WidgetPrefs(context);
        if (prefs.isCycleEnabled()) {
            startCycleAlarm(context);
        }
    }

    @Override
    public void onDisabled(Context context) {
        super.onDisabled(context);
        maybeStopAlarms(context);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        AppWidgetManager awm = AppWidgetManager.getInstance(context);
        String action = intent.getAction();

        // ---- 12/24 小时制切换 ----
        if (ACTION_FORMAT.equals(action)) {
            WidgetPrefs prefs = new WidgetPrefs(context);
            prefs.set24Hour(!prefs.is24Hour());
            refreshAll(context, awm);
            return;
        }

        // ---- 每分钟走时：刷新时间版小组件 + 轮播兜底 ----
        if (ACTION_TICK.equals(action)) {
            int[] timeIds = awm.getAppWidgetIds(
                    new ComponentName(context, MenheraTimeWidgetProvider.class));
            for (int id : timeIds) {
                render(context, awm, id);
            }

            // ---- cycle fallback：轮播闹钟被省电策略清除后，从 TICK 恢复轮换 ----
            WidgetPrefs prefs = new WidgetPrefs(context);
            if (prefs.isCycleEnabled()) {
                long now = System.currentTimeMillis();
                long elapsed = now - prefs.getLastCycleAt();
                long interval = Math.max(prefs.getCycleIntervalMin(), 1) * 60000L;
                if (elapsed >= interval) {
                    int[] tIds = awm.getAppWidgetIds(
                            new ComponentName(context, MenheraTimeWidgetProvider.class));
                    for (int id : tIds) {
                        advance(context, id);
                        render(context, awm, id);
                    }
                    // 纯图小组件必须由纯图 Provider 渲染，
                    // 否则会被时间布局顶替、变成“带文字”样式
                    int[] pIds = awm.getAppWidgetIds(
                            new ComponentName(context, MenheraPlainWidgetProvider.class));
                    MenheraPlainWidgetProvider plainProvider = new MenheraPlainWidgetProvider();
                    for (int id : pIds) {
                        advance(context, id);
                        plainProvider.render(context, awm, id);
                    }
                    prefs.setLastCycleAt(now);
                }
            }
            scheduleNextTick(context);
            return;
        }

        // ---- 自动轮播 ----
        if (ACTION_CYCLE.equals(action)) {
            WidgetPrefs prefs = new WidgetPrefs(context);
            if (prefs.isCycleEnabled()) {
                int[] timeIds = awm.getAppWidgetIds(
                        new ComponentName(context, MenheraTimeWidgetProvider.class));
                for (int id : timeIds) {
                    advance(context, id);
                    render(context, awm, id);
                }
                // 纯图小组件必须由纯图 Provider 渲染，理由同上
                int[] plainIds = awm.getAppWidgetIds(
                        new ComponentName(context, MenheraPlainWidgetProvider.class));
                MenheraPlainWidgetProvider plainProvider = new MenheraPlainWidgetProvider();
                for (int id : plainIds) {
                    advance(context, id);
                    plainProvider.render(context, awm, id);
                }
                scheduleNextCycle(context);
            } else {
                stopCycleAlarm(context);
            }
            return;
        }

        // ---- 手动点击换表情 ----
        if (ACTION_NEXT.equals(action)) {
            int appWidgetId = intent.getIntExtra("appWidgetId", 0);
            if (appWidgetId != 0) {
                advance(context, appWidgetId);
                render(context, awm, appWidgetId);
            }
        }

        // ---- 其他广播兜底刷新（同时恢复走时闹钟链） ----
        refreshAll(context, awm);
    }
}
