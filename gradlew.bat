@echo off
rem PixelCrochet textual Gradle bootstrap for Windows.
setlocal
if not defined GRADLE_USER_HOME set GRADLE_USER_HOME=%USERPROFILE%\.gradle
set PIXELCROCHET_GRADLE_CACHE=%GRADLE_USER_HOME%\pixelcrochet-gradle
set GRADLE_HOME=%PIXELCROCHET_GRADLE_CACHE%\gradle-8.9
if exist "%GRADLE_HOME%\bin\gradle.bat" goto execute

powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $cache=$env:PIXELCROCHET_GRADLE_CACHE; $zip=Join-Path $cache 'gradle-8.9-bin.zip'; $url='https://services.gradle.org/distributions/gradle-8.9-bin.zip'; $expected='d725d707bfabd4dfdc958c624003b3c80accc03f7037b5122c4b1d0ef15cecab'; New-Item -ItemType Directory -Force -Path $cache | Out-Null; if (-not (Test-Path $zip)) { Write-Host 'Downloading Gradle 8.9...'; Invoke-WebRequest -Uri $url -OutFile ($zip + '.tmp'); Move-Item -Force ($zip + '.tmp') $zip }; $actual=(Get-FileHash -Algorithm SHA256 -Path $zip).Hash.ToLowerInvariant(); if ($actual -ne $expected) { Remove-Item -Force $zip; throw 'Gradle distribution checksum mismatch.' }; Expand-Archive -Force -Path $zip -DestinationPath $cache"
if errorlevel 1 goto fail

:execute
call "%GRADLE_HOME%\bin\gradle.bat" %*
goto end

:fail
echo PixelCrochet could not start Gradle. 1>&2
exit /b 1

:end
endlocal
