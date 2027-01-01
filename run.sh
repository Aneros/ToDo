#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p build/main
javac -encoding UTF-8 --release 17 -d build/main src/*/*.java
exec java -Dfile.encoding=UTF-8 -cp build/main app.Main
