# 已被归档

原作者明确表示将使用Kotlin重构，该版本失去了原有的作用。

----------

# MenheraWidget · Java 源码重建版

七濑胡桃（Menhera-chan）桌面小组件的 **Java 源码工程**。对应原作者发布的 v3.0 (versionCode 23)，由 apktool 反编译工程逐类反推重建，行为与 v3.0 APK 对齐。

> 相关仓库：
> - 原作者 smali 反编译工程：[XiaoTaiXianMoss/Menherawidght](https://github.com/XiaoTaiXianMoss/Menherawidght)
> - 代码审查报告：见 smali 工程的 `docs/AUDIT.md`（健康度评估 + 分级问题清单）

## 为什么存在这个仓库

原项目源码丢失后，作者基于早期编译的 APK 反编译（smali）继续开发，v3.0 的改动全部以 smali 补丁方式完成。本仓库把 v3.0 的行为完整还原为标准 Java + Gradle 工程，**作为后续所有开发的基础**——从此改代码不再需要动寄存器级别的 smali。

- ✅ 功能行为与 v3.0 逐条对齐（走时 / 轮播 / 点击切换 / 配置页 / 拖拽 / 双 Provider）
- ✅ SharedPreferences 键名与 v3.0 完全一致，覆盖安装后旧配置不丢
- ⚠️ 已知遗留 bug 原样保留（见 AUDIT.md），等待在源码层修复
- ❌ 尚未实现：选择器预览图、widget 删除清理 / 备份恢复迁移、多语言、无障碍标注

## 构建

**要求**：JDK 17+（64 位）、Android SDK（platform 34 / build-tools 34.0.0）

```bash
# Android Studio 打开根目录，Gradle 同步后 Run；或命令行：
./gradlew assembleDebug
# 产物：app/build/outputs/apk/debug/app-debug.apk
```

- minSdk 21（Android 5.0+）
- targetSdk 34
- 包名 `com.menhera.widget`（与 v3.0 一致，可互相覆盖安装）
- release 构建需自行配置签名（沿用原 `menhera-widget-release.jks` / 别名 MENHERA）
- 本仓库无第三方依赖，纯 AOSP AppWidget API

## 项目结构

```
menhera-widget-java/
├── app/
│   ├── build.gradle / proguard-rules.pro   # R8 保守规则（行为对齐阶段全保留）
│   └── src/main/
│       ├── AndroidManifest.xml             # 与 v3.0 清单一致
│       ├── assets/README.md, readme.html   # 打包进 APK 的说明
│       ├── java/com/menhera/widget/
│       │   ├── MenheraBaseWidgetProvider.java   # 核心：渲染/走时闹钟/轮播/点击
│       │   ├── MenheraTimeWidgetProvider.java   # 胡桃+时间
│       │   ├── MenheraPlainWidgetProvider.java  # 胡桃纯图
│       │   ├── MenheraBootReceiver.java         # 开机/换包恢复闹钟
│       │   ├── MenheraConfigActivity.java       # 底部弹层配置页
│       │   ├── MenheraReadmeActivity.java       # 桌面说明页（Launcher 入口）
│       │   ├── WidgetPrefs.java                 # per-widget + 全局配置存储
│       │   ├── SheetDragger.java                # 弹层高度拖拽手势
│       │   └── ExpandGridView.java              # 完整展开的表情网格
│       └── res/                              # 自 v3.0 反编译工程迁移（去掉 public.xml）
└── .gitignore
```

原工程结构中的 `tools/gen_readme_assets.py`（README → assets 说明页生成脚本）与 `art/` 图标源文件暂未还原，assets 下的说明页目前为直接迁移。

## 版本史

v1.x ~ v3.0 的完整更新记录见 APK 内置说明（`app/src/main/assets/README.md`），该文件是 v3.0 反编译工程的直接产物，未做改动。

## License

MIT（与原项目一致）。角色形象「七濑胡桃 / Menhera-chan」归其原作者所有，本项目仅作爱好者同人非盈利使用。
