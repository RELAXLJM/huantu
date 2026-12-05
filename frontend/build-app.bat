@echo off
REM ============================================================
REM  寰途 App 一键打包（命令行方式，无需 Android Studio）
REM  用法：直接双击本文件；或在本目录打开命令行运行 build-app.bat
REM  前置：本机已装 node、Android SDK；JDK 21 用 Android Studio 自带 JBR
REM ============================================================
setlocal
cd /d "%~dp0"

echo [1/4] Build web assets...
node node_modules\vite\bin\vite.js build --config vite.config.app.js --mode app
if errorlevel 1 goto fail

echo [2/4] Prepare app entry...
node scripts\prepare-app.mjs
if errorlevel 1 goto fail

echo [3/4] Sync to android...
node node_modules\@capacitor\cli\bin\capacitor sync android
if errorlevel 1 goto fail

echo [4/4] Assemble APK (JDK 21)...
cd android
"C:\Program Files\Android\Android Studio\jbr\bin\java.exe" -classpath "gradle\wrapper\gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain assembleDebug --no-daemon
if errorlevel 1 goto fail
cd ..

echo.
echo ============================================
echo  BUILD SUCCESS
echo  APK: %~dp0android\app\build\outputs\apk\debug\app-debug.apk
echo ============================================
goto end

:fail
echo.
echo BUILD FAILED. 请检查上方报错信息。
:end
endlocal
pause
