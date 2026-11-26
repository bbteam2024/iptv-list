# NewTV Player —— Android TV 直播应用

一个用 Kotlin + Jetpack Compose 写的安卓电视直播 App，参考商业电视盒子的交互，数据源用 IPTV-org 的公开 m3u 列表。**无登录、无账号、无付费墙**，打开即看。

## 功能

- 频道列表（默认 228 个中文频道，来自 IPTV-org）
- 按分类浏览（新闻 / 体育 / 电影 / 综合 …）
- 遥控器搜索频道
- 内置 ExoPlayer 播放，支持 m3u8/HLS、Referer 校验
- 收藏频道（★）
- 网络失败时自动回退到 APK 内置的频道列表
- 遥控器/方向键全导航，焦点高亮

## 一、构建 APK（GitHub 云端，本机无需装环境）

### 第 1 步：在 GitHub 建一个空仓库

1. 打开 https://github.com/new
2. Repository name 填 `NewTVPlayer`（或任意名字）
3. 选择 **Public**（私有仓库也能构建，但公开更简单）
4. **不要**勾选 "Add a README file"、`.gitignore`、`license`（保持完全空仓库）
5. 点 Create repository

### 第 2 步：把本项目文件推上去

在本项目目录（`NewTVPlayer/`）打开命令行，依次执行（把 `你的用户名` 换成你的 GitHub 用户名）：

```bash
git init
git add .
git commit -m "NewTV Player initial"
git branch -M main
git remote add origin https://github.com/你的用户名/NewTVPlayer.git
git push -u origin main
```

如果 push 时弹出登录窗口，用浏览器登录 GitHub 即可（Windows 上 Git 会弹出凭据窗口）。若没有弹窗，可先安装 GitHub CLI（https://cli.github.com）并执行 `gh auth login`，或用个人访问令牌（PAT）代替密码。

### 第 3 步：等待自动构建并下载 APK

1. 打开你的仓库页面，点顶部 **Actions** 标签
2. 左侧选 **Build NewTV Player APK**，会看到一次正在运行的构建（黄色圆圈）
3. 等它变成绿色对勾（约 3-6 分钟，首次会慢一些）
4. 点进这次构建，页面底部 **Artifacts** 里有 `NewTVPlayer-APK`
5. 下载并解压，得到 `NewTVPlayer.apk`

> 如果构建失败（红色叉），点进去看日志。常见原因：依赖版本问题。把日志发给我即可。

## 二、安装到安卓电视

任选一种：

- **U 盘安装**：把 APK 拷到 U 盘，插到电视上，用电视自带的文件管理器打开安装（需在设置里允许"未知来源"）
- **adb 安装**：电视和电脑在同一网络，开启电视的"开发者选项 → 网络调试"，然后：
  ```bash
  adb connect 电视IP:5555
  adb install NewTVPlayer.apk
  ```
- **远程推送工具**：如 `Send Files to TV` 这类 App，从手机推送到电视

首次安装后，在电视的"应用"列表里找到 **NewTV Player** 打开即可。

## 三、遥控器操作

| 操作 | 说明 |
|---|---|
| 方向键 | 在频道卡片间移动焦点 |
| OK / 确定 | 播放选中的频道 / 切换分类 |
| 菜单键或长焦 | 点星标收藏/取消收藏 |
| 返回键 | 播放时退出到列表；列表时退出应用 |
| 播放界面 | 方向键快进/快退，OK 暂停/播放 |

## 四、常见问题

- **某些频道播放失败**：公开源质量参差不齐，部分是地区限制或临时失效。可换其他频道，或点"重新加载"刷新列表。
- **台标不显示**：部分台标图片链接失效，不影响播放。
- **想换数据源**：编辑 `app/src/main/java/com/newtv/player/data/ChannelRepository.kt` 里的 `DEFAULT_SOURCE` 常量，改成其他 m3u 地址，重新 push 即可自动重新构建。
- **无网络时**：App 会自动用内置的 `channels.m3u`（随 APK 打包），仍可看到频道列表，但播放需要联网。

## 五、法律与合规

本 App 只是播放列表的客户端，不托管任何视频内容。频道地址来自 IPTV-org 公开仓库（https://github.com/iptv-org/iptv），由其声明为版权方公开的视频流。请确保在你的地区合规使用；如需商用分发，请自行确认各频道的播放授权。

---

由 WorkBuddy 生成。需要改功能/换 UI/加 EPG 节目单，随时告诉我。
