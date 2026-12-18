#!/usr/bin/env bash
# Teléfono de este PC (número 2000) con su micro y sus auriculares.
#   ./telefono.sh 1004   llama al S21 (1001 S24, 1002 Huawei)
#   ./telefono.sh 600    prueba de eco: te oyes a ti mismo, sin llamar a nadie
#   ./telefono.sh 700    entra en la sala común
# Para colgar: Ctrl+C
set -euo pipefail
DIR=$(cd "$(dirname "$0")" && pwd); CORE_IP=${CORE_IP:-192.168.2.99}
[[ ${1:-} =~ ^([0-9]{3,4}|\+?[0-9]{9,15})$ ]] || { sed -n '2,6p' "$0"; exit 2; }
[ -f "$DIR/clave" ] || { echo "Falta el archivo $DIR/clave"; exit 1; }
T=$(mktemp -d "${XDG_RUNTIME_DIR:-/run/user/$(id -u)}/telefono.XXXXXX"); trap 'docker rm -f telefono_pc >/dev/null 2>&1 || true; rm -rf "$T"' EXIT
cp "$DIR/config" "$T/config"; : > "$T/contacts"
printf '<sip:2000@%s:5090;transport=udp>;auth_pass=%s;regint=60;audio_codecs=G722/16000/1,PCMA/8000/1\n' "$CORE_IP" "$(cat "$DIR/clave")" > "$T/accounts"
TTY=""; [ -t 0 ] && TTY=-t
docker rm -f telefono_pc >/dev/null 2>&1 || true
docker run --rm --init -i $TTY --name telefono_pc --network host --user "$(id -u):$(id -g)" -e HOME=/tmp \
  -e PULSE_SERVER=unix:/pulse -v "/run/user/$(id -u)/pulse/native:/pulse" -v "$T:/conf" \
  telefono_pc baresip -f /conf -e "/dial $1" ${SEGUNDOS:+-t $SEGUNDOS}
