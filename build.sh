#!/bin/bash
# Compiles all sources into ./out
set -e
mkdir -p out
javac -cp "lib/sqlite-jdbc.jar:lib/slf4j-api.jar" -d out $(find src -name "*.java")
echo "Build complete -> out/"
