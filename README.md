# 🐾 小伴Plus (XiaoBan)

> 教师心理疗愈 AI 伴侣 — Android 应用

小伴是一款面向教师的心理健康陪伴应用。通过 AI 宠物互动、树洞聊天、心情记录、MBTI 人格分析等功能，帮助教师缓解工作压力、关注自身心理健康。

## ✨ 主要功能

| 功能 | 描述 |
|------|------|
| 🐾 **AI 宠物陪伴** | 6 种宠物可选（橘猫/小狗/兔子/仓鼠/仙人掌/绿萝），4 个成长阶段 |
| 💬 **树洞聊天** | DeepSeek AI 对话，流式 SSE 响应，MBTI 适配语气 |
| 📊 **心情日历** | 每日心情记录 + 7 天/30 天趋势可视化 |
| 🧠 **MBTI 测试** | 16 型人格测试，AI 自动适配沟通风格 |
| 🔔 **关怀提醒** | 闹钟式定时提醒（喝水/走动/休息等），AlarmManager 精准触发 |
| 🎨 **主题切换** | 5 套预设配色 + 明暗模式 |
| 🏆 **成长系统** | 成长墙 + 成就殿堂 |
| 🏪 **装饰商店** | 宠物装饰物购买与装备 |
| 📄 **数据管理** | 本地数据导出/清除 |

## 📸 截图

*（运行后可在模拟器或真机上查看）*

## 🛠 技术栈

- **语言**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **架构**: MVVM + Clean Architecture
- **数据库**: Room (KSP)
- **DI**: Hilt (kapt)
- **网络**: Retrofit + OkHttp (SSE 流式)
- **后台**: WorkManager + AlarmManager
- **最低 SDK**: 26 (Android 8.0)
- **编译 SDK**: 34

## 🚀 快速开始

### 环境要求

- JDK 17
- Android Studio Hedgehog+
- Android SDK 34

### 构建

```bash
# 克隆项目
git clone https://github.com/messisvip-ui/XiaoBanApp.git
cd XiaoBanApp

# Debug 构建
./gradlew assembleDebug

# Release 构建
./gradlew assembleRelease
```

APK 输出路径：`app/build/outputs/apk/`

### 配置 AI 服务

1. 安装并启动应用
2. 进入「我的」→「AI 设置」
3. 填入 DeepSeek API Key（[获取地址](https://platform.deepseek.com/)）
4. 可选：修改 API 地址以使用其他兼容服务

## 📁 项目结构

```
app/src/main/java/com/xiaoban/app/
├── data/
│   ├── local/       # Room 数据库、DAO、Entity
│   ├── remote/      # Retrofit 接口、DTO、拦截器
│   ├── prompt/      # 系统提示词组装
│   └── repository/  # 数据仓库实现
├── domain/
│   ├── model/       # 领域模型
│   └── repository/  # 仓库接口
├── di/              # Hilt 依赖注入模块
├── ui/
│   ├── components/  # 共享组件
│   ├── navigation/  # 导航路由
│   ├── screens/     # 各页面
│   └── theme/       # 主题配色
└── worker/          # WorkManager 后台任务
```

## 📄 开源协议

MIT License

---

> 💚 愿每一位教师，都能在忙碌中善待自己。
