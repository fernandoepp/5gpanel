#!/usr/bin/env bash
# =============================================================================
#  Pràctica 1 de xarxes 5G privades - Captures de trànsit per al Wireshark
# =============================================================================
#  Tots els contenidors del nucli (i UERANSIM) es parlen per una xarxa Docker
#  que a la màquina és una interfície pont (bridge) br-xxxxxxxxxxxx. Aquest script
#  grava amb tcpdump el que passa per aquesta interfície en fitxers .pcap i
#  prepara el perfil del Wireshark per llegir-los (annex D.1 del TFG).
#
#  Ús:
#     sudo ./captura.sh perfil             perfil "5G" del Wireshark amb les IP reals
#     sudo ./captura.sh arrencada [s]      reinicia el nucli i en grava l'arrencada
#                                          (registre dels NF al NRF, subscripcions de l'SCP...)
#     sudo ./captura.sh ue [s]             reinicia UERANSIM i grava el registre del mòbil
#                                          (NGAP, autenticació, sessió PDU, PFCP)
#     sudo ./captura.sh grava <nom>        grava fins que premis Ctrl+C
#     sudo ./captura.sh llista             llista les captures fetes
#  [s] = segons que es continua gravant després de l'esdeveniment (per defecte 20)
#
#  Les captures es desen a ~/practica5g/captures/ i el perfil a ~/practica5g/wireshark/.
#  Explicat a docs/captura.md
# =============================================================================
set -euo pipefail

CONF="/etc/practica5g.conf"
COMPOSE_FILE="sa-deploy.yaml"
ACCIO="${1:-}"; ARG="${2:-}"

info()  { echo "    $*"; }
avis()  { echo "    AVÍS: $*"; }
error() { echo "ERROR: $*" >&2; exit 1; }
ajuda() { sed -n '2,23p' "$0" | sed 's/^# \{0,1\}//'; }

case "$ACCIO" in
    perfil|arrencada|ue|grava|llista) ;;
    -h|--help|"") ajuda; exit 0 ;;
    *) echo "Acció desconeguda: $ACCIO" >&2; ajuda; exit 1 ;;
esac

(( EUID == 0 )) || error "executa'l amb sudo (tcpdump necessita permisos d'administrador)"
USUARI="${SUDO_USER:-root}"
BASE="$(getent passwd "$USUARI" | cut -d: -f6)/practica5g"
IP_MAQUINA=""
if [[ -f "$CONF" ]]; then
    BASE="$(sed -n 's/^BASE=//p' "$CONF")"
    IP_MAQUINA="$(sed -n 's/^IP=//p' "$CONF")"
fi
PROJECTE="$BASE/docker_open5gs"
DIR_UER="$BASE/ueransim"
DIR_CAP="$BASE/captures"
DIR_WS="$BASE/wireshark/perfil_5G"
XARXA="docker_open5gs_default"

compose() { docker compose --project-directory "$PROJECTE" -f "$PROJECTE/$COMPOSE_FILE" "$@"; }
uer()     { docker compose --project-directory "$DIR_UER" -f "$DIR_UER/ueransim.yaml" "$@"; }

# Interfície de la màquina que correspon a la xarxa Docker del nucli: br-<12 primers caràcters de l'id>
interficie() {
    local id nom
    id="$(docker network inspect -f '{{.Id}}' "$XARXA" 2>/dev/null)" \
        || error "no existeix la xarxa $XARXA: el nucli no està creat (instalar_core.sh)"
    nom="$(docker network inspect -f '{{index .Options "com.docker.network.bridge.name"}}' "$XARXA" 2>/dev/null)"
    [[ -n "$nom" && "$nom" != "<no value>" ]] || nom="br-${id:0:12}"
    [[ -e "/sys/class/net/$nom" ]] || error "no trobo la interfície $nom (mira: ip -br link | grep br-)"
    echo "$nom"
}

fitxer() { install -d -o "$USUARI" "$DIR_CAP"; echo "$DIR_CAP/${1}_$(date +%Y%m%d_%H%M%S).pcap"; }

