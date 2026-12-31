#!/usr/bin/env bash
set -euo pipefail

project_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../../.." && pwd)"
cd "$project_root"

platform="${1:-}"
shift || true
mode="record"

if [[ "${1:-}" == "--verify" ]]; then
  mode="verify"
  shift
fi

if [[ $# -gt 0 ]]; then
  echo "用法: $0 <android|desktop|ios> [--verify]" >&2
  exit 2
fi

case "$platform" in
  android)
    if [[ "$mode" == "verify" ]]; then
      exec ./gradlew :androidApp:validateDebugScreenshotTest
    fi
    exec ./gradlew :androidApp:updateDebugScreenshotTest
    ;;
  desktop)
    if [[ "$mode" == "verify" ]]; then
      exec ./gradlew verifyRoborazziDesktop
    fi
    exec ./gradlew recordRoborazziDesktop
    ;;
  ios)
    if [[ "$(uname -s)" != "Darwin" ]]; then
      echo "iOS 截图需要在 macOS 上运行，当前主机是 $(uname -s)。" >&2
      exit 3
    fi
    echo "当前项目尚未接入 iOS Roborazzi 测试源集，暂不能导出 iOS 截图。" >&2
    echo "需要先配置 iosTest 依赖、测试用例和 iOS Simulator 目标。" >&2
    exit 4
    ;;
  *)
    echo "请选择平台: android、desktop 或 ios。" >&2
    exit 2
    ;;
esac
