@echo off
cd /d C:\JavaProjects\GuessArena
java -cp "build\classes;dist\lib\mysql-connector-j-9.5.0.jar" server.GameServer
pause