PID_TCPDUMP=""
comenca() {   # comenca <interfície> <fitxer>
    tcpdump -i "$1" -n -s0 -U -w "$2" >/dev/null 2>"$2.log" &
    PID_TCPDUMP=$!
    sleep 1
    kill -0 "$PID_TCPDUMP" 2>/dev/null || { cat "$2.log" >&2; error "tcpdump no ha arrencat"; }
    info "gravant la interfície $1 a $2"
}
acaba() {     # acaba <fitxer>
    [[ -n "$PID_TCPDUMP" ]] && kill -TERM "$PID_TCPDUMP" 2>/dev/null && wait "$PID_TCPDUMP" 2>/dev/null || true
    PID_TCPDUMP=""
    local n; n="$(grep -o '[0-9]* packets captured' "$1.log" 2>/dev/null | cut -d' ' -f1 || true)"
    rm -f "$1.log"
    chown "$USUARI": "$1" 2>/dev/null || true
    info "captura desada: $1 (${n:-?} paquets)"
    copiar_al_pc "$1"
}
trap 'acaba_si_cal' EXIT
acaba_si_cal() { [[ -z "$PID_TCPDUMP" ]] || kill -TERM "$PID_TCPDUMP" 2>/dev/null || true; }

copiar_al_pc() {
    local ip="${IP_MAQUINA:-<IP de la màquina>}"
    echo
    echo "  Per obrir-la al Wireshark de l'ordinador, copia-la amb (des del PC, no des de la màquina virtual):"
    echo "    scp $USUARI@$ip:${1/#$BASE/practica5g} ."
}

esperar_log() {   # esperar_log <contenidor> <text> <segons màxims>
    local t=0
    while (( t < $3 )); do
        grep -q "$2" < <(docker logs "$1" 2>&1) && return 0
        printf "."; sleep 1; t=$((t + 1))
    done
    return 1
}

segons() { [[ "${ARG:-}" =~ ^[0-9]+$ ]] && echo "$ARG" || echo 20; }

# --- perfil del Wireshark ------------------------------------------------------
perfil() {
    install -d "$DIR_WS"
    {
        echo "# Fitxer hosts del perfil 5G del Wireshark: posa nom a les IP dels contenidors."
        echo "# Generat per captura.sh el $(date '+%F %T') amb les IP reals de la xarxa $XARXA."
        if docker network inspect "$XARXA" >/dev/null 2>&1; then
            docker network inspect -f '{{range .Containers}}{{.IPv4Address}} {{.Name}}{{"\n"}}{{end}}' "$XARXA" \
                | sed 's|/[0-9]*||' | awk 'NF == 2 {printf "%-16s %s\n", $1, $2}' | sort -t. -k4 -n
            gw="$(docker network inspect -f '{{range .IPAM.Config}}{{.Gateway}}{{end}}' "$XARXA")"
            [[ -n "$gw" ]] && printf "%-16s %s\n" "$gw" "docker-gw"
        else
            avis "la xarxa $XARXA no existeix: es fan servir les IP per defecte de Supreeth" >&2
            sed -n 's/^\([A-Z]*\)_IP=\(172\.[0-9.]*\)$/\2 \1/p' "$PROJECTE/.env" | tr 'A-Z' 'a-z' \
                | awk '{printf "%-16s %s\n", $1, $2}'
        fi
        [[ -n "$IP_MAQUINA" ]] && printf "%-16s %s\n" "$IP_MAQUINA" "maquina-nucli"
    } > "$DIR_WS/hosts"
    # gNB i mòbil simulats, encara que ara no estiguin en marxa
    local v c ipu
    for v in NR_GNB_IP:nr_gnb NR_UE_IP:nr_ue; do
        c="${v#*:}"; grep -qw "$c" "$DIR_WS/hosts" && continue
        ipu="$(sed -n "s/^${v%%:*}=//p" "$DIR_UER/.env" 2>/dev/null | tail -1)"
        [[ -n "$ipu" ]] && printf "%-16s %s\n" "$ipu" "$c" >> "$DIR_WS/hosts"
    done

    # Les NF del nucli es parlen per HTTP/2 (interfícies SBI) al port 7777, sense xifrar.
    # El Wireshark no sap que el 7777 és HTTP/2: aquesta regla és "Analitza > Descodifica com...".
    cat > "$DIR_WS/decode_as_entries" <<'TXT'
# "Decode As" entries file for Wireshark (perfil 5G de la pràctica 1)
decode_as_entry: tcp.port,7777,(none),HTTP2
decode_as_entry: tcp.port,7778,(none),HTTP2
decode_as_entry: tcp.port,7779,(none),HTTP2
TXT
    # Fer servir el fitxer hosts per posar nom a les adreces
    cat > "$DIR_WS/preferences" <<'TXT'
# Preferències del perfil 5G de la pràctica 1 (la resta, per defecte)
nameres.network_name: TRUE
nameres.use_external_name_resolver: FALSE
TXT
    tar -C "$(dirname "$DIR_WS")" -czf "$BASE/wireshark/perfil_5G.tar.gz" "$(basename "$DIR_WS")"
    chown -R "$USUARI": "$BASE/wireshark"
    echo "Perfil del Wireshark a $DIR_WS:"
    sed 's/^/    /' "$DIR_WS/hosts" | grep -v '^    #'
    cat <<TXT

  Copia'l a l'ordinador (des del PC):
    scp -r $USUARI@${IP_MAQUINA:-<IP>}:practica5g/wireshark/perfil_5G .
  i posa la carpeta perfil_5G dins la carpeta de perfils del Wireshark:
    Windows: %APPDATA%\\Wireshark\\profiles\\      Linux/macOS: ~/.config/wireshark/profiles/
  Al Wireshark, tria el perfil a la barra inferior (a la dreta) o a Edita > Perfils de configuració.
TXT
}

