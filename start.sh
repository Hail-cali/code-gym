#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

for tool in java javac node npm docker curl; do
  command -v "$tool" >/dev/null || { echo "Missing $tool. See README.md." >&2; exit 1; }
done
docker info >/dev/null || { echo "Start Docker Desktop or Docker Engine first." >&2; exit 1; }

port=${PORT:-8090}
[[ "$port" =~ ^[1-9][0-9]{0,4}$ ]] && ((port <= 65535)) || { echo "Invalid PORT" >&2; exit 1; }
url="http://127.0.0.1:$port"
if curl -s --max-time 2 -o /dev/null "$url"; then
  echo "Port $port is busy. Try PORT=9090 ./start.sh" >&2
  exit 1
fi

docker build -t kotlin-gym-runner:0.1 runner
npm --prefix frontend ci --no-audit --no-fund
npm --prefix frontend run build
./backend/gradlew -p backend --max-workers=3 bootJar

java -jar backend/build/libs/kotlin-gym.jar --server.address=127.0.0.1 \
  --server.port="$port" --spring.web.resources.static-locations=file:./frontend/dist/ &
server=$!
trap 'kill "$server" 2>/dev/null || true' EXIT
trap 'exit 130' INT TERM
for ((i=0; i<60; i++)); do
  kill -0 "$server" 2>/dev/null || { wait "$server"; exit 1; }
  if curl -fs --max-time 2 "$url/api/challenges" >/dev/null; then
    echo "Kotlin Gym  $url   (Ctrl+C to stop)"
    if [[ ${OPEN_BROWSER:-1} == 1 ]]; then
      case "$(uname)" in
        Darwin) open "$url" || true ;;
        Linux) if command -v xdg-open >/dev/null; then xdg-open "$url" || true; fi ;;
      esac
    fi
    wait "$server"
    exit 0
  fi
  sleep 1
done
echo "Kotlin Gym startup timed out" >&2
exit 1
