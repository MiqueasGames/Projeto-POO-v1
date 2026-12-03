#!/bin/sh
# Compila o projeto (requer JDK 11+). Saída em ./out
set -e
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
echo "Compilado com sucesso."
