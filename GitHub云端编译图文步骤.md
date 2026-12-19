# GitHub 云端编译图文步骤（照着点就能出 JAR）

> 为什么走这条路：你本地网络下载 Forge 依赖反复超时（Connect/Read timed out），
> 而 GitHub 的服务器在国外，下这些依赖毫无压力。云端编译 = 让 GitHub 帮你编译，
> 你本地不用下任何 Forge 依赖，彻底绕开网络问题。

---

## 准备工作（只需一次）

- 一个 GitHub 账号（没有就去 github.com 注册，免费）
- 我给你的 AccountSyncMod 文件夹（**解压后的**，含 `.github` 隐藏文件夹）

> ⚠️ 最容易漏的坑：`.github` 是隐藏文件夹，解压后一定要确认它在。
> Windows 资源管理器要点「查看 → 显示 → 隐藏的项目」才看得到。
> 没有它，云端编译就不会自动触发。

---

## 第 1 步：新建仓库

1. 打开 https://github.com 并登录
2. 点**右上角 `+`** → 选 **New repository**
3. Repository name 随便填，比如 `AccountSyncMod`
4. 选 **Public**（免费，私有仓库的 Actions 时长有限额）
5. **不要**勾选 "Add a README file"（保持空仓库，省得待会冲突）
6. 点绿色按钮 **Create repository**

---

## 第 2 步：上传工程文件

1. 建好后会出现一个提示页，点其中的 **"uploading an existing file"**（上传已有文件）链接
2. 打开你解压好的 `AccountSyncMod` 文件夹
3. **全选里面所有文件**（Ctrl+A），包含 `.github`、`.gradle`（若有）、`src`、`build.gradle`、`gradle.properties`、`settings.gradle`、`gradlew`、`gradlew.bat`、`gradle` 文件夹等
4. 把它们**整体拖进**网页的上传区域（或点 "choose your files"）
   - ⚠️ 要拖的是**文件夹里的内容**，不是最外层那层 AccountSyncMod 文件夹本身
   - ⚠️ 确认 `.github` 文件夹也上传了（关键！）
5. 下方 Commit changes 框里随便写点描述，比如 `first commit`
6. 点绿色 **Commit changes**

> 上传时若提示文件数太多，等它传完即可，一般 1~2 分钟。

---

## 第 3 步：触发云端编译

1. 点仓库**顶部的 `Actions` 标签**
2. 第一次进去可能会显示一堆工作流列表，左侧选 **Build Forge Mod**（这就是我给你配好的编译流程）
   - 如果左侧没看到：说明 `.github/workflows/build.yml` 没上传成功，回第 2 步检查
3. 右侧点 **Run workflow**（下拉按钮）
4. 再点弹出的 **Run workflow**（确认）
5. 此时会出现一条正在运行的记录（黄色圆圈 🟡 或转圈）

---

## 第 4 步：等它编译完

1. 点进那条运行记录，能看到实时日志
2. 首次编译约 **5~10 分钟**（它要下 Forge 依赖 + 编译）
3. 等它变成**绿色 ✔**（成功）
   - 如果变**红色 ✖**（失败）：点进去看红色报错，把报错发我

---

## 第 5 步：下载 JAR

1. 编译成功（绿色✔）后，回到这条记录的最上方
2. 右侧 **Artifacts** 区域，会有一个 `AccountSyncMod-jar`（或类似名字）
3. **点它下载**，得到一个 zip
4. 解压这个 zip，里面就是编译好的 **`accountsync-1.0.0.jar`**

---

## 第 6 步：放进游戏

把 `accountsync-1.0.0.jar` 复制到：
```
装了 Forge 1.20.1 的游戏目录/mods/
```
启动游戏，进存档就会弹出登录界面，大功告成。

---

## 常见坑速查

| 现象 | 原因 / 解决 |
|------|-----------|
| Actions 里没有 "Build Forge Mod" | `.github` 文件夹没上传，回第2步补传 |
| 左侧 Actions 显示 "workflows are disabled" | 点上面的绿色按钮启用即可 |
| 编译红色✖失败 | 点进去看报错，把红色的行发我 |
| Artifacts 里没有东西 | 编译没成功，或还没跑完，等绿色✔ |
| 上传时文件丢失/漏了 | 确认拖的是文件夹**里面的内容**，且含 `.github` |

---

## 一句话总结

建空仓库 → 拖入全部文件（含`.github`）→ Actions → Run workflow → 等绿色✔ → Artifacts 下载 jar → 丢进 mods 文件夹。
