# 怎么把这个模组变成 JAR（三选一）

> 说明：JAR 必须在**有 JDK 17 + 能连 Forge 仓库**的环境里编译。
> 本沙盒环境是 JDK 11 且连不上 Forge 仓库，**无法直接产出可用 JAR**，所以用下面三种方式在你这边编译。

---

## ⭐ 方法一：双击「一键编译.bat」（最省事，推荐先试）

适合：不想折腾 IDEA，只要一个能玩的 jar。

1. 确保解压后的 `AccountSyncMod` 文件夹在你电脑上
2. **先装 JDK 17**：https://adoptium.net （选 Temurin 17，安装时勾选设 JAVA_HOME）
3. **双击 `一键编译.bat`**
4. 脚本会自动：找 JDK17 → 补 wrapper → 编译 → 弹出 jar 位置
5. 把弹出的 jar 放进 `.minecraft/mods` 即可

> 首次要下 Forge 依赖，可能 5~20 分钟；**若超时，再双击跑一次**，会接着上次的进度继续下，多试几次通常就过了。

---

## 方法二：GitHub 云端编译（本地网络差时用这个）

适合：本地反复超时、下不动 Forge 依赖。GitHub 服务器在国外，下依赖无压力。

1. 注册/登录 GitHub → 右上角 `+` → **New repository** → 名字随便（如 AccountSyncMod）→ 选 **Public** → **Create repository**
2. 进仓库 → 点 **uploading an existing file** → 把解压后 `AccountSyncMod` **整个文件夹里的内容**（含 `.github` 隐藏文件夹！）全拖进去 → **Commit changes**
   > ⚠️ 易漏：`.github` 是隐藏文件夹，Windows 要在资源管理器勾选"显示隐藏的项目"才能看到并上传
3. 点仓库顶部 **Actions** → 左侧选 **Build Forge Mod** → 右侧 **Run workflow** → 再点 **Run workflow**
4. 等 5~10 分钟任务变绿 ✔ → 点进去 → 右侧 **Artifacts** → 下载 `AccountSyncMod-jar` → 解压即得 jar

---

## 方法三：IDEA 里编译（想边改代码边调试时用）

适合：打算长期开发、改功能。

1. IDEA 打开 `AccountSyncMod` 文件夹
2. `Ctrl+Alt+Shift+S` → Project SDK 和语言级别都设 **17**
3. `Ctrl+Alt+S` → Build Tools → Gradle → **Gradle JVM** 设 17
4. 右侧 Gradle 面板点 **🔄 刷新**，等 BUILD SUCCESSFUL（首次 3~10 分钟，超时就多刷几次）
5. Gradle 面板 → **Tasks → build → 双击 `build`**
6. 产物在 `build/libs/accountsync-1.0.0.jar`

---

## 编译报错速查

| 报错 | 原因 | 解决 |
|------|------|------|
| `invalid target release: 17` | JDK 不是 17 | 装 Temurin 17，三处都设 17 |
| `Read timed out` / `Connect timed out` | 网络下不动依赖 | 方法一多跑几次；不行就用方法二云端 |
| 找不到 gradlew / wrapper | wrapper 缺失 | 方法一脚本会自动补；或 IDEA 里跑 `gradle wrapper` |

---

## 拿到 jar 后怎么用

把 `accountsync-1.0.0.jar` 放进：
- 客户端：`.minecraft/mods/`
- 服务端：`mods/`

装了 **Forge 1.20.1** 启动即可。进存档会弹出登录界面，注册/登录后数据绑定账号，换 ID 登录同账号数据不丢。
