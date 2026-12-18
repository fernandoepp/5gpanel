#!/usr/bin/env bash
# Envía un SMS por IMS a uno o varios móviles, como una centralita.
#   ./enviar_sms.sh [-n] [-d REMITENTE] DESTINO[,DESTINO...] "texto"
#   -d  número que verá el móvil (solo cifras, por defecto 1000)
#   -n  prueba: comprueba la orden en una tabla temporal y no envía nada
# Deja el mensaje en la cola del SMSC de Kamailio, que la revisa cada 30 s.
set -euo pipefail
CORE=${CORE:-core@192.168.2.99}; DE=1000; TABLA=messages
while getopts "nd:" o; do case $o in n) TABLA=prueba_sms;; d) DE=$OPTARG;; *) exit 2;; esac; done
shift $((OPTIND-1))
[ $# -eq 2 ] || { sed -n '2,5p' "$0"; exit 2; }
[[ $DE =~ ^[0-9]{1,15}$ ]] || { echo "Remitente no válido: solo cifras"; exit 2; }
[[ $1 =~ ^[0-9]{1,15}(,[0-9]{1,15})*$ ]] || { echo "Destino no válido: solo cifras, separados por comas"; exit 2; }
[ -n "$2" ] && [ ${#2} -le 160 ] || { echo "El texto debe tener entre 1 y 160 caracteres"; exit 2; }
LC_ALL=C grep -q '[^ -~]' <<<"$2" && { echo "Sin acentos, ñ ni emojis: aún no están probados"; exit 2; }
HEX=$(printf %s "$2" | od -An -v -tx1 | tr -d ' \n')
SQL=""; [ $TABLA = messages ] || SQL="CREATE TEMPORARY TABLE $TABLA LIKE messages; "
IFS=, read -ra DEST <<<"$1"
for a in "${DEST[@]}"; do
  SQL+="INSERT INTO $TABLA (caller,callee,text,dcs,valid) VALUES ('$DE','$a',CONVERT(X'$HEX' USING utf8mb4),0,NOW()); "
done
[ $TABLA = messages ] || SQL+="SELECT caller,callee,text,dcs FROM $TABLA;"
SAL=$(ssh -o BatchMode=yes "$CORE" "docker exec -i smsc sh -c 'mysql -h\"\$MYSQL_IP\" -usmsc -pheslo smsc 2>&1; echo rc=\$?'" <<<"$SQL" | grep -v "Using a password") || { echo "No he podido conectar con el core"; exit 1; }
grep -qx 'rc=0' <<<"$SAL" || { echo "Error, no se ha enviado: $SAL"; exit 1; }
grep -vx 'rc=0' <<<"$SAL" || true
[ $TABLA = messages ] && echo "En cola para: $1. Sale en menos de 30 s." || echo "Prueba correcta: no se ha enviado nada."
