# year_month_wheel_dialog

基于 **Kotlin + Jetpack Compose + Material 3** 重构的现代 Android 年月双滚轮弹窗组件（Year-Month Dual-Wheel Picker Dialog）。

本项目由早期 Eclipse ADT + Java 自定义 `View` 工程全面升级而来，完整保留了经典的**“左轮年份右对齐 + 右轮月份左对齐 + 居中双线高亮 + 近大远小 3D 透视”**视觉基因，同时面向最新 Android 生态重构为声明式、高性能、全系统兼容的现代化组件库与演示应用。

---

## 一、最终效果图

以下截图均在 **Android 17 (API 37) 原生模拟器** 上实机运行截取，完整呈现 Edge-to-Edge 全面屏沉浸、Material You 动态配色、起止年月区间选择及底部双滚轮弹窗效果：

| 主界面（区间总览、双日期卡片与交互配置） | 底部双滚轮弹窗（近大远小 + 居中高亮 + 实时预览） |
| :---: | :---: |
| <img src="image/compose_preview_home.png" alt="Compose 主界面实机效果图" width="320" /> | <img src="image/compose_preview_dialog.png" alt="Compose 双滚轮弹窗实机效果图" width="320" /> |

<details>
<summary>查看 v1.0 旧版 Java / Eclipse 效果图对比</summary>

<br/>
<img src="image/finalimage.png" alt="v1.0 旧版效果图" width="320" />

</details>

---

## 二、Android 市场占有率与兼容性设计

结合 2026 年 Google Play / Android Studio 活跃设备分布数据（Android 13–17 合计超 68%，Android 10–12 合计约 25.8%，Android 8–9 合计约 5.1%，Android 7.x 及以下约 1%），项目制定了如下兼容性基线：

| 配置维度 | 当前配置 | 覆盖范围与架构考量 |
| :--- | :--- | :--- |
| **`minSdk`** | **API 24 (Android 7.0)** | 覆盖全球 **99%+** 活跃原生 Android 设备，Jetpack Compose 与 Material 3 零负担支持 |
| **`compileSdk` / `targetSdk`** | **API 36 (Android 16)** | 符合最新 Google Play 规范，已在 **Android 17 (API 37)** 设备上实机验证运行正常 |
| **工具链** | Gradle 9.1.0 + AGP 9.0.1 + Kotlin 2.2.10 + Compose BOM `2025.06.00` | AGP 9.x 原生内置 Kotlin 支持，配合 Compose Compiler Plugin 与 R8 压缩 |
| **全设备兼容保障** | Edge-to-Edge / Material You / 预测性返回 / 纯 Kotlin 值对象 | 见下方兼容性清单 |

### 原生设备全兼容要点
1. **强制全面屏与安全区（Android 15/16/17）**：`MainActivity` 启用 `enableEdgeToEdge()`，主页面通过 `Scaffold` 消费 `innerPadding`，底部 `ModalBottomSheet` 显式应用 `navigationBarsPadding()`，在刘海屏、挖孔屏、手势导航条与传统三键导航下均无遮挡。
2. **低版本 API 安全（API 24–25）**：使用纯 Kotlin 不可变值类 `YearMonthValue` 替代 `java.time.YearMonth`（API 26+），无需开启 desugaring 即可在 Android 7.0/7.1 稳定运行。
3. **动态配色与深浅色主题**：Android 12+（API 31+）自动启用 Material You `dynamicLightColorScheme` / `dynamicDarkColorScheme`，API 24–30 平滑降级至高对比度自定义浅色/深色色板。
4. **预测性返回手势（Android 13+/14+）**：`AndroidManifest.xml` 启用 `android:enableOnBackInvokedCallback="true"`，弹窗与页面天然支持现代返回过渡。
5. **折叠屏 / 平板 / 横屏适配**：主页面内容区采用 `widthIn(max = 560.dp)` + `verticalScroll` 自适应居中排版，`DateRangeViewModel` 在配置变更（旋转、折叠展开、语言切换）时自动保留状态。
6. **无障碍与多语言**：支持中英文双语资源（`values/` 与 `values-en/`）、滚轮 `semantics` 语义标签与 `HapticFeedbackType.TextHandleMove` 触觉反馈。

---

## 三、整体实现架构

