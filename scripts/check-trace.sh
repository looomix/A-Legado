#!/usr/bin/env bash
# 闸门三：品牌痕迹扫描
# 作用：确保源码/资源/构建脚本中不残留上游项目的包名、作者、仓库等标识。
# 说明：LICENSE 与 md 文档中的 GPL 署名属于许可证要求，必须保留，因此排除。
set -uo pipefail

PATTERN='com\.legado|io\.legado|gedoor|LegadoTeam|legado-E|Legado Sigma'
HITS=$(grep -rInE "$PATTERN" . \
  --exclude-dir=.git \
  --exclude-dir=build \
  --exclude-dir=.gradle \
  --exclude-dir=release \
  --exclude='*.md' \
  --exclude='LICENSE*' \
  --exclude='*.patch' \
  --exclude='check-trace.sh' 2>/dev/null || true)

if [ -n "$HITS" ]; then
  echo "::error::发现疑似上游痕迹，请处理后再提交："
  echo "$HITS" | head -40
  exit 1
fi

echo "痕迹扫描通过：未发现上游项目标识。"
