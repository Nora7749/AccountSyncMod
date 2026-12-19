# Account Sync —— 我的世界 Forge 1.20.1 账号登录 + 跨ID数据同步模组

进入存档/服务器后弹出登录界面，注册或登录账号。玩家数据以“账号名”绑定，
更换 Minecraft 玩家ID（UUID变化）后，登录同一账号即可拿回原来的物品、末影箱、经验等数据。

---

## 一、环境要求

- JDK 17（必须，1.20.1 只支持 17）
- IntelliJ IDEA（社区版即可）
- 已联网（首次构建需下载 Forge 与依赖）

---

## 二、如何把这个文件夹变成模组 JAR

### 方式A：用 IDEA 导入（推荐）

1. 打开 IntelliJ IDEA → `Open` → 选中本 `AccountSyncMod` 文件夹
2. 等待右下角 Gradle 同步完成（首次 3~10 分钟，出现 BUILD SUCCESSFUL）
3. 菜单 `File → Project Structure → Project`，SDK 与语言级别都设为 **17**
4. 右侧 Gradle 面板执行：`Tasks → forgegradle runs → genIntellijRuns`
5. 打包：右侧 Gradle → `Tasks → build → build`，或直接终端运行：
   ```
   gradlew build
   ```
6. 生成的 JAR 在：`build/libs/accountsync-1.0.0.jar`

### 方式B：纯命令行

```
cd AccountSyncMod
gradlew build
```
产物同样在 `build/libs/`。

> 注意：首次运行会生成 `gradle/wrapper/` 等文件。如果 `gradlew` 无法运行，
> 请先用任意 Forge 1.20.1 MDK 生成一次 wrapper，或安装 Gradle 后执行 `gradle wrapper`。

---

## 三、安装到游戏

把 `accountsync-1.0.0.jar` 放到：
- 客户端：`.minecraft/mods/`（需已装 Forge 1.20.1）
- 服务端：`mods/`（服务端也必须是 Forge 1.20.1）

> SQLite JDBC 驱动已通过 jarJar 内嵌，无需单独放置。

---

## 四、怎么用

1. 进游戏/进服务器 → 自动弹出“账号登录系统”界面（ESC 关不掉）
2. 首次点“注册”：输入用户名+密码 → 注册并自动登录，当前背包数据绑定到该账号
3. 之后点“登录”：输入同一账号 → 加载该账号的数据
4. 换一个 Minecraft 名字进服，登录同一账号 → 数据依旧在

---

## 五、数据存储位置

- 账号密码表：`config/accountsync/accounts.dat`（用户名|哈希|盐）
- 玩家数据：`playerdata_accountsync.db`（SQLite，物品栏/末影箱/经验/生命/饱食，以账号名为key）

---

## 六、目录结构

```
AccountSyncMod/
├── build.gradle              # 构建脚本
├── settings.gradle
├── gradle.properties         # 版本与模组信息（改这里改模组名/版本）
├── src/main/java/com/example/accountsync/
│   ├── AccountSyncMod.java   # 主类
│   ├── network/              # 网络包（登录/注册/开界面/结果）
│   ├── screen/LoginScreen.java  # 客户端登录界面
│   ├── auth/                 # 认证 + 数据存取
│   └── event/                # 事件（冻结未登录玩家等）
└── src/main/resources/
    ├── META-INF/mods.toml    # 模组元数据
    ├── pack.mcmeta
    └── assets/accountsync/lang/en_us.json
```

---

## 七、可扩展方向

- 登录超时踢出（在 onPlayerTick 记录进服时间，超时 disconnect）
- 添加 /login /register 命令作为界面备用
- 用 Capability 保存自定义模组数据（货币/技能等）一起入库
- 换 MySQL 实现多服共享数据
