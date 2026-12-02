@echo off
rem Uso:  run.bat contar amostras\Dracula-165307.txt the [threads]
rem       run.bat benchmark [--runs 10 --warmup 3 ...]
rem       run.bat graficos [pasta_resultados]
rem       run.bat app
chcp 65001 >nul
cd /d "%~dp0"
set CP=out;lib\jocl-2.0.4.jar
if not exist out mkdir out
javac -encoding UTF-8 -nowarn -cp lib\jocl-2.0.4.jar -d out src\br\unifor\cpc\*.java
if errorlevel 1 (
  echo.
  echo Erro de compilacao. Verifique se o JDK 17+ esta instalado: javac -version
  pause
  exit /b 1
)
set JAVA=java -Xmx2g -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp %CP%
set CMD=%1
if "%CMD%"=="" set CMD=app
if /i "%CMD%"=="contar"    %JAVA% br.unifor.cpc.Main %2 %3 %4
if /i "%CMD%"=="benchmark" %JAVA% -Djava.awt.headless=true br.unifor.cpc.Benchmark %2 %3 %4 %5 %6 %7 %8 %9
if /i "%CMD%"=="graficos"  %JAVA% -Djava.awt.headless=true br.unifor.cpc.ChartGenerator %2
if /i "%CMD%"=="app"       %JAVA% br.unifor.cpc.App
