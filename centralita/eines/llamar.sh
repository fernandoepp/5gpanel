#!/usr/bin/env bash
# Llama a móviles del IMS desde la centralita Asterisk del core.
#   ./llamar.sh [-n NOMBRE] [-d REMITENTE] 1004 "Texto que leerá la centralita"
#   NOMBRE y REMITENTE son lo que verá el móvil (por defecto, Centralita y 1000)
#   ./llamar.sh [-d REMITENTE] -f audio.wav 1004       audio grabado (cualquier formato de ffmpeg)
#   ./llamar.sh [-d REMITENTE] -s 1001,1004            los une en una sala para hablar
# Con varios destinos separados por comas, llama a todos a la vez.
set -euo pipefail
CORE=${CORE:-core@192.168.2.99}; DE=1000; NOMBRE=Centralita; AUDIO=""; SALA=""
while getopts "n:d:f:s" o; do case $o in n) NOMBRE=$OPTARG;; d) DE=$OPTARG;; f) AUDIO=$OPTARG;; s) SALA=1;; *) exit 2;; esac; done
shift $((OPTIND-1)); DEST=${1:-}; TEXTO=${2:-}
[[ $DE =~ ^[0-9]{1,15}$ ]] || { echo "Remitente no válido: solo cifras"; exit 2; }
[[ $NOMBRE =~ ^[A-Za-z0-9\ ._-]{1,30}$ ]] || { echo "Nombre no válido: letras sin acentos, cifras y espacios, hasta 30"; exit 2; }
[[ $DEST =~ ^[0-9]{1,15}(,[0-9]{1,15})*$ ]] || { sed -n '2,7p' "$0"; exit 2; }
r() { ssh -o BatchMode=yes "$CORE" "$@"; }
[ "$(r docker inspect -f '{{.State.Running}}' centralita 2>/dev/null)" = true ] || { echo "La centralita está parada (ver LEEME.md)"; exit 1; }
ID=aviso_$(date +%Y%m%d_%H%M%S)_$$
if [ -n "$SALA" ]; then CTX=sala
elif [ -n "$AUDIO" ]; then CTX=aviso
  ffmpeg -v error -i "$AUDIO" -ar 16000 -ac 1 -c:a pcm_s16le -f wav - | r "docker exec -i centralita sh -c 'cat > /avisos/$ID.wav16'"
elif [ -n "$TEXTO" ]; then CTX=aviso
  printf %s "$TEXTO" | r "docker exec -i centralita sh -c 'espeak-ng -v es -s 140 --stdin -w /tmp/$ID.wav && sox -G /tmp/$ID.wav -r 16000 -c 1 -b 16 -t wav /avisos/$ID.wav16 && rm /tmp/$ID.wav'"
else echo "Falta el texto, -f audio o -s"; exit 2; fi
IFS=, read -ra L <<<"$DEST"
for n in "${L[@]}"; do
  printf 'Channel: Local/%s@moviles/n\nCallerID: "%s" <%s>\nMaxRetries: 0\nWaitTime: 45\nContext: %s\nExtension: s\nPriority: 1\nSetvar: AVISO=/avisos/%s\n' "$n" "$NOMBRE" "$DE" "$CTX" "$ID" |
    r "docker exec -i centralita sh -c 'cat > /tmp/$ID.$n.call && mv /tmp/$ID.$n.call /var/spool/asterisk/outgoing/'"
  echo "Llamando a $n"
done
