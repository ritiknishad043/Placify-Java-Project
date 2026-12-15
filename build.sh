#!/bin/bash
# Compiles all sources into out/
cd "$(dirname "$0")"
rm -rf out && mkdir out
javac -cp "lib/*" -d out $(find src -name "*.java") && echo "Build successful."
