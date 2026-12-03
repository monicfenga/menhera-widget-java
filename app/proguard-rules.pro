# 行为对齐阶段采用最保守规则：全部保留，先保证与 v3.0 逐字节等价
-keep class com.menhera.widget.** { *; }
-keepclassmembers class com.menhera.widget.** { *; }

# 布局里 android:onClick 反射调用的方法不可混淆
-keepclasseswithmembernames class * {
    android.view.View$OnClickListener
    public void on*Click(android.view.View);
}
