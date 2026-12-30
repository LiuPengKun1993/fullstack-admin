#!/usr/bin/env bash
# 启动订单服务（默认 8081 端口）
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=java_env.sh
source "$SCRIPT_DIR/java_env.sh"

cd "$SCRIPT_DIR"
"$MVN" -q -pl services/order-service -am package -DskipTests
exec "$JAVA" -jar "$SCRIPT_DIR/services/order-service/target/order-service-1.0.0.jar" "$@"