# --- arrencada del nucli ---------------------------------------------------------
arrencada() {
    local s f br; s="$(segons)"
    [[ -f "$PROJECTE/$COMPOSE_FILE" ]] || error "no trobo el nucli a $PROJECTE"
    echo "==> Captura de l'arrencada del nucli"
    if [[ -f "$DIR_UER/ueransim.yaml" ]]; then
        info "parant UERANSIM (va enganxat a la xarxa del nucli)"; uer down >/dev/null 2>&1 || true
    fi
    info "parant el nucli"
    compose down >/dev/null 2>&1 || true
    info "creant els contenidors i la xarxa sense arrencar-los (docker compose up --no-start)"
    compose up --no-start >/dev/null 2>&1 || error "no s'han pogut crear els contenidors del nucli"
    br="$(interficie)"; f="$(fitxer arrencada_nucli)"
    comenca "$br" "$f"
    info "arrencant el nucli"
    compose up -d >/dev/null 2>&1 || error "el nucli no ha arrencat (docker compose -f $COMPOSE_FILE up -d)"
    printf "    esperant que l'SMF s'associï amb l'UPF (PFCP) "
    esperar_log smf 'PFCP associated' 60 && echo " fet" || { echo; avis "l'SMF no s'ha associat amb l'UPF en 60 s"; }
    info "es continua gravant $s s més"
    sleep "$s"
    acaba "$f"
    echo
    echo "  UERANSIM queda aturat: torna'l a arrencar amb  sudo ./ueransim.sh arrenca"
}

# --- registre del mòbil simulat -------------------------------------------------
ue() {
    local s f br; s="$(segons)"
    [[ -f "$DIR_UER/ueransim.yaml" ]] || error "UERANSIM no està preparat: sudo ./ueransim.sh prepara"
    echo "==> Captura del registre del mòbil simulat"
    uer down >/dev/null 2>&1 || true
    br="$(interficie)"; f="$(fitxer registre_ue)"
    comenca "$br" "$f"
    info "arrencant la gNB i el mòbil simulats"
    uer up -d >/dev/null 2>&1 || error "UERANSIM no ha arrencat (sudo ./ueransim.sh arrenca)"
    printf "    esperant la sessió de dades del mòbil "
    esperar_log nr_ue 'TUN interface\[' 60 && echo " fet" || { echo; avis "el mòbil no ha obert la sessió en 60 s"; }
    info "es continua gravant $s s més (aprofita per fer un ping des del mòbil)"
    sleep "$s"
    acaba "$f"
}

# --- captura lliure --------------------------------------------------------------
grava() {
    local nom="${ARG:-captura}" f br
    [[ "$nom" =~ ^[A-Za-z0-9_-]+$ ]] || error "el nom només pot tenir lletres, xifres, - i _"
    br="$(interficie)"; f="$(fitxer "$nom")"
    comenca "$br" "$f"
    echo "    Fes ara la prova (en una altra terminal). Prem Ctrl+C per acabar la captura."
    trap 'echo' INT
    wait "$PID_TCPDUMP" 2>/dev/null || true
    trap - INT
    acaba "$f"
}

case "$ACCIO" in
    perfil)    perfil ;;
    arrencada) arrencada ;;
    ue)        ue ;;
    grava)     grava ;;
    llista)    ls -lh "$DIR_CAP"/*.pcap 2>/dev/null | awk '{print "    " $5 "  " $9}' || echo "    (cap captura)" ;;
esac
