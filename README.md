# BatteryAsst Android Studio 工程

由 `BatteryAsst.apk`（含 1.07-p5 的全部改动的逆向工程）还原出的可编译 Gradle 工程，用于在 Android Studio 中继续开发和调试。

---

## 一、打开方式

1. Android Studio → **File → Open**，选择本目录 `BatteryAsst-Studio`（不是它的父目录）。
2. 首次打开会自动同步 Gradle；若提示缺少 SDK，选择本机已有的 **Android SDK**（本机路径 `C:\Users\Lu\AppData\Local\Android\Sdk`）。
3. 直接 **Run ▶** 即可安装到模拟器/真机。

命令行构建（本机已验证通过）：

```bash
cd BatteryAsst-Studio
./gradlew assembleDebug          # 产物 app/build/outputs/apk/debug/BatteryAsst-v1.07-p7-debug.apk
./gradlew installDebug           # 直接装到已连接设备
```

产物命名规则：`BatteryAsst-v<versionName>-<buildType>.apk`（release 同理输出 `BatteryAsst-v1.07-p7-release.apk`）。
版本号在 `app/build.gradle` 顶部的 `appVersionCode` / `appVersionName` 一处维护，改完 `defaultConfig` 与 APK 文件名同步生效。

---

## 二、环境要求

| 项 | 值 | 说明 |
|---|---|---|
| Gradle | 9.8.1 | 已带 wrapper，无需本机装 Gradle |
| Android Gradle Plugin | 9.4.1 | 见根目录 `build.gradle` |
| JDK | 17+（本机 21） | AGP 9 要求 |
| compileSdk | 37 | 本机仅安装了 `platforms/android-37.0`，若你装了别的版本可改 |
| buildToolsVersion | 36.0.0 | 本机已安装 |
| minSdk / targetSdk | 21 / 32 | 与原包一致 |
| applicationId | `com.ifly.battery` | 与原包一致 |

---

## 三、目录结构

```
BatteryAsst-Studio/
├── settings.gradle            # 仓库配置（阿里云镜像 + google + mavenCentral + jitpack）
├── build.gradle               # AGP 插件声明
├── gradle.properties
├── gradle/wrapper/            # Gradle 9.8.1 wrapper
├── local.properties           # sdk.dir（本机路径，换机器需改）
└── app/
    ├── build.gradle           # 依赖与编译配置
    └── src/main/
        ├── AndroidManifest.xml
        ├── assets/            # di.wav（报警音）、litepal.xml（数据库配置）
        ├── java/
        │   ├── com/ifly/battery/      # 应用自有代码 54 个类
        │   └── com/hjq/language/      # MultiLanguages 库源码（jcenter 已下线，随包附带）
        └── res/               # 布局、图片、多语言（80+ 语言）
```

---

## 四、依赖清单

| 依赖 | 版本 | 备注 |
|---|---|---|
| androidx.appcompat | 1.6.1 | |
| androidx.core | 1.12.0 | |
| androidx.recyclerview | 1.3.2 | |
| androidx.constraintlayout | 2.1.4 | |
| androidx.viewpager2 | 1.0.0 | |
| androidx.swiperefreshlayout | 1.1.0 | 记录页下拉刷新 |
| androidx.fragment | 1.6.2 | |
| com.google.android.material | **1.2.0** | 版本敏感，见「踩坑记录」 |
| org.greenrobot:eventbus | 3.2.0 | 页面间事件总线 |
| org.litepal.android:core | **2.0.0** | 必须 2.x，3.x 移除了 `DataSupport` |
| com.clj.fastble:FastBleLib | 2.3.4 | BLE 封装 |
| com.github.CymChad:BaseRecyclerViewAdapterHelper | **3.0.4** | 3.x 才有 `com.chad.library.adapter.base.viewholder` 包 |
| com.contrarywind:Android-PickerView | 4.1.9 | 日期选择器 |
| com.geyifeng.immersionbar | **3.2.2** | 必须用 geyifeng 组，gyf 组 3.0.0 是 support-v4 版 |
| com.google.code.gson | 2.10.1 | |
| kotlin-stdlib | 1.9.24 | androidx 1.6+ 需要 |

