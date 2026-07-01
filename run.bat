@echo off
setlocal
set JAVA_HOME=C:\Program Files\Java\jdk-21.0.11
"%JAVA_HOME%\bin\javac" -d out src\*.java
"%JAVA_HOME%\bin\java" -cp out BankGUI
