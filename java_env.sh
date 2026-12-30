#!/usr/bin/env bash
# 选择可用的 JDK：优先 JAVA_HOME，其次 Homebrew openjdk，最后 PATH 中可运行的 java/javac
_java_candidate_ok() {
  local bin_dir="$1"
  [[ -x "$bin_dir/java" && -x "$bin_dir/javac" ]] || return 1
  "$bin_dir/java" -version >/dev/null 2>&1 || return 1
  "$bin_dir/javac" -version >/dev/null 2>&1 || return 1
}

if [[ -n "${JAVA_HOME:-}" ]] && _java_candidate_ok "$JAVA_HOME/bin"; then
  JAVA="$JAVA_HOME/bin/java"
  JAVAC="$JAVA_HOME/bin/javac"
elif _java_candidate_ok "/opt/homebrew/opt/openjdk/bin"; then
  JAVA="/opt/homebrew/opt/openjdk/bin/java"
  JAVAC="/opt/homebrew/opt/openjdk/bin/javac"
elif [[ -n "$(command -v java 2>/dev/null || true)" && -n "$(command -v javac 2>/dev/null || true)" ]] \
  && _java_candidate_ok "$(dirname "$(command -v java)")"; then
  JAVA="$(command -v java)"
  JAVAC="$(command -v javac)"
else
  echo "未找到可用 JDK（需要 JDK 17+），请先安装，例如：brew install openjdk" >&2
  exit 1
fi

_java_home="$(cd "$(dirname "$JAVA")/.." && pwd)"
export JAVA_HOME="$_java_home"
export PATH="$JAVA_HOME/bin:$PATH"

if command -v mvn >/dev/null 2>&1; then
  MVN="$(command -v mvn)"
elif [[ -x "/opt/homebrew/bin/mvn" ]]; then
  MVN="/opt/homebrew/bin/mvn"
else
  echo "未找到 mvn，请先安装 Maven，例如：brew install maven" >&2
  exit 1
fi
