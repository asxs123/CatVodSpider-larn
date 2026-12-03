#!/usr/bin/env bash
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
if [ $# -eq 0 ]; then
    "$SCRIPT_DIR/gradlew" -p "$SCRIPT_DIR" spiderJar --no-daemon
else
    "$SCRIPT_DIR/gradlew" -p "$SCRIPT_DIR" spiderJar "-PspiderOutput=$(cd "$(dirname "$1")" && pwd)/$(basename "$1")" --no-daemon
fi
