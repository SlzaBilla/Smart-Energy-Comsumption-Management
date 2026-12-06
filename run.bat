@echo off
if not exist out mkdir out
javac -d out src\secm\*.java
java -cp out secm.MainApp
