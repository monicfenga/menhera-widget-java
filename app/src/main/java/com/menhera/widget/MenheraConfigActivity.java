package com.menhera.widget;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

/**
 * 底部弹层配置页：表情选择、显示与格式、自动轮播、点击方式。
 * 保存后立即刷新对应小组件并回传 RESULT_OK；取消 / 点空白处关闭不保存。
 */
public class MenheraConfigActivity extends Activity {

    private int appWidgetId;
    private boolean isTime = true;
    private int selectedIndex = 0;

    private GridView gv;
    private CompoundButton cbShowTime;
    private CompoundButton cbCycle;
    private CompoundButton cbEdit;
    private RadioGroup rgColor;
    private RadioGroup rgClick;
    private EditText etInterval;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 默认返回取消：保存路径里会改写为 RESULT_OK
        setResult(RESULT_CANCELED);

        appWidgetId = getIntent().getIntExtra("appWidgetId", 0);
        if (appWidgetId == 0) {
            finish();
            return;
        }

        AppWidgetManager awm = AppWidgetManager.getInstance(this);
        try {
            String cls = awm.getAppWidgetInfo(appWidgetId).provider.getClassName();
            isTime = cls.contains("Time");
        } catch (Exception e) {
            isTime = true;
        }

        WidgetPrefs wp = new WidgetPrefs(this);
        if (wp.isConfigured(appWidgetId)) {
            selectedIndex = wp.getIndex(appWidgetId, MenheraBaseWidgetProvider.EXPRESSIONS.length);
        }

        setContentView(R.layout.activity_config);

        gv = (GridView) findViewById(R.id.gv_expr);
        cbShowTime = (CompoundButton) findViewById(R.id.cb_show_time);
        cbCycle = (CompoundButton) findViewById(R.id.cb_cycle);
        cbEdit = (CompoundButton) findViewById(R.id.cb_edit);
        rgColor = (RadioGroup) findViewById(R.id.rg_color);
        rgClick = (RadioGroup) findViewById(R.id.rg_click);
        etInterval = (EditText) findViewById(R.id.sp_interval);

        final int[] res = MenheraBaseWidgetProvider.EXPRESSIONS;
        gv.setAdapter(new BaseAdapter() {
            @Override
            public int getCount() {
                return res.length;
            }

            @Override
            public Object getItem(int position) {
                return res[position];
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                ImageView cell = (ImageView) convertView;

                // ---- 格子高度随窗口列宽自适应：min(列宽×0.55, 96dp)，下限 52dp ----
                float density = getResources().getDisplayMetrics().density;
                float byColumn = ((GridView) parent).getColumnWidth() * 0.55f;
                float minPx = 52.0f * density;
                float maxPx = 96.0f * density;
                float h = byColumn;
                if (h <= 0 || h < minPx) {
                    h = minPx;
                } else if (h > maxPx) {
                    h = maxPx;
                }
                int heightPx = (int) h;

                // ---- 创建 / 复用 ----
                if (cell == null) {
                    cell = new ImageView(MenheraConfigActivity.this);
                    cell.setLayoutParams(new GridView.LayoutParams(
                            GridView.LayoutParams.MATCH_PARENT, heightPx));
                    cell.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    cell.setPadding(6, 6, 6, 6);
                }
                // 复用格子：窗口宽度变化后同步刷新高度
                if (cell.getLayoutParams().height != heightPx) {
                    cell.getLayoutParams().height = heightPx;
                    cell.setLayoutParams(cell.getLayoutParams());
                }
                cell.setImageResource(res[position]);
                cell.setBackgroundResource(
                        position == selectedIndex ? R.drawable.bg_expr_selected : 0);
                return cell;
            }
        });

        // 空列表占位
        View empty = findViewById(R.id.tv_expr_empty);
        gv.setEmptyView(empty);

        gv.setOnItemClickListener((parent, view, position, id) -> {
            selectedIndex = position;
            ((BaseAdapter) gv.getAdapter()).notifyDataSetChanged();
        });

        // 时间版才显示「显示时间」分组
        findViewById(R.id.row_time).setVisibility(isTime ? View.VISIBLE : View.GONE);

