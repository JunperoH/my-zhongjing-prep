# 中经备考助手

一款面向 **2026 年中级经济师考试** 的离线学习计划工具，覆盖「经济基础知识」与「建筑与房地产经济」两科。项目同时提供 Web 版和原生 Android 版，帮助考生安排每日任务、查看章节重点、记录学习进度并回顾错题。

![中经备考助手预览](public/og.png)

## 下载

- [下载 Android APK（v1.0.2）](https://github.com/JunperoH/my-zhongjing-prep/releases/download/v1.0.2/zhongjing-prep-v1.0.2.apk)
- [查看全部 Release](https://github.com/JunperoH/my-zhongjing-prep/releases)

当前 APK 支持 Android 8.0（API 26）及以上系统，包名为 `com.steady.economist`。

> 当前 APK 使用 Android Debug 证书签名，适合个人侧载和功能体验。用于应用商店或长期分发时，建议配置并妥善保管独立的正式签名密钥。

## 主要功能

- **今日计划**：展示考试倒计时、备考天数、周进度和当日学习任务。
- **负荷排课**：结合章节知识量、计算量及主体程序复杂度拆分学习单元，重章分次完成并安排 1·3·7 回顾。
- **日期自适应**：目标考试日、计划起点和阶段分配全部在本机计算；工作日标准负荷、周五减量、周末加量。
- **短期兜底**：75 天以上执行完整计划，21—74 天进入“还是抱佛脚吧”应急模式；少于 21 天不再生成完整排课，只保留临考抢救清单并建议调整考试日期。
- **任务打卡**：按天完成学习任务，直观看到当天完成情况。
- **专注计时**：内置 25 分钟专注计时器。
- **章节地图**：收录经济基础 37 章、建筑与房地产经济 12 章，共 49 章重点内容。
- **考点检索**：可按科目、模块和关键词筛选章节及高频考点。
- **15 周路线**：按照 106 天备考周期规划系统学习、强化巩固、真题模考和冲刺阶段，不再按章节数量简单平均分配。
- **学习记录**：记录学习时长、刷题数量和正确率，自动汇总两科学习投入。
- **错题回炉**：维护可勾选的错题复习清单。
- **本地保存**：学习数据保存在设备本地，无需注册账号。

## 数据与隐私

- Android 版未声明网络权限，可完全离线使用。
- Android 数据保存在应用私有 `SharedPreferences` 中。
- Web 版学习数据保存在浏览器本地存储中。
- 卸载应用、清除应用数据或清理浏览器存储后，本地学习记录可能无法恢复。

## 本地运行 Web 版

### 环境要求

- Node.js `>= 22.13.0`
- npm

### 启动开发环境

```bash
npm install
npm run dev
```

### 构建与检查

```bash
npm run build
npm run lint
```

## 构建 Android 版

Android 工程位于 `android/` 目录，编译需要 JDK 17 和 Android SDK 34。

Windows：

```powershell
cd android
.\gradlew.bat assembleDebug
```

macOS 或 Linux：

```bash
cd android
./gradlew assembleDebug
```

生成的 APK 位于：

```text
android/app/build/outputs/apk/debug/zhongjing-prep-v1.0.2.apk
```

更多 Android 说明见 [`android/README.md`](android/README.md)。

## 技术栈

- Web：React 19、TypeScript、Vinext、Vite、Tailwind CSS
- 数据层：Drizzle ORM，可选接入 Cloudflare D1
- Android：原生 Java、Android SDK、Gradle Kotlin DSL

## 项目结构

```text
.
├─ app/                 Web 页面与样式
├─ android/             原生 Android 应用
├─ db/                  Web 数据层与 Schema
├─ drizzle/             数据库迁移元数据
├─ public/              Web 静态资源
├─ tests/               Web 测试
├─ worker/              Cloudflare Worker 入口
└─ releases/            本地 APK 发布产物（不纳入 Git）
```

## 参与贡献

欢迎提交 Issue 或 Pull Request。提交代码前建议先运行：

```bash
npm run build
npm run lint
```

Android 相关改动请同时执行 `assembleDebug`，确认 APK 可以正常生成。

## 开源许可

本项目采用 [MIT License](LICENSE) 开源。你可以在遵守许可证条款的前提下自由使用、修改和分发本项目。
