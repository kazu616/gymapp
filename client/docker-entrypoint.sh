#!/bin/sh
set -eu
: "${DISPLAY:?set DISPLAY}" "${GYM_DISPLAY_SIZE:?set GYM_DISPLAY_SIZE}" "${GYM_VNC_PASSWORD:?set GYM_VNC_PASSWORD}"
umask 077
password_file="$(mktemp)"
x11vnc -storepasswd "$GYM_VNC_PASSWORD" "$password_file" >/dev/null
Xvfb "$DISPLAY" -screen 0 "$GYM_DISPLAY_SIZE" -nolisten tcp &
x_pid=$!
v_pid=
j_pid=
cleanup() {
  for pid in "$j_pid" "$v_pid" "$x_pid"; do
    if [ -n "$pid" ]; then kill "$pid" 2>/dev/null || true; fi
  done
  rm -f "$password_file"
}
trap cleanup EXIT
trap 'exit 143' TERM INT
for try in 1 2 3 4 5 6 7 8 9 10; do
  if xdpyinfo -display "$DISPLAY" >/dev/null 2>&1; then break; fi
  sleep 1
done
xdpyinfo -display "$DISPLAY" >/dev/null
x11vnc -display "$DISPLAY" -rfbport 5900 -rfbauth "$password_file" -forever -shared &
v_pid=$!
java -jar /app/gym-client.jar &
j_pid=$!
wait "$j_pid"
