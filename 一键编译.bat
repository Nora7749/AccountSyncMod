@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion
cd /d "%~dp0"

echo ============================================================
echo            AccountSyncMod  一键编译脚本
echo            会把源码编译成可放进 mods 的 JAR
echo ============================================================
echo.

REM ---------- 第 1 步：寻找 JDK 17 ----------
echo [1/4] 正在查找 JDK 17 ...
set "JAVA17="

REM 优先：常见安装路径
for %%D in (
    "C:\Program Files\Eclipse Adoptium"
    "C:\Program Files\Java"
    "C:\Program Files\Microsoft\jdk"
    "C:\Program Files\Amazon Corretto"
    "C:\Program Files\Zulu"
) do (
    if exist %%~D (
        for /d %%J in ("%%~D\*") do (
            echo %%J | findstr /i "17" >nul && set "JAVA17=%%~J"
        )
    )
)

REM 其次：JAVA_HOME
if not defined JAVA17 (
    if defined JAVA_HOME (
        echo %JAVA_HOME% | findstr /i "17" >nul && set "JAVA17=%JAVA_HOME%"
    )
)

REM 最后：PATH 里的 java
if not defined JAVA17 (
    for /f "tokens=*" %%V in ('java -version 2^>^&1 ^| findstr /i "17"') do set "JAVA17=java"
)

if not defined JAVA17 (
    echo.
    echo [错误] 没找到 JDK 17！
    echo 本模组是 1.20.1，必须用 JDK 17 编译。
    echo 请下载安装：https://adoptium.net  （选 Temurin 17，装完重跑本脚本）
    echo.
    pause
    exit /b 1
)
echo   找到 JDK 17：%JAVA17%
set "JAVA_HOME=%JAVA17%"
set "PATH=%JAVA_HOME%\bin;%PATH%"

REM ---------- 第 2 步：补齐 gradle wrapper（若缺失）----------
echo.
echo [2/4] 检查 Gradle Wrapper ...
if not exist "gradle\wrapper\gradle-wrapper.jar" (
    echo   wrapper 缺失，正在尝试用 gradle 生成 ...
    where gradle >nul 2>nul
    if !errorlevel!==0 (
        gradle wrapper --gradle-version 8.1.1
    ) else (
        echo   [提示] 没装 gradle，改为在线下载 wrapper ...
        powershell -Command "Invoke-WebRequest -Uri 'https://raw.githubusercontent.com/gradle/gradle/v8.1.1/gradle/wrapper/gradle-wrapper.jar' -OutFile 'gradle\wrapper\gradle-wrapper.jar'" 2>nul
    )
)
if exist "gradle\wrapper\gradle-wrapper.jar" (echo   wrapper 就绪) else (echo   [警告] wrapper 仍缺失，将直接用系统 gradle)

REM ---------- 第 3 步：编译 ----------
echo.
echo [3/4] 开始编译（首次要下 Forge 依赖，可能 5~20 分钟，请耐心等）...
echo       若卡住/超时，可多跑几次本脚本，会接着上次的进度继续下。
echo.
if exist "gradlew.bat" (
    call gradlew.bat build --no-daemon --offline 2>nul
    if !errorlevel! neq 0 (
        echo   [离线编译失败，改在线重试...]
        call gradlew.bat build --no-daemon
    )
) else (
    gradle build --no-daemon
)

REM ---------- 第 4 步：定位产物 ----------
echo.
echo [4/4] 查找编译产物 ...
set "JAR="
for /r "build\libs" %%F in (*.jar) do (
    echo %%F | findstr /i "sources javadoc" >nul || set "JAR=%%F"
)

if defined JAR (
    echo.
    echo ============================================================
    echo   编译成功！JAR 位置：
    echo   %JAR%
    echo ============================================================
    echo.
    echo 把这个 jar 放进 .minecraft\mods 文件夹即可游玩。
    explorer /select,"%JAR%"
) else (
    echo.
    echo ============================================================
    echo   没找到 JAR，编译可能失败了。
    echo   常见原因：
    echo    1. 网络下不动 Forge 依赖 -^> 多跑几次本脚本
    echo    2. 还是不行 -^> 改用 GitHub 云端编译（见 README）
    echo ============================================================
)
echo.
pause