多语言库 `com.hjq.language:MultiLanguages` 已随 jcenter 下线且 Maven 无对应坐标，直接把 APK 里反编译出的源码放在 `java/com/hjq/language/` 下，无需依赖。

---

## 五、与原始 APK 的差异（重要）

这个工程不是"原样还原"，为了能在现代工具链下编译，做了以下妥协：

1. **主题改成 `Theme.MaterialComponents.Light.NoActionBar`**
   原包是 `Theme.AppCompat.Light.NoActionBar`，但现代 Material 组件（`BottomNavigationView`）会在构造时强制校验主题，否则直接抛
   `IllegalArgumentException: The style on this component requires your app theme to be Theme.MaterialComponents`。
   视觉上 MaterialComponents 是 AppCompat 的子类，配色仍由 `colorPrimary` / `colorAccent` 控制，差异很小。

2. **`res/values/attrs.xml` 已删除**
   apktool 把原包里所有库的 `attr` 都导成了本地文件，与 AAR 里的同名属性重复定义，导致资源合并报
   `duplicate value for resource 'attr/xxx'`。改为只保留 `res/values/styleables.xml`（4 个自绘控件的
   `declare-styleable`：BMChart / DonutProgress / ShadowLayout / StripeProgress，属性顺序与原包 `R$styleable` 一致）。

3. **`res/values/public.xml` 已删除**
   它是 apktool 生成的全量 id 映射（含库资源），在 Gradle 下会与 aapt2 自动分配冲突。Java 代码用的是
   符号化 `R.id.xxx`，不依赖固定 id。

4. **`$` 开头的资源已改名**
   `$avd_hide_password__0.xml` 等 7 个文件（aapt2 拆分 animated-vector 的产物）含 `$`，不符合 Gradle 资源命名规则，
   已去掉 `$` 并同步修正引用。

5. **`Utils.downloadFile()` 重写**
   jadx 对这个方法的反编译完全错乱（控制流打结），已按语义重写为标准的 `HttpURLConnection` + `RandomAccessFile` 实现。该方法在原工程中**零调用**。

6. **`VoltCurve.setDatas(Canvas)` 重写**
   jadx 无法反编译该方法（282 条指令），改用 dex2jar + CFR 得到参考实现后手写成等价 Java，绘制"选中点竖线 + 电压文本"的逻辑保持一致。

7. **`switch (R.id.xxx)` 改成 if/else**
   AGP 下 `R.id` 不是编译期常量，`switch-case` 会报「需要常量表达式」。

---

## 六、本次顺带修掉的真 BUG

在真机（模拟器 API 37）实测中发现并修复：

| 问题 | 现象 | 根因 | 修法 |
|---|---|---|---|
| **历史页闪退** | 点开历史曲线页 → App 直接退出 | 手写 smali `HistoryActivity.buildBuckets` 寄存器分配错误：把 long 的高位寄存器（v7）当对象引用用，被 ART 校验器拒绝：`VerifyError: wide register v6 has type Long (Low Half)/Reference: Float`。**整个类被拒绝加载**，一进页面就崩 | 重排寄存器：`v6/v7` 专用于 long，`v8` 存 Float/Long 对象，`v10/v11` 存宽常量 |
| 历史页默认时间显示 1970 | 直接打开历史页显示 `1970-01-01 00:00 - 01:00` | `initData()` 里 `if-gtz`（大于零跳转）方向写反，导致"有参数时反而丢弃参数" | 改为 `if-lez`（小于等于零才取当前整点） |
| 断线回调会崩 | 设备断开时可能 `NoClassDefFoundError` | `MainActivity$6` 里写成了 `com.ifly.battery.utils.EventBusUtils`，实际类在 `com.ifly.battery.event` 包 | 包名改对 |
| 主界面闪退（仅本工程） | 新工程编译后启动即崩 | `BottomNavigationView` 要求 Material 主题 | 见上节第 1 条 |

前三条同样已修进 `dist/BatteryAsst-1.07-p5.apk`（见工作区根目录的修改说明）。

---

## 七、已知遗留

