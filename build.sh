#!/usr/bin/env bash
# 编译并打包 monorepo 中的所有模块
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=java_env.sh
source "$SCRIPT_DIR/java_env.sh"

cd "$SCRIPT_DIR"
exec "$MVN" -q clean package -DskipTests "$@"
