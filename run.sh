#!/bin/bash
# Runs Placify (build first with ./build.sh)
cd "$(dirname "$0")"
java -cp "out:lib/*" ui.Main
