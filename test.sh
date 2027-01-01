#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p build/test
javac --release 17 -encoding UTF-8 -d build/test src/*/*.java test/*.java
java -Dfile.encoding=UTF-8 -cp build/test Stories
java -cp build/test Contracts >&2
