package com.menhera.widget;

import android.app.Activity;
import android.os.Bundle;
import android.text.TextUtils;
import android.webkit.WebView;
import android.widget.Button;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/**
 * 桌面说明页（Launcher 入口）：WebView 加载 assets 内置说明，
 * 顶部可在「说明」（readme.html）与「原始文件」（README.md 原文）之间切换。
 */
public class MenheraReadmeActivity extends Activity {

    private WebView web;
    private Button btnHtml;
    private Button btnRaw;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_readme);

        web = (WebView) findViewById(R.id.web_readme);
        btnHtml = (Button) findViewById(R.id.btn_html);
        btnRaw = (Button) findViewById(R.id.btn_raw);

        // 内置说明为纯静态内容，禁用 JS 保证安全
        web.getSettings().setJavaScriptEnabled(false);
        web.getSettings().setDefaultTextEncodingName("UTF-8");
        web.setBackgroundColor(0xFFFAFBFD);

        btnHtml.setOnClickListener(v -> showHtml());
        btnRaw.setOnClickListener(v -> showRaw());

        showHtml();
    }

    private void showHtml() {
        web.loadUrl("file:///android_asset/readme.html");
        btnHtml.setEnabled(false);
        btnRaw.setEnabled(true);
    }

    private void showRaw() {
        String md = readAsset("README.md");
        String html = "<!DOCTYPE html><html lang=\"zh-CN\"><head><meta charset=\"utf-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
                + "<style>body{background:#FAFBFD;color:#2B2B33;padding:12px;margin:0;}"
                + "pre{white-space:pre-wrap;word-wrap:break-word;font-family:monospace;"
                + "font-size:13px;line-height:1.6;}</style></head><body><pre>"
                + TextUtils.htmlEncode(md) + "</pre></body></html>";
        web.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
        btnHtml.setEnabled(true);
        btnRaw.setEnabled(false);
    }

    private String readAsset(String name) {
        InputStream in = null;
        try {
            in = getAssets().open(name);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[0x1000];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            return new String(out.toByteArray(), "UTF-8");
        } catch (Exception e) {
            return "无法读取 " + name + "：" + e.getMessage();
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (Exception ignored) {
                }
            }
        }
    }
}
