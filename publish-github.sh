#!/usr/bin/env bash
# 创建 GitHub 公开仓库并推送当前分支（需要已执行 gh auth login）
set -euo pipefail

REPO_NAME="${1:-fullstack-admin}"
DESCRIPTION="${2:-全栈管理后台：Spring Boot 3 多模块 Monorepo + Vue 3 + MySQL + Redis + JWT}"

cd "$(dirname "${BASH_SOURCE[0]}")"

if gh repo view "LiuPengKun1993/${REPO_NAME}" >/dev/null 2>&1; then
  echo "仓库已存在：LiuPengKun1993/${REPO_NAME}"
else
  gh repo create "LiuPengKun1993/${REPO_NAME}" \
    --public \
    --description "${DESCRIPTION}" \
    --source=. \
    --remote=origin \
    --push
  echo "仓库已创建并推送：https://github.com/LiuPengKun1993/${REPO_NAME}"
  exit 0
fi

git push -u origin HEAD
echo "推送完成：https://github.com/LiuPengKun1993/${REPO_NAME}"
