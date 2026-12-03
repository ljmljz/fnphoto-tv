# fnPhoto TV

简体中文 | [English](README_EN.md)

Android TV 端的飞牛 NAS（fnOS）相册浏览应用，用遥控器即可浏览照片、播放视频。

## 功能特点

- **FN Connect 登录**：支持 FN ID（云端）、局域网 IP 或域名，自动探测可达的 NAS
- **图库时间线**：按年/月/日聚合，卡片展示当日照片预览（Immich 风格）
- **文件夹 / 相册 / 收藏 / 最近添加**：常用浏览入口
- **人物**：按人物浏览其时间线与照片
- **地点**：按地理位置浏览照片
- **共享**：他人共享、我的共享、分享链接（对齐 fnOS 网页版）
- **标签 / 智能分类 / 媒体类型**：按标签、AI 场景/信息分类、文件类型筛选
- **搜索**：按文件名搜索
- **照片 / 视频全屏查看**：左右键切换、幻灯片播放、信息浮层
- **视频方向校正**：读取 iPhone MOV 容器旋转信息，自动校正旋转与比例
- **设置页**：连接信息、缓存大小查看与清理
- **低版本兼容**：Android 4.4（API 19），内置 TLS 1.2 支持与字体 API 兼容处理

## 系统要求

- Android TV 或 API 级别 19+（Android 4.4）的 Android 设备
- 运行相册服务的飞牛 NAS（fnOS）
- 与 NAS 处于同一局域网，或可通过 FN Connect 访问

## 安装

1. 克隆仓库：

```bash
git clone https://github.com/ljmljz/fnphoto-tv.git
cd fnPhoto
```

2. 构建发布包：

```bash
./gradlew assembleRelease
```

3. 安装 APK（也可直接从 Releases 下载现成安装包）：

```bash
adb install app/build/outputs/apk/release/app-release.apk
```

## 认证方式

本应用使用 [fnnas-api](https://github.com/FNOSP/fnnas-api)（由 FNOSP 开发）的认证机制：

1. 基于 WebSocket 登录获取访问令牌
2. 使用 API 密钥对请求进行 authx 签名
3. 基于时间戳与随机 nonce 防重放

详见 [API.md](API.md)。

## 使用说明

1. **首次启动**：输入 FN ID、局域网 IP 或域名，再输入账号密码
2. **时间线浏览**：按年月分组，点击日期查看当天照片
3. **侧边菜单**：按遥控器 MENU 键打开（文件夹、相册、收藏、最近添加、搜索、共享、人物、地点、标签、智能分类、媒体类型、设置）
4. **照片/视频**：点击进入全屏查看，左右键切换
5. **详情页按键**：OK 暂停/继续播放，INFO 查看照片信息，上/下键缩放
6. **退出应用**：双击返回键退出

## 项目结构（主要类）

- **LoginActivity**：登录页，作为启动 Activity
- **MainActivity / MainFragment**：主界面与侧边抽屉导航、图库网格
- **SharedActivity**：共享（他人共享 / 我的共享 / 分享链接）
- **CategoriesActivity**：标签 / 智能分类 / 媒体类型
- **SearchActivity / SettingsActivity**：搜索与设置
- **MediaDetailActivity**：全屏照片/视频查看（ExoPlayer，失败回退 MediaPlayer 并做旋转校正）
- **CardPresenter**：图库卡片与预览合成
- **api/**：`FnAuthUtils`、`FnHttpApi`、`FnConnectApi`、`TlsUtils`、`HttpClientProvider`、`Reauthenticator` 等
- **cache/**：`CachedImageLoader`、`ImageCacheManager`（按尺寸分级缓存）
- **player/**：`AuthenticatedHttpDataSourceFactory`（带鉴权的流媒体数据源）

## 主要 API 接口

- 时间线 / 列表：`/p/api/v1/gallery/timeline`、`/p/api/v1/gallery/getList`
- 文件夹 / 相册：`/p/api/v1/photo/folder/list`、`/p/api/v1/album/list`、`/p/api/v1/album/photos`
- 人物 / 地点：`/p/api/v1/ai-person/*`、`/p/api/v1/explore/geos`
- 共享：`/p/api/v1/album_grant/list_to_me`、`/p/api/v1/album_grant/list_mine`、`/p/api/v1/share_link/list`
- 标签 / 智能分类 / 媒体类型：`/p/api/v1/explore/tags`、`/p/api/v1/ai-smart-rec/categories`、`/p/api/v1/media_category/list`
- 搜索 / 筛选：`POST /p/api/v2/search/results`、`POST /p/api/v1/magic-search/do`
- 流媒体：`/p/api/v1/stream/p/t/{id}/{s|m|xs|xxs|o}/{uuid}`、视频 `/p/api/v1/stream/v/{id}`

所有请求通过 `accesstoken` + `authx` 进行认证。

## 技术栈

- **语言**：Java
- **最低 SDK**：19（Android 4.4 KitKat）
- **目标 SDK**：29（Android 10）
- **TV UI**：Android Leanback
- **图片加载**：Glide 4.12
- **视频播放**：ExoPlayer 2.11.8（失败回退 MediaPlayer）
- **网络**：OkHttp 3.12.x + Retrofit + Gson

## 说明

- 详情“大图”采用中等预览（`/m`，通常为大尺寸图），与网页版一致；部分环境下服务端 `/o` 原图接口会返回 404。
- 图片缓存按目标尺寸分别存储，避免小预览覆盖大图导致模糊。

## 致谢

- 认证实现基于 [fnnas-api](https://github.com/FNOSP/fnnas-api)（FNOSP）
- 使用 Android Leanback 库构建电视优化界面
- 图片加载使用 Glide，视频播放使用 ExoPlayer

## 开源协议

MIT 协议 — 详见 LICENSE 文件

## 贡献指南

欢迎提交 Pull Request。重大变更请先提交 issue 讨论。
