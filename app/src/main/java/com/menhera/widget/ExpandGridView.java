package com.menhera.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.GridView;

/**
 * 完整展开的表情网格：测量时放开高度限制，按内容高度展开，由外层统一滚动。
 */
public class ExpandGridView extends GridView {

    public ExpandGridView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        // 展开为完整内容高度
        int expanded = View.MeasureSpec.makeMeasureSpec(
                Integer.MAX_VALUE >> 2, View.MeasureSpec.AT_MOST);
        super.onMeasure(widthMeasureSpec, expanded);
    }
}
