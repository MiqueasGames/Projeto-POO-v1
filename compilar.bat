@echo off
REM Compila o projeto (requer JDK 11+). Saida em .\out
if not exist out mkdir out
dir /s /b src\*.java > fontes.txt
javac -encoding UTF-8 -d out @fontes.txt
del fontes.txt
echo Compilado.
