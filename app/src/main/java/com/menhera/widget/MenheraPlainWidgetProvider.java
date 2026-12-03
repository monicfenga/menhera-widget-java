package com.menhera.widget;

/** 纯图版小组件（无时间）。
 * @deprecated MenheraWidgetProvider 由于MenheraPlainWidgetProvider的功能和本class重叠，本class将会被废弃。
 */
public class MenheraPlainWidgetProvider extends MenheraBaseWidgetProvider {

    @Override
    public int getLayoutId() {
        return R.layout.widget_menhera_plain;
    }

    @Override
    public boolean showTime() {
        return false;
    }
}
