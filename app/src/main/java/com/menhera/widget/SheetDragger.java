package com.menhera.widget;

import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;

/**
 * 配置弹层高度拖拽手势：下限为首次触摸时面板高度的 2/3（约 30% 屏高），上限为全屏。
 * 首次触摸后锁定范围，滑动期间钳制到 [minH, maxH] 并转为固定像素高度。
 */
public class SheetDragger implements View.OnTouchListener {

    private final View panel;
    private float lastY;
    private int minH;
    private int maxH;

    public SheetDragger(View panel) {
        this.panel = panel;
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                lastY = event.getRawY();
                // 首次触摸时锁定可调范围：min = 初始高度(45%)的 2/3 即 30%，max = 屏幕高度
                if (minH != 0) return true;
                int h = panel.getHeight();
                if (h <= 0) h = 900; // 布局未就绪时的兜底值
                minH = h * 2 / 3;
                maxH = panel.getRootView().getHeight();
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                float y = event.getRawY();
                // dy = lastY - y，上滑为正 → 面板变高
                float dy = lastY - y;
                lastY = y;

                LinearLayout.LayoutParams lp =
                        (LinearLayout.LayoutParams) panel.getLayoutParams();
                // 基准高度：固定高度模式下用 height，weight 模式下用当前实测高度
                float base = lp.height > 0 ? lp.height : panel.getHeight();
                int target = (int) (base + dy);

                // clamp 到 [minH, maxH]
                if (target < minH) target = minH;
                else if (target > maxH) target = maxH;

                // 转为固定像素高度模式（weight 清零），并应用
                lp.weight = 0f;
                lp.height = target;
                panel.setLayoutParams(lp);
                return true;
            }
            default:
                // UP / CANCEL / 其他：结束手势
                return true;
        }
    }
}
