#!/usr/bin/env bash
# 启动用户服务（默认 8082 端口）
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=java_env.sh
source "$SCRIPT_DIR/java_env.sh"

cd "$SCRIPT_DIR"
"$MVN" -q -pl services/user-service -am package -DskipTests
exec "$JAVA" -jar "$SCRIPT_DIR/services/user-service/target/user-service-1.0.0.jar" "$@"