- `res/` 里仍混有原包中所有库的资源（Material / AppCompat 等的 layout、drawable、style）。它们会覆盖 AAR 里的同名资源，
  所以**升级 Material 版本时可能出现控件 id 对不上导致的空指针**（本次就是 `design_bottom_navigation_item.xml` 用了旧的
  `@id/icon` 而新库要 `@id/navigation_bar_item_icon_view`）。若将来要升级 Material，建议先清理这些库资源副本。
- `HistoryGraphView` 仍是「720 点铺满 + 7 个 10 分钟刻度」的固定实现，没有自适应；`drawData` 的 Y 轴映射是按 9/11/13/15V 分段硬编码的。
- 电池检测页（`BatteryFragment`）不处理断线事件（103），掉线后仍显示上一次读数。
- 原始包的命令下发、历史同步、固件升级（`Constants` 里的 BM21 协议与 TI OAD 参数）依然是死代码，本工程保留未动。

---

## 八、踩坑速查

| 报错 | 原因 | 处理 |
|---|---|---|
| `duplicate value for resource 'attr/xxx'` | 本地 `attrs.xml` 与 AAR 重复 | 删本地全量 attrs，只留 `styleables.xml` |
| `resource attr/xxx not found` | 主题用的自定义属性没声明 | 在 `styleables.xml` 补 `<attr name="xxx" format="..."/>` |
| `requires your app theme to be Theme.MaterialComponents` | 主题不是 Material 系 | 改 `AppTheme` 的 parent |
| `cannot access DialogFragment` / `找不到 android.support.v4...` | 混入了 support 库版本的依赖 | ImmersionBar 要换 `com.geyifeng.immersionbar` |
| `程序包 com.chad.library.adapter.base.viewholder 不存在` | BRVAH 用了 2.x | 换 3.0.4 |
| `找不到符号 DataSupport` | LitePal 用了 3.x | 换 `org.litepal.android:core:2.0.0` |
| `需要常量表达式` | `switch` 用了 `R.id` | 改 if/else |

---

## 九、UI 设计系统（深色科技风，2026-11-30 重做）

全部页面按一套语义化设计系统重做，**换配色只改 `res/values/ui_colors.xml`**，不要再在布局里写 `#色值`。

| 文件 | 内容 |
|---|---|
| `values/ui_colors.xml` | 语义色：背景层级 `ui_bg / ui_surface / ui_surface_2`、线条 `ui_stroke / ui_divider`、文字 `ui_text / ui_text_2 / ui_text_3`、强调 `ui_accent`（薄荷绿）、状态色 `ui_blue`（充电中）/ `ui_warn` / `ui_danger`、图表 `ui_chart_grid / ui_chart_curve` |
| `values/ui_styles.xml` | 文字层级 `TextAppearance.Ui.*`、卡片 `UiCard`、列表行 `UiRow`（带水波纹）、按钮 `UiButton.Primary / Secondary`、胶囊 `UiChip / UiPill`、底部导航 `UiBottomNav` |
| `drawable/ui_bg_*.xml` | 卡片、页面渐变、胶囊（中性/正常/充电/警告）、行水波纹、开关 `ui_switch_on/off`、底部弹层 |
| `drawable/ic_*.xml` | 矢量图标：导航 4 个、设置、返回、帮助、蓝牙连接/未连接、左右箭头、放大 |

约定：

- **状态胶囊**随数据变色：充电中 = 蓝、正常 = 绿、电压异常 = 琥珀（`HomeFragment.setStatusChip`、`CarFragment.setChip`）。
- 旧的应用颜色（`bt_line_color`、`color_353235`、`green_text` 等）已改到新色板，残留引用它们的旧资源也是同一套色。
- 主题为 `Theme.MaterialComponents.NoActionBar`；`<Button>` 一律走 `UiButton.*` 样式（MaterialButton 下 `android:background` 无效，见第五节）。
- 样式文件里引用库属性**不要**带 `app:` 前缀（`<item name="cornerRadius">`），布局里才用 `app:`。
- 底部导航图标是白色矢量，由 `color/nav_icon_tint` 着色；`MainActivity.setImageSize` 控制尺寸。
- 新增字符串只有中文默认值（`values/strings.xml`）和英文（`values-en`），其它语言回退到中文。
