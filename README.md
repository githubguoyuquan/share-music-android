# Share Music — Android 客户端

原生 Android 客户端（Jetpack Compose），连接自托管的 Share Music（Next.js）服务。通过设置中的「服务器地址」指向本机或局域网开发服，登录方式与 Web 一致（`Cookie: token=`）。

## 构建

1. 安装 [Android Studio](https://developer.android.com/studio) 或 Android SDK，配置 `ANDROID_HOME`，或在项目根目录创建 `local.properties`：
   ```properties
   sdk.dir=/path/to/Android/sdk
   ```
2. 构建调试包：
   ```bash
   ./gradlew assembleDebug
   ```
3. APK：`app/build/outputs/apk/debug/app-debug.apk`

## 连接本地服务

- 电脑：`next dev -H 0.0.0.0 -p 3000`（或等价命令），保证手机与电脑同一局域网。
- 真机：在 App「设置」填写 `http://<电脑IP>:3000`。
- 模拟器默认：`http://10.0.2.2:3000`。
- 开发构建已允许 HTTP 明文（cleartext）；生产环境建议 HTTPS。

## 许可

与上游服务端项目约定一致（若未指定，由仓库所有者补充）。