项目采用 **单向数据流（UDF, Unidirectional Data Flow）+ 声明式组件分层架构**，将业务逻辑、状态管理与可复用双滚轮 UI 彻底解耦：

```mermaid
flowchart TD
    subgraph Entry["应用入口层"]
        MA["MainActivity\n(enableEdgeToEdge + ViewModel 注入)"]
        TH["YearMonthWheelTheme\n(Light / Dark / Android 12+ Dynamic Color)"]
    end

    subgraph Presentation["展示与状态层 (UDF)"]
        VM["DateRangeViewModel\n(StateFlow<DateRangeUiState> + 区间约束)"]
        SC["DateRangeScreen\n(区间总览卡 / 起止双卡 / 交互开关)"]
    end

    subgraph WheelComponent["核心可复用双滚轮组件层 (ui/wheel)"]
        DLG["YearMonthWheelDialog\n(Material 3 ModalBottomSheet + 标题/预览/确认栏)"]
        WP_Y["WheelPicker (年份轮)\nAlignment.CenterEnd · 非循环"]
        WP_M["WheelPicker (月份轮)\nAlignment.CenterStart · 可选循环"]
        CFG["WheelPickerConfig\n(可见行数 / 行高 / 缩放 / 透明度 / 3D倾角)"]
    end

    subgraph Domain["纯 Kotlin 领域模型层 (model)"]
        YM["YearMonthValue\n(Comparable / 范围裁剪 / 跨度计算)"]
        ST["DateRangeUiState & PickerTarget"]
    end

    MA --> TH --> SC
    MA --> VM
    VM -- "StateFlow 状态驱动" --> SC
    SC -- "用户意图 (Open/Confirm/Toggle/Reset)" --> VM
    SC --> DLG
    DLG --> WP_Y
    DLG --> WP_M
    WP_Y --> CFG
    WP_M --> CFG
    VM --> ST --> YM
    DLG --> YM
```

### 单向数据流交互时序

```mermaid
sequenceDiagram
    actor User as 用户
    participant Screen as DateRangeScreen
    participant VM as DateRangeViewModel
    participant Dialog as YearMonthWheelDialog
    participant Wheel as WheelPicker (Year / Month)

    User->>Screen: 点击“起始年月”或“结束年月”卡片
    Screen->>VM: openPicker(PickerTarget.START / END)
    VM-->>Screen: 更新 activePickerTarget，拉起底部弹窗
    Screen->>Dialog: 渲染 ModalBottomSheet (传入 initialValue)
    User->>Wheel: 滚动或点击条目
    Wheel->>Wheel: SnapPosition.Center 吸附 + graphicsLayer 透视渲染 + HapticFeedback
    Wheel-->>Dialog: onItemSelected 更新实时预览年月
    User->>Dialog: 点击“确定”
    Dialog->>VM: onDateConfirmed(YearMonthValue)
    VM->>VM: 范围裁剪 + 起止合法性校验 (start <= end)
    VM-->>Screen: 更新区间、计算总月数并关闭弹窗
```

---

## 四、核心双滚轮 `WheelPicker` 实现原理

原 v1.0 版本通过 881 行自定义 `WheelView` + 手动 `Scroller` + 5 层 Adapter 继承链实现；v2.0 重写为约 180 行的声明式 `WheelPicker`：

1. **对称居中视口几何**
   - 设可见项数为奇数 $V$（默认 `5`），单行高度为 $H$（默认 `48.dp`），则视口总高为 $V \times H$，上下 `contentPadding` 各设为 $\lfloor V / 2 \rfloor \times H$。
   - 在该对称内边距下，列表首项与末项均可精确停靠在视口垂直中心，搭配 `rememberSnapFlingBehavior(listState, SnapPosition.Center)` 自动实现原生惯性滚动与精准回弹吸附。
2. **Draw 阶段零重组透视动画**
   - 滚轮的近大远小缩放（`1.0x` → `0.72x`）、透明度梯度衰减（`1.0` → `0.28`）以及轻度 3D 滚筒倾角（`rotationX` ±16°）全部在 `Modifier.graphicsLayer` 的绘制阶段读取 `listState.layoutInfo` 动态插值，避免滚动期间高频触发 Composition 重组。
   - 通过 `TransformOrigin(pivotX, 0.5f)` 匹配左右轮各自的对齐轴线（左轮右对齐轴心在 `1f`，右轮左对齐轴心在 `0f`），缩放时文字边缘始终紧贴中轴线，视觉紧凑平衡。
