#!/usr/bin/env bash
# 运行 monorepo 全部模块的测试
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=java_env.sh
source "$SCRIPT_DIR/java_env.sh"

cd "$SCRIPT_DIR"
exec "$MVN" test "$@"
