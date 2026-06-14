#!/usr/bin/env bash
set -euo pipefail

REPO_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
FRONTEND_DIR="$REPO_ROOT/frontend"
BACKEND_DIR="$REPO_ROOT/backend"
PIDS_DIR="$REPO_ROOT/scripts/pids"
LOGS_DIR="$REPO_ROOT/scripts/logs"

mkdir -p "$PIDS_DIR" "$LOGS_DIR"

backend_pidfile="$PIDS_DIR/backend.pid"
frontend_pidfile="$PIDS_DIR/frontend.pid"

function usage() {
  cat <<EOF
Usage: $0 <command>
Commands:
  build     Build backend (maven) and frontend (npm build)
  start     Start backend and frontend dev servers (background)
  stop      Stop running servers
  logs      Tail logs: 'backend'|'frontend'|'all'
  status    Show running status and tail logs
  help      Show this message
Examples:
  $0 build
  $0 start
  $0 status
  $0 stop
EOF
}

function build() {
  echo "Building backend..."
  (cd "$BACKEND_DIR" && mvn -B clean package -DskipTests)

  echo "Building frontend..."
  if [ -d "$FRONTEND_DIR" ]; then
    (cd "$FRONTEND_DIR" && npm install && npm run build)
  else
    echo "No frontend directory found at $FRONTEND_DIR"
  fi
  echo "Build finished."
}

function start() {
  if [ -f "$backend_pidfile" ] && kill -0 "$(cat "$backend_pidfile")" 2>/dev/null; then
    echo "Backend appears to be running (PID $(cat "$backend_pidfile")). Skipping start."
  else
    echo "Starting backend (mvn spring-boot:run) in background..."
    nohup sh -c "cd '$BACKEND_DIR' && mvn -Dspring-boot.run.profiles=dev spring-boot:run" >"$LOGS_DIR/backend.log" 2>&1 &
    echo $! > "$backend_pidfile"
    echo "Backend started PID $(cat "$backend_pidfile")"
  fi

  if [ -d "$FRONTEND_DIR" ]; then
    if [ -f "$frontend_pidfile" ] && kill -0 "$(cat "$frontend_pidfile")" 2>/dev/null; then
      echo "Frontend dev server appears to be running (PID $(cat "$frontend_pidfile")). Skipping start."
    else
      echo "Starting frontend dev server (npm run dev) in background..."
      nohup sh -c "cd '$FRONTEND_DIR' && npm run dev" >"$LOGS_DIR/frontend.log" 2>&1 &
      echo $! > "$frontend_pidfile"
      echo "Frontend started PID $(cat "$frontend_pidfile")"
    fi
  else
    echo "No frontend directory found at $FRONTEND_DIR"
  fi
}

function stop() {
  echo "Stopping services..."
  if [ -f "$backend_pidfile" ]; then
    pid=$(cat "$backend_pidfile") || true
    if [ -n "$pid" ] && kill -0 "$pid" 2>/dev/null; then
      echo "Killing backend PID $pid"
      kill "$pid" || true
      rm -f "$backend_pidfile"
    else
      echo "No backend process found for PID $pid"
      rm -f "$backend_pidfile" || true
    fi
  else
    echo "No backend pidfile"
  fi

  if [ -f "$frontend_pidfile" ]; then
    pid=$(cat "$frontend_pidfile") || true
    if [ -n "$pid" ] && kill -0 "$pid" 2>/dev/null; then
      echo "Killing frontend PID $pid"
      kill "$pid" || true
      rm -f "$frontend_pidfile"
    else
      echo "No frontend process found for PID $pid"
      rm -f "$frontend_pidfile" || true
    fi
  else
    echo "No frontend pidfile"
  fi
}

function status() {
  echo "Backend:"
  if [ -f "$backend_pidfile" ]; then
    pid=$(cat "$backend_pidfile") || true
    if kill -0 "$pid" 2>/dev/null; then
      echo "  Running (PID $pid)"
      echo "  Last 20 lines of log:"
      tail -n 20 "$LOGS_DIR/backend.log" || true
    else
      echo "  Not running, stale pidfile present"
    fi
  else
    echo "  Not running"
  fi

  echo "Frontend:"
  if [ -f "$frontend_pidfile" ]; then
    pid=$(cat "$frontend_pidfile") || true
    if kill -0 "$pid" 2>/dev/null; then
      echo "  Running (PID $pid)"
      echo "  Last 20 lines of log:"
      tail -n 20 "$LOGS_DIR/frontend.log" || true
    else
      echo "  Not running, stale pidfile present"
    fi
  else
    echo "  Not running"
  fi
}

function logs() {
  target=${2:-all}
  echo "Tailing logs for: $target (Ctrl-C to exit)"
  if [[ "$target" == "backend" || "$target" == "all" ]]; then
    if [ -f "$LOGS_DIR/backend.log" ]; then
      tail -n 200 -f "$LOGS_DIR/backend.log" &
    else
      echo "No backend log found"
    fi
  fi
  if [[ "$target" == "frontend" || "$target" == "all" ]]; then
    if [ -f "$LOGS_DIR/frontend.log" ]; then
      tail -n 200 -f "$LOGS_DIR/frontend.log" &
    else
      echo "No frontend log found"
    fi
  fi
  wait
}

case ${1-} in
  build) build ;;
  start) start ;;
  stop) stop ;;
  status) status ;;
  help|-h|--help) usage ;;
  *) usage ; exit 1 ;;
esac