3. **非循环与循环双模式**
   - 非循环模式（年份）：直接映射 `0 until items.size`。
   - 循环模式（月份可选开启）：构造虚拟大索引空间并定位至中段基准，通过 `Math.floorMod(lazyIndex, items.size)` 映射真实索引，实现 12 月与 1 月无缝衔接。
4. **点击吸附与区间合法性联动**
   - 点击任意非居中项自动执行 `listState.animateScrollToItem(lazyIndex)` 平滑居中。
   - `DateRangeViewModel` 在确认时自动保证 `startDate <= endDate`，修复了旧版索引偏移 Bug 及结束日期未响应的问题。

---

## 五、项目目录结构

```text
year_month_wheel_dialog/
├── settings.gradle.kts                                   # Gradle 工程与仓库声明
├── build.gradle.kts                                      # 根构建脚本 (AGP 9.0.1 + Compose Compiler)
├── gradle/
│   ├── libs.versions.toml                                # Version Catalog 依赖版本集中管理
│   └── wrapper/gradle-wrapper.properties                 # Gradle 9.1.0 Wrapper
├── image/
│   ├── compose_preview_home.png                          # v2.0 实机主界面效果图
│   ├── compose_preview_dialog.png                        # v2.0 实机双滚轮弹窗效果图
│   └── finalimage.png                                    # v1.0 历史效果图留档
└── app/
    ├── build.gradle.kts                                  # minSdk=24, compileSdk=36, targetSdk=36
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml                       # 启用预测性返回与自适应图标
        │   ├── res/                                      # 中/英文 strings、自适应图标、Material 主题
        │   └── java/com/example/yearmonthwheel/
        │       ├── MainActivity.kt                       # Edge-to-Edge Activity 入口
        │       ├── model/
        │       │   ├── YearMonthValue.kt                 # 纯 Kotlin 年月值对象 (API 24+ 兼容)
        │       │   └── DateRangeUiState.kt               # 页面不可变 UI 状态定义
        │       ├── viewmodel/
        │       │   └── DateRangeViewModel.kt             # 状态容器与起止范围自动校验
        │       └── ui/
        │           ├── theme/Theme.kt                    # Material 3 浅/深色与动态配色主题
        │           ├── screen/DateRangeScreen.kt         # 起止年月区间选择演示页
        │           └── wheel/
        │               ├── WheelPickerConfig.kt          # 滚轮外观与行为配置类
        │               ├── WheelPicker.kt                # 通用单列 Compose 滚轮组件
        │               └── YearMonthWheelDialog.kt       # 底部年月双滚轮 ModalBottomSheet 弹窗
        └── test/java/com/example/yearmonthwheel/
            ├── model/YearMonthValueTest.kt               # 领域模型边界与跨度计算单元测试
            └── viewmodel/DateRangeViewModelTest.kt       # ViewModel 区间联动与状态单元测试
```

---

## 六、快速集成示例

`YearMonthWheelDialog` 与 `WheelPicker` 均设计为无业务耦合的独立 Composable，可直接复制到任意 Jetpack Compose 项目中使用：

```kotlin
var showPicker by remember { mutableStateOf(false) }
var selectedDate by remember { mutableStateOf(YearMonthValue(2026, 12)) }

if (showPicker) {
    YearMonthWheelDialog(
        title = "选择年月",
        initialValue = selectedDate,
        minYear = 1990,
        maxYear = 2026,
        isMonthCyclic = true,
        enableHapticFeedback = true,
        onDismiss = { showPicker = false },
        onConfirm = { picked ->
            selectedDate = picked
            showPicker = false
        },
    )
}
```

---

## 七、构建与测试

### 环境要求
- **JDK**：17 或 21（推荐 JDK 21）
- **Android SDK**：Platform 36 / Build Tools 36.x

### 常用命令

```bash
# 运行全部 JVM 单元测试
./gradlew testDebugUnitTest

# 构建 Debug APK
./gradlew assembleDebug

# 构建 Release APK（启用 R8 代码混淆与资源压缩）
./gradlew assembleRelease

# 安装到已连接的 Android 设备或模拟器
./gradlew installDebug
```