        cbShowTime.setChecked(wp.getShowTime(appWidgetId, true));
        ((RadioButton) (wp.getTimeColor(appWidgetId) == WidgetPrefs.COLOR_BLACK
                ? rgColor.findViewById(R.id.rb_black)
                : rgColor.findViewById(R.id.rb_white))).setChecked(true);
        cbCycle.setChecked(wp.isCycleEnabled());
        cbEdit.setChecked(wp.isEditButtonEnabled());
        ((RadioButton) (wp.isRandom()
                ? rgClick.findViewById(R.id.rb_random)
                : rgClick.findViewById(R.id.rb_seq))).setChecked(true);
        ((CompoundButton) findViewById(R.id.cb_24h)).setChecked(wp.is24Hour());
        etInterval.setText(String.valueOf(wp.getCycleIntervalMin()));

        findViewById(R.id.btn_ok).setOnClickListener(v -> save(wp));
        findViewById(R.id.btn_cancel).setOnClickListener(v -> finish());

        // 手柄拖动调节面板高度
        View panel = findViewById(R.id.sheet_panel);
        View handle = findViewById(R.id.sheet_handle);
        handle.setOnTouchListener(new SheetDragger(panel));
    }

    private void save(WidgetPrefs wp) {
        wp.setIndex(appWidgetId, selectedIndex);
        wp.setConfigured(appWidgetId, true);

        if (isTime) {
            wp.setShowTime(appWidgetId, cbShowTime.isChecked());
            wp.setTimeColor(appWidgetId,
                    rgColor.getCheckedRadioButtonId() == R.id.rb_black
                            ? WidgetPrefs.COLOR_BLACK : WidgetPrefs.COLOR_WHITE);
        }
        wp.set24Hour(((CompoundButton) findViewById(R.id.cb_24h)).isChecked());
        wp.setCycleEnabled(cbCycle.isChecked());
        // 保存「显示编辑按钮」开关
        wp.setEditButtonEnabled(cbEdit.isChecked());
        // 全量重绘，齿轮显隐立即生效
        MenheraBaseWidgetProvider.forceRefreshAll(this);
        wp.setRandom(rgClick.getCheckedRadioButtonId() == R.id.rb_random);

        // 轮播间隔：解析失败或非法 → 30，上限 1440
        int interval;
        try {
            interval = Integer.parseInt(etInterval.getText().toString().trim());
        } catch (Exception e) {
            interval = 30;
        }
        if (interval <= 0) {
            interval = 30;
        } else if (interval > 1440) {
            interval = 1440;
        }
        wp.setCycleIntervalMin(interval);

        if (cbCycle.isChecked()) {
            MenheraBaseWidgetProvider.startCycleAlarm(this);
        } else {
            MenheraBaseWidgetProvider.stopCycleAlarm(this);
        }
        MenheraBaseWidgetProvider.startTickAlarm(this);

        // 仅刷新当前小组件
        Intent update = new Intent(this, isTime
                ? MenheraTimeWidgetProvider.class : MenheraPlainWidgetProvider.class);
        update.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
        update.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, new int[]{appWidgetId});
        sendBroadcast(update);

        // 回传 RESULT_OK
        Intent result = new Intent();
        result.putExtra("appWidgetId", appWidgetId);
        setResult(RESULT_OK, result);
        finish();
    }

    /** 分组标题点击：展开 / 收起抽屉（布局里 android:onClick 反射调用）。 */
    public void toggleDrawer(View clickedHeader) {
        // 点击的标题是卡片的第 0 个子 View，内容体是第 1 个
        ViewGroup card = (ViewGroup) clickedHeader.getParent();
        View body = card.getChildAt(1);
        // 状态文字是标题里的第 1 个子 View
        TextView stateLabel = (TextView) ((ViewGroup) clickedHeader).getChildAt(1);

        if (body.getVisibility() == View.VISIBLE) {
            // 收起
            body.setVisibility(View.GONE);
            stateLabel.setText("展开");
        } else {
            // 展开
            body.setVisibility(View.VISIBLE);
            stateLabel.setText("收起");
        }
    }

    /** 点按面板上方空白处，关闭弹层（不保存）。 */
    public void onDimClick(View v) {
        finish();
    }
}
