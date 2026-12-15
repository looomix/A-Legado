#!/usr/bin/env bash
# 收集发布产物：APK、混淆映射、SHA256 校验和
set -euo pipefail

OUT_DIR="release"
APK_DIR="app/build/outputs/apk/app/release"
MAP_FILE="app/build/outputs/mapping/appRelease/mapping.txt"

rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR/mapping"

shopt -s nullglob
apks=("$APK_DIR"/*.apk)
if [ ${#apks[@]} -eq 0 ]; then
  echo "未找到 APK，请先执行 ./gradlew :app:assembleAppRelease" >&2
  exit 1
fi

for f in "${apks[@]}"; do
  cp "$f" "$OUT_DIR/"
done

if [ -f "$MAP_FILE" ]; then
  cp "$MAP_FILE" "$OUT_DIR/mapping/mapping-appRelease.txt"
fi

if [ -f app/build/outputs/apk/app/release/output-metadata.json ]; then
  cp app/build/outputs/apk/app/release/output-metadata.json "$OUT_DIR/mapping/output-metadata.json"
fi

(
  cd "$OUT_DIR"
  sha256sum ./*.apk | sed 's#\./##' > SHA256SUMS.txt
)

echo "---- 产物清单 ----"
ls -lh "$OUT_DIR"
echo "---- 校验和 ----"
cat "$OUT_DIR/SHA256SUMS.txt"
