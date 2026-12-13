#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"

case "${1:-01}" in
  01|1) lesson=01-search ;;
  02|2) lesson=02-selection ;;
  07|7) lesson=07-import ;;
  *) echo "사용법: bash run.sh [01|02|07]" >&2; exit 2 ;;
esac
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
tools=(mise exec java@temurin-17 kotlin@2.4.21 --)
"${tools[@]}" kotlinc "$lesson/Main.kt" -include-runtime -d "$out/lesson.jar"
"${tools[@]}" java -jar "$out/lesson.jar"
