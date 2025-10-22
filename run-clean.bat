@echo off
REM CHESSSI Run Script with Warning Suppression
setlocal

set JAVA_HOME=D:\Apps\Java\jdk-24
set PATH=%JAVA_HOME%\bin;%PATH%

echo Starting CHESSSI Chess Game...
echo.

REM Run with JVM options to suppress warnings
call mvnw.cmd javafx:run ^
  -Djavafx.platform=win ^
  -XX:+IgnoreUnrecognizedVMOptions ^
  --add-opens=javafx.graphics/com.sun.javafx.application=ALL-UNNAMED ^
  --enable-native-access=javafx.graphics

endlocal
