@echo off
REM Executa o programa. O driver do MySQL (mysql-connector-j-*.jar) deve estar em .\lib
chcp 65001 > nul
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp "out;lib\*" com.classes.View.Main
