#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
RUNTIME_DIR="$ROOT_DIR/.run"
LOG_DIR="$RUNTIME_DIR/logs"
BACKEND_PID="$RUNTIME_DIR/backend.pid"
FRONTEND_PID="$RUNTIME_DIR/frontend.pid"

require_project() {
  [[ -d "$ROOT_DIR/backend" && -d "$ROOT_DIR/frontend" ]] || { echo "No se encontraron backend/ y frontend/ en $ROOT_DIR"; exit 1; }
}

load_local_env() {
  if [[ -f "$ROOT_DIR/.env.local" ]]; then set -a; source "$ROOT_DIR/.env.local"; set +a; fi
}

alive() { [[ -f "$1" ]] && kill -0 "$(<"$1")" 2>/dev/null; }

status_one() {
  local label="$1" pid_file="$2"
  if alive "$pid_file"; then echo "$label: RUNNING (PID $(<"$pid_file"))"; else echo "$label: STOPPED"; rm -f "$pid_file"; fi
}

start() {
  require_project
  load_local_env
  mkdir -p "$LOG_DIR"
  if alive "$BACKEND_PID" || alive "$FRONTEND_PID"; then echo "Ya existe una instancia administrada por este script."; status; return 0; fi
  rm -f "$BACKEND_PID" "$FRONTEND_PID"
  (
    cd "$ROOT_DIR/backend"
    nohup setsid ./gradlew bootRun --console=plain >"$LOG_DIR/backend.log" 2>&1 & echo $! >"$BACKEND_PID"
  )
  (
    cd "$ROOT_DIR/frontend"
    nohup setsid npm run dev -- --host 127.0.0.1 >"$LOG_DIR/frontend.log" 2>&1 & echo $! >"$FRONTEND_PID"
  )
  sleep 5
  status
  if ! alive "$BACKEND_PID" || ! alive "$FRONTEND_PID"; then echo "Algún servicio no inició. Revisa $LOG_DIR"; return 1; fi
  echo "Backend: http://localhost:8082"
  echo "Frontend: http://localhost:5173"
}

stop_one() {
  local pid_file="$1"
  if alive "$pid_file"; then kill -- "-$(<"$pid_file")" 2>/dev/null || true; fi
  rm -f "$pid_file"
}

stop() { stop_one "$BACKEND_PID"; stop_one "$FRONTEND_PID"; status; }
status() { status_one "Backend" "$BACKEND_PID"; status_one "Frontend" "$FRONTEND_PID"; }
logs() { tail -n 80 "$LOG_DIR/backend.log" "$LOG_DIR/frontend.log" 2>/dev/null || echo "Todavía no hay logs."; }

case "${1:-}" in
  start) start ;;
  stop) stop ;;
  restart) stop; start ;;
  status) status ;;
  logs) logs ;;
  *) echo "Uso: $0 {start|stop|restart|status|logs}"; exit 2 ;;
esac
