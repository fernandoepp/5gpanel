#!/usr/bin/env bash
# =============================================================================
#  Pràctica 2 de xarxes 5G privades - Generar les claus de la SIM
# =============================================================================
#  Genera amb OpenSSL les claus secretes d'una SIM 5G (algorisme MILENAGE):
#     K    clau secreta de l'abonat (128 bits), compartida només per la SIM i el nucli
#     OP   clau de l'operador (128 bits)
#     OPc  clau de l'operador "barrejada" amb la K: OPc = AES-128_K(OP) XOR OP
#  A la SIM i al nucli s'hi grava la K i l'OPc (no cal guardar l'OP a la SIM).
#
#  Ús:
#     genera_claus.sh                genera una K i una OP a l'atzar i calcula l'OPc
#     genera_claus.sh <K> <OP>       només calcula l'OPc d'una K i una OP que ja tens
#     genera_claus.sh --prova        comprova el càlcul amb el joc de prova de 3GPP (TS 35.208)
#
#  Si existeix /etc/practica5g.conf (el deixa instalar_core.sh), també mostra
#  l'IMSI de la SIM del grup i desa les claus a ~/practica5g/sim/claus_grup_X.txt.
# =============================================================================
set -euo pipefail

error() { echo "ERROR: $*" >&2; exit 1; }
command -v openssl >/dev/null || error "falta openssl:  sudo apt install openssl"

es_clau() { [[ "$1" =~ ^[0-9a-fA-F]{32}$ ]]; }

# OPc = AES-128-ECB(clau = K, dades = OP) XOR OP   (3GPP TS 35.206, apartat 4.1)
calcula_opc() {
    local k="$1" op="$2" xifrat res="" i
    # hexadecimal -> bytes (printf amb \xNN) -> AES -> hexadecimal (od)
    xifrat="$(printf "$(sed 's/../\\x&/g' <<<"$op")" \
        | openssl enc -aes-128-ecb -K "$k" -nopad | od -An -tx1 -v | tr -d ' \n')"
    [[ ${#xifrat} -eq 32 ]] || error "OpenSSL no ha xifrat bé l'OP"
    for (( i = 0; i < 32; i += 2 )); do
        res+="$(printf '%02x' $(( 16#${xifrat:i:2} ^ 16#${op:i:2} )))"
    done
    printf '%s\n' "$res"
}

# --- Comprovació amb el joc de prova 1 de 3GPP TS 35.208 ----------------------
if [[ "${1:-}" == "--prova" ]]; then
    K=465b5ce8b199b49faa5f0a2ee238a6bc
    OP=cdc202d5123e20f62b6d676ac72cb318
    ESPERAT=cd63cb71954a9f4e48a5994e37a02baf
    OPC="$(calcula_opc "$K" "$OP")"
    echo "K   = $K"
    echo "OP  = $OP"
    echo "OPc = $OPC"
    if [[ "$OPC" == "$ESPERAT" ]]; then
        echo "Correcte: coincideix amb l'OPc de 3GPP TS 35.208 (joc de prova 1)."
        exit 0
    fi
    error "no coincideix amb l'esperat ($ESPERAT)"
fi

# --- Claus donades o generades a l'atzar ---------------------------------------
if [[ $# -eq 2 ]]; then
    K="${1,,}"; OP="${2,,}"
    es_clau "$K"  || error "la K ha de tenir 32 xifres hexadecimals (0-9, a-f)"
    es_clau "$OP" || error "l'OP ha de tenir 32 xifres hexadecimals (0-9, a-f)"
    GENERADES=0
elif [[ $# -eq 0 ]]; then
    K="$(openssl rand -hex 16)"      # 16 bytes = 128 bits a l'atzar
    OP="$(openssl rand -hex 16)"
    GENERADES=1
else
    sed -n '11,14p' "$0" | sed 's/^#//'
    exit 1
fi
OPC="$(calcula_opc "$K" "$OP")"

# --- Dades del grup (si el nucli s'ha instal·lat amb instalar_core.sh) ----------
GRUP="" MCC="" MNC="" IMSI=""
if [[ -r /etc/practica5g.conf ]]; then
    GRUP="$(sed -n 's/^GRUP=//p' /etc/practica5g.conf)"
    MCC="$(sed -n 's/^MCC=//p' /etc/practica5g.conf)"
    MNC="$(sed -n 's/^MNC=//p' /etc/practica5g.conf)"
    [[ -n "$MCC" && -n "$MNC" ]] && IMSI="${MCC}${MNC}0000000001"
fi

echo "K    = $K"
echo "OP   = $OP"
echo "OPc  = $OPC"
if [[ -n "$IMSI" ]]; then
    echo "IMSI = $IMSI   (grup $GRUP · PLMN $MCC$MNC)"
fi

# --- Desar-les (només si s'han generat ara) -------------------------------------
if (( GENERADES )) && [[ -n "$GRUP" ]]; then
    USUARI="${SUDO_USER:-$(id -un)}"
    CASA="$(getent passwd "$USUARI" | cut -d: -f6)"
    DIR="$CASA/practica5g/sim"
    FITXER="$DIR/claus_grup_${GRUP}.txt"
    mkdir -p "$DIR"
    if [[ -e "$FITXER" ]]; then
        FITXER="$DIR/claus_grup_${GRUP}_$(date +%Y%m%d_%H%M%S).txt"
    fi
    umask 077
    cat > "$FITXER" <<EOF
# Claus de la SIM del grup $GRUP (genera_claus.sh, $(date '+%F %T'))
IMSI=$IMSI
K=$K
OP=$OP
OPC=$OPC
EOF
    [[ "$USUARI" != "$(id -un)" ]] && chown -R "$USUARI": "$DIR"
    echo
    echo "Desades a $FITXER (només les pot llegir el teu usuari)."
fi
