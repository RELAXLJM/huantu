# 寰途旅游（Huantu Travel）

> 一个集景点探索、AI 智能路线规划、社区分享与足迹记录于一体的旅游类应用（毕业设计项目）。

## ✨ 功能特性

- **景点探索**：按关键词 / 城市 / POI 类型搜索景点，支持周边推荐、排行榜、天气查询
- **AI 智能路线**：根据目的地、天数、同行人、偏好自动生成多日旅行路线
- **社区分享**：发帖、评论、点赞 / 收藏 / 有用等互动
- **个人中心**：收藏管理、足迹打卡、个人资料编辑
- **管理后台**：数据看板、用户 / 帖子 / 景点管理、帖子审核

## 🧱 技术栈

| 模块 | 技术 |
| --- | --- |
| 后端 | Spring Boot 4.0.7 · Java 17 · MyBatis · MySQL 8 · Redis |
| Web 前端 | Vue 3 · Vite · Element Plus · Vue Router · Axios |
| 移动端 | Vue 3 · Vant · Capacitor（打包为 Android App） |
| 原生 Android（备份） | Kotlin · Hilt · Retrofit · Room · Glide |

## 📁 目录结构

```
huantu/
├── backend/                  # Spring Boot 后端服务
│   ├── src/main/java/com/huantu/
│   │   ├── controller/       # 控制器层
│   │   ├── service/          # 业务逻辑层（含 AI 路线、地图、图片上传）
│   │   ├── mapper/           # MyBatis 数据访问层
│   │   ├── entity/           # 实体类
│   │   ├── dto/              # 请求 / 响应对象
│   │   └── config/           # 配置类
│   ├── src/main/resources/
│   │   ├── application-example.yml   # 配置模板（复制为 application.yml 使用）
│   │   └── mapper/           # MyBatis XML 映射
│   └── sql/init.sql          # 数据库初始化脚本
├── frontend/                 # Vue 3 前端
│   ├── src/views/            # Web 端页面（游客端 + 管理后台）
│   ├── src/mobile/           # 移动端页面（Vant）
│   └── src/api/              # Axios 接口封装
├── android-native.backup/    # 原生 Android 工程（备份）
├── app-debug.apk             # 打包好的 Android 安装包
└── start-redis.bat           # Windows 下启动 Redis 的脚本
```

## 🌐 环境要求

- JDK 17+
- Maven 3.9+
- Node.js 18+（推荐 20 / 22）
- MySQL 8.0
- Redis 5+

## 🚀 快速开始

### 1. 初始化数据库

```bash
mysql -u root -p < backend/sql/init.sql
```

### 2. 启动后端

复制配置模板并填入你的数据库账号等信息：

```bash
cp backend/src/main/resources/application-example.yml backend/src/main/resources/application.yml
# 编辑 application.yml：填写 MySQL 密码、腾讯地图 Key、AI 大模型 Key 等
```

启动服务：

```bash
cd backend
mvn spring-boot:run
# 默认端口 8080
```

### 3. 启动前端（Web 端）

```bash
cd frontend
npm install
npm run dev
```

### 4. 打包移动端 App

```bash
cd frontend
npm install
npm run build:app
# 生成 dist-app 后，配合 Capacitor 打包到 android 目录
```

## 🔑 密钥配置（重要）

为避免密钥泄露，仓库**不包含**任何真实密钥，请自行申请并配置：

| 密钥 | 配置位置 | 申请地址 |
| --- | --- | --- |
| 腾讯地图 Key | `backend/src/main/resources/application.yml` 的 `tencent.map.api-key` | https://lbs.qq.com |
| AI 大模型 Key | `application.yml` 的 `ai.api-key` | 阿里云百炼 / 文心一言 |
| 阿里云 OSS | `application.yml` 的 `aliyun.oss.*` | https://www.aliyun.com |
| Android 地图 Key | `android-native.backup/app/build.gradle.kts` 与 `AndroidManifest.xml` | https://lbs.qq.com |

> ⚠️ 请勿将真实密钥提交到仓库。`application.yml`、`.env` 等敏感文件已加入 `.gitignore`。

## 📱 APK 下载

已打包的 Android 安装包见仓库根目录：[`app-debug.apk`](./app-debug.apk)（约 4.8 MB，Debug 版本）。

## 📸 界面预览

| 截图 1 | 截图 2 | 截图 3 |
| --- | --- | --- |
| ![screen](screen.png) | ![s2](s2.png) | ![s3](s3.png) |

| 截图 4 | 截图 5 |
| --- | --- |
| ![s4](s4.png) | ![s6](s6.png) |

## 📄 License

本项目仅用于学习与毕业设计用途。
