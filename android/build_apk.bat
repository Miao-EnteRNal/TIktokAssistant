@echo off
set JAVA_HOME=D:\HBuilderX\plugins\amazon-corretto
set GRADLE_OPTS=-Xmx4096m -Djava.net.preferIPv4Stack=true -Djava.net.preferIPv6Addresses=false -Dsun.net.maxDatagramSockets=2048 -Djdk.nio.channel.spi.DefaultSelectorProvider=sun.nio.ch.PollSelectorProvider
cd /d D:\DY\android
call gradlew.bat assembleDebug --no-daemon --max-workers=1
pause