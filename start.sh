#!/usr/bin/env sh
# Launch CoralCove on macOS / Linux (counterpart of start.bat).
set -eu
cd "$(dirname "$0")"

echo "Starting CoralCove Resort Management..."
if ! command -v java >/dev/null 2>&1; then
    echo "[ERROR] Java (JDK 21 or newer) was not found on your PATH." >&2
    exit 1
fi

# The JavaFX build targets release 21; fail early with a clear message.
major=$(java -version 2>&1 | awk -F'"' '/version/ {split($2, v, "."); print v[1]; exit}')
if [ -n "${major:-}" ] && [ "$major" -lt 21 ] 2>/dev/null; then
    echo "[ERROR] JDK 21 or newer is required (found Java $major)." >&2
    exit 1
fi

if ! ./mvnw javafx:run; then
    echo >&2
    echo "[ERROR] CoralCove failed to start. Check data/coralcove.log for details." >&2
    exit 1
fi
