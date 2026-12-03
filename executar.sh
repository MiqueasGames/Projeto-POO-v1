#!/bin/sh
# Executa o programa. O driver do MySQL (mysql-connector-j-*.jar) deve estar em ./lib
# Usuário/senha do MySQL: edite o arquivo banco.properties (raiz do projeto).
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp "out:lib/*" com.classes.View.Main
