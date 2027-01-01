#!/usr/bin/env bash
set -euo pipefail

export PATH="/opt/homebrew/opt/dotnet@9/bin:$PATH"
export DOTNET_ROOT="/opt/homebrew/opt/dotnet@9/libexec"

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
STS2_APP="$HOME/Library/Application Support/Steam/steamapps/common/Slay the Spire 2/SlayTheSpire2.app/Contents/MacOS/Slay the Spire 2"
GODOT_LOG="$HOME/Library/Application Support/SlayTheSpire2/logs/godot.log"

echo "================ [1/4] Layer 1: Static & PCK Audit ================"
python3 "$ROOT/tools/sts2_qa/audit_static.py"

echo ""
echo "================ [2/4] Build STS2 AIMod (.dll + .pck) ================"
(cd "$ROOT/sts2" && dotnet build --nologo)

echo ""
echo "================ [3/4] Layer 2: Reflection Harmony Audit ================"
(cd "$ROOT/tools/sts2_qa/ReflectionAudit" && dotnet run --nologo)

if [[ "${1:-}" == "--with-game" ]]; then
  echo ""
  echo "================ [4/4] Layer 3: Automated Live Engine Smoke Test ================"
  rm -f "$GODOT_LOG"
  SteamAppId=2868840 SteamGameId=2868840 AIMOD_SMOKE_TEST=1 "$STS2_APP" --windowed >/dev/null 2>&1 &
  GAME_PID=$!
  for i in $(seq 1 45); do
    if ! kill -0 "$GAME_PID" 2>/dev/null; then
      break
    fi
    if [[ -f "$GODOT_LOG" ]] && grep -qE "\[AIMOD_SMOKE_(PASS|FAIL)\]" "$GODOT_LOG"; then
      sleep 1
      break
    fi
    sleep 1
  done
  kill "$GAME_PID" 2>/dev/null || true
  wait "$GAME_PID" 2>/dev/null || true

  echo "--- Smoke Test Log Summary ---"
  grep -E "AIMOD_SMOKE|GetRawText: Key 'AIMOD-|\[ERROR\]|Exception" "$GODOT_LOG" || true
  if grep -q "\[AIMOD_SMOKE_PASS\]" "$GODOT_LOG" && ! grep -q "GetRawText: Key 'AIMOD-" "$GODOT_LOG"; then
    echo ">>> LAYER 3 LIVE ENGINE SMOKE TEST PASSED! <<<"
  else
    echo ">>> LAYER 3 LIVE ENGINE SMOKE TEST FAILED! <<<"
    exit 1
  fi
else
  echo ""
  echo "(Tip: pass --with-game to also run Layer 3 live STS2 engine smoke test)"
fi
