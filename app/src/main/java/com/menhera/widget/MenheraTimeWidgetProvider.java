package com.menhera.widget;

import android.content.Context;
import android.content.Intent;

/** 时间版小组件（胡桃+时间）。 */
public class MenheraTimeWidgetProvider extends MenheraBaseWidgetProvider {

    @Override
    public int getLayoutId() {
        return R.layout.widget_menhera_time;
    }

    @Override
    public boolean showTime() {
        return true;
    }
}
