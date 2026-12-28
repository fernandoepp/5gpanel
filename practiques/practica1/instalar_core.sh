#!/usr/bin/env bash
# =============================================================================
#  Pràctica 1 de xarxes 5G privades - Instal·lació del nucli (core) 5G
# =============================================================================
#  Instal·la a la màquina virtual (Ubuntu Server) el nucli 5G Open5GS amb els
#  contenidors del projecte herlesupreeth/docker_open5gs, versió genèrica
#  5G autònoma (fitxer sa-deploy.yaml), SENSE VoIP i SENSE 4G.
#
#  Ús:
#     sudo bash instalar_core.sh                    (pregunta el grup i la IP)
#     sudo bash instalar_core.sh --grup 3 --si      (sense preguntes)
#     sudo bash instalar_core.sh --desinstalar      (ho esborra tot)
#     bash instalar_core.sh --help
#
#  Què fa, pas a pas (explicat a docs/instalar_core.md):
#     1. Comprova la màquina (Ubuntu, memòria, disc, Internet).
#     2. Instal·la els programes que calen i el mòdul SCTP del nucli de Linux.
#     3. Instal·la Docker i Docker Compose.
#     4. Descarrega docker_open5gs i n'esborra tot el que no és nucli 5G.
#     5. Configura el .env: PLMN 001 0X i TAC X del grup, IP de la màquina.
#     6. Descarrega les imatges ja fetes (o, si no pot, les compila).
#     7. Arrenca el nucli i comprova que funciona.
#     8. Deixa preparats UERANSIM (gNB i mòbil simulats, sense arrencar) i el
#        perfil del Wireshark.
#
#  Tornar-lo a executar és segur: el que ja està fet no es repeteix i la
#  configuració es torna a aplicar.
# =============================================================================
set -euo pipefail

# --- Valors fixos -------------------------------------------------------------
REPO_SUPREETH="https://github.com/herlesupreeth/docker_open5gs"
IMATGE_CORE_GHCR="ghcr.io/herlesupreeth/docker_open5gs:master"
IMATGE_CORE="docker_open5gs"            # nom que fa servir sa-deploy.yaml
COMPOSE_FILE="sa-deploy.yaml"           # 5G autònom (SA), sense IMS/VoIP
URL_SCRIPTS="${P5G_URL_SCRIPTS:-https://raw.githubusercontent.com/fernandoepp/5gpanel/main/practiques/practica1}"
CONF="/etc/practica5g.conf"
SCRIPTS_AUX=(alta_abonat.sh ueransim.sh captura.sh)   # eines internes (a ~/practica5g/eines)
PONT="br-5g"                            # nom fix de la interfície de la xarxa Docker del nucli

# Del projecte de Supreeth només es queda el que necessita el nucli 5G:
# el fitxer de desplegament, el .env, la llicència, la carpeta base (per si cal
# compilar la imatge) i una carpeta per cada funció de xarxa (NF).
CONSERVAR=(.env "$COMPOSE_FILE" LICENSE base webui nrf scp ausf udr udm smf upf amf pcf bsf nssf)
# Serveis de sa-deploy.yaml que no es fan servir a la pràctica (gràfiques)
SERVEIS_FORA=(grafana metrics)
VOLUMS_FORA=(grafana_data)
# Contenidors del nucli que han d'estar en marxa
CONTENIDORS=(mongo webui nrf scp ausf udr udm smf upf amf pcf bsf nssf)

# --- Opcions ------------------------------------------------------------------
GRUP=""; IP=""; SI=0; FORCAR=0; DESINSTALAR=0
COMPILAR="${P5G_COMPILAR:-0}"

ajuda() {
    sed -n '2,30p' "$0" | sed 's/^# \{0,1\}//'
    cat <<'TXT'
Opcions:
  --grup N        número del grup (1-99): PLMN 001 + 0N (p. ex. 00103) i TAC N
  --ip A.B.C.D    IP d'aquesta màquina (per defecte, la de la ruta per defecte)
  --si            no pregunta res (accepta els valors per defecte)
  --forcar        torna a descarregar docker_open5gs i les imatges
  --compilar      compila la imatge en lloc de descarregar-la feta (20-40 min)
  --desinstalar   para el nucli i esborra ~/practica5g, les imatges i la configuració
TXT
}

while (( $# )); do
    case "$1" in
        --grup)        GRUP="${2:-}"; shift ;;
        --ip)          IP="${2:-}"; shift ;;
        --si)          SI=1 ;;
        --forcar)      FORCAR=1 ;;
        --compilar)    COMPILAR=1 ;;
        --desinstalar) DESINSTALAR=1 ;;
        -h|--help)     ajuda; exit 0 ;;
        *) echo "Opció desconeguda: $1 (mira --help)" >&2; exit 1 ;;
    esac
    shift
done

# --- Funcions d'ajuda ---------------------------------------------------------
pas()   { echo; echo "==> [$1/8] $2"; }
info()  { echo "    $*"; }
avis()  { echo "    AVÍS: $*"; }
error() { echo; echo "ERROR: $*" >&2; exit 1; }

preguntar() {   # preguntar <text> <variable> <per defecte>
    local resposta
    if (( SI )); then printf -v "$2" '%s' "$3"; return; fi
    read -r -p "    $1 [$3]: " resposta
    printf -v "$2" '%s' "${resposta:-$3}"
}

si_no() {       # si_no <text>  -> cert si la resposta és s
    (( SI )) && return 0
    local r; read -r -p "    $1 [S/n]: " r
    [[ -z "$r" || "$r" =~ ^[sSyY] ]]
}

apt_inst() { apt-get -o DPkg::Lock::Timeout=900 install -y -qq "$@" >/dev/null; }

compose() { docker compose --project-directory "$PROJECTE" -f "$PROJECTE/$COMPOSE_FILE" "$@"; }

# --- Usuari i carpetes --------------------------------------------------------
(( EUID == 0 )) || error "executa'l amb sudo:  sudo bash $0"
USUARI="${SUDO_USER:-root}"
CASA="$(getent passwd "$USUARI" | cut -d: -f6)"
BASE="$CASA/practica5g"
PROJECTE="$BASE/docker_open5gs"
DIR_UER="$BASE/ueransim"
DIR_SCRIPT="$(cd "$(dirname "$0")" && pwd)"

# --- Desinstal·lar ------------------------------------------------------------
if (( DESINSTALAR )); then
    echo "S'esborrarà: el nucli i UERANSIM (contenidors, xarxa i dades dels abonats),"
    echo "la carpeta $BASE, les imatges docker_open5gs/docker_ueransim i $CONF."
    echo "Docker es queda instal·lat."
    si_no "Continuar?" || exit 0
    if [[ -f "$DIR_UER/ueransim.yaml" ]]; then
        docker compose --project-directory "$DIR_UER" -f "$DIR_UER/ueransim.yaml" down --remove-orphans 2>/dev/null || true
    fi
    if [[ -f "$PROJECTE/$COMPOSE_FILE" ]]; then
        compose down -v --remove-orphans 2>/dev/null || true
    fi
    docker rmi -f "$IMATGE_CORE" "$IMATGE_CORE_GHCR" docker_ueransim \
        ghcr.io/herlesupreeth/docker_ueransim:master >/dev/null 2>&1 || true
    rm -rf "$BASE" "$CONF"
    echo "Fet."
    exit 0
fi

# Valors desats d'una execució anterior (si n'hi ha)
if [[ -f "$CONF" ]]; then
    GRUP="${GRUP:-$(sed -n 's/^GRUP=//p' "$CONF")}"
fi

echo "============================================================"
echo " Pràctica 1 - Instal·lació del nucli 5G (Open5GS, Supreeth)"
echo "============================================================"
echo " Usuari: $USUARI   ·   Carpeta: $BASE"

# =============================================================================
pas 1 "Comprovacions de la màquina"
# =============================================================================
[[ -r /etc/os-release ]] && . /etc/os-release
[[ "${ID:-}" == ubuntu ]] || avis "aquest script està pensat per a Ubuntu (tens ${PRETTY_NAME:-desconegut})"
info "sistema: ${PRETTY_NAME:-?} · $(uname -m) · nucli Linux $(uname -r)"

ARQ="$(uname -m)"
if [[ "$ARQ" != x86_64 ]] && (( ! COMPILAR )); then
    avis "les imatges ja fetes són per a x86_64 i aquesta màquina és $ARQ: es compilaran (més lent)"
    COMPILAR=1
fi

MEM_MB=$(( $(awk '/MemTotal/ {print $2}' /proc/meminfo) / 1024 ))
DISC_GB=$(( $(df -Pk "$CASA" | awk 'NR==2 {print $4}') / 1024 / 1024 ))
CPUS=$(nproc)
info "memòria: ${MEM_MB} MB · processadors: $CPUS · disc lliure: ${DISC_GB} GB"
(( MEM_MB >= 3500 )) || avis "amb menys de 4 GB de memòria el nucli pot anar molt just"
(( CPUS >= 2 ))      || avis "amb 1 sol processador el nucli anirà lent: posa'n 2 o més a la màquina virtual"
(( DISC_GB >= 10 ))  || error "calen almenys 10 GB lliures al disc (en tens $DISC_GB)"

curl -sS -m 10 -o /dev/null https://github.com \
    || error "no hi ha connexió a Internet (no arribo a github.com). Revisa la xarxa de la màquina virtual"
info "connexió a Internet correcta"

# Grup i IP
while true; do
    preguntar "Número del grup (1-99)" GRUP "${GRUP:-1}"
    [[ "$GRUP" =~ ^[0-9]{1,2}$ ]] && (( 10#$GRUP >= 1 )) && break
    (( SI )) && error "--grup ha de ser un número entre 1 i 99"
    echo "    Ha de ser un número entre 1 i 99."
done
GRUP=$((10#$GRUP))
MCC="001"
MNC="$(printf '%02d' "$GRUP")"
TAC="$GRUP"

IFACE="$(ip -4 route show default 2>/dev/null | awk '{print $5; exit}' || true)"
IP_DETECTADA="$(ip -4 -o addr show dev "${IFACE:-lo}" scope global 2>/dev/null | awk '{print $4; exit}' || true)"
IP_DETECTADA="${IP_DETECTADA%/*}"
while true; do
    preguntar "IP d'aquesta màquina${IFACE:+ (interfície $IFACE)}" IP "${IP:-$IP_DETECTADA}"
    [[ "$IP" =~ ^([0-9]{1,3}\.){3}[0-9]{1,3}$ ]] && break
    (( SI )) && error "IP no vàlida: '$IP'"
    echo "    IP no vàlida."
done
grep -qw "$IP" < <(ip -4 -o addr show 2>/dev/null) || avis "la IP $IP no és de cap interfície d'aquesta màquina"

echo
info "Grup $GRUP  ->  PLMN $MCC$MNC (MCC $MCC, MNC $MNC) · TAC $TAC · IP $IP"
si_no "És correcte? Comença la instal·lació" || exit 0

cat > "$CONF" <<CONF
# Pràctica 1 de 5G privada (generat per instalar_core.sh el $(date '+%F %T'))
GRUP=$GRUP
MCC=$MCC
MNC=$MNC
TAC=$TAC
IP=$IP
USUARI=$USUARI
BASE=$BASE
CONF

# =============================================================================
pas 2 "Programes necessaris i mòdul SCTP"
# =============================================================================
info "esperant que Ubuntu acabi les actualitzacions automàtiques, si n'hi ha (apt)"
apt-get -o DPkg::Lock::Timeout=900 update -qq
apt_inst git curl ca-certificates tcpdump iproute2 python3
info "git, curl, tcpdump i python3 a punt"

# L'AMF parla amb la ràdio (o amb la gNB simulada) per SCTP. Els contenidors fan
# servir el nucli de Linux de la màquina, que ha de tenir el mòdul sctp carregat.
if ! modprobe sctp 2>/dev/null; then
    info "falta el mòdul sctp: instal·lant linux-modules-extra-$(uname -r)"
    apt_inst "linux-modules-extra-$(uname -r)" || true
    modprobe sctp || error "no es pot carregar el mòdul sctp del nucli de Linux"
fi
echo sctp > /etc/modules-load.d/sctp.conf
info "mòdul sctp carregat (i es carregarà sol en cada arrencada)"

# =============================================================================
pas 3 "Docker i Docker Compose"
# =============================================================================
if docker compose version >/dev/null 2>&1; then
    info "ja hi són"
else
    info "instal·lant docker.io i docker-compose-v2 dels repositoris d'Ubuntu"
    if ! apt_inst docker.io docker-compose-v2 2>/dev/null; then
        info "no s'han pogut instal·lar d'Ubuntu: es fa servir l'instal·lador oficial (get.docker.com)"
        curl -fsSL https://get.docker.com -o /tmp/get-docker.sh
        sh /tmp/get-docker.sh >/dev/null
        rm -f /tmp/get-docker.sh
    fi
    systemctl enable --now docker >/dev/null 2>&1 || true
    docker compose version >/dev/null 2>&1 || error "Docker Compose no funciona després d'instal·lar-lo"
fi
info "$(docker --version)"
info "$(docker compose version)"
if [[ "$USUARI" != root ]] && ! grep -qw docker <<<"$(id -nG "$USUARI")"; then
    usermod -aG docker "$USUARI"
    GRUP_DOCKER_NOU=1
    info "$USUARI afegit al grup docker (val a partir del proper inici de sessió)"
fi

# =============================================================================
pas 4 "Descàrrega de docker_open5gs i neteja (només nucli 5G)"
# =============================================================================
install -d -o "$USUARI" -g "$(id -gn "$USUARI")" "$BASE"
if [[ -f "$PROJECTE/$COMPOSE_FILE" ]] && (( ! FORCAR )); then
    info "ja està descarregat a $PROJECTE (per tornar-lo a descarregar: --forcar)"
else
    if [[ -f "$PROJECTE/$COMPOSE_FILE" ]]; then
        compose down --remove-orphans >/dev/null 2>&1 || true
    fi
    rm -rf "$PROJECTE" "$PROJECTE.nou"
    info "clonant $REPO_SUPREETH"
    git clone -q --depth 1 "$REPO_SUPREETH" "$PROJECTE.nou" || error "no s'ha pogut descarregar $REPO_SUPREETH"
    VERSIO="$(git -C "$PROJECTE.nou" log -1 --format='%H (%ci)')"

    # Carpeta de UERANSIM de Supreeth: la fa servir ueransim.sh
    rm -rf "$DIR_UER/supreeth"
    install -d "$DIR_UER"
    cp -a "$PROJECTE.nou/ueransim" "$DIR_UER/supreeth"

    # Fora tot el que no és nucli 5G: 4G (MME, HSS, PCRF, SGW), IMS i VoIP (P/I/S-CSCF,
    # PyHSS, MySQL, DNS, RTPengine, SMSC), ràdios (srsRAN, OAI, UERANSIM), etc.
    n=0
    shopt -s dotglob nullglob
    for f in "$PROJECTE.nou"/*; do
        nom="$(basename "$f")"
        grep -Fxq "$nom" < <(printf '%s\n' "${CONSERVAR[@]}") && continue
        rm -rf "$f"; n=$((n + 1))
    done
    shopt -u dotglob nullglob
    info "esborrats $n fitxers i carpetes que no es fan servir (4G, VoIP/IMS, ràdios, altres desplegaments)"
    echo "docker_open5gs de Supreeth, commit $VERSIO" > "$PROJECTE.nou/VERSIO_SUPREETH.txt"
    mv "$PROJECTE.nou" "$PROJECTE"
    cp -p "$PROJECTE/.env" "$PROJECTE/.env.original"
    cp -p "$PROJECTE/$COMPOSE_FILE" "$PROJECTE/$COMPOSE_FILE.original"
    info "versió: $VERSIO"
fi

# sa-deploy.yaml: fora Grafana i el recol·lector de mètriques (no es fan servir)
treure_servei() {   # treure_servei <fitxer> <servei o volum> : esborra el bloc "  nom:"
    local f="$1" s="$2" tmp
    grep -qE "^  $s:[[:space:]]*$" "$f" || return 1
    tmp="$(mktemp)"
    awk -v s="$s" '
        /^[^ #]/ { salta = 0 }
        /^  [A-Za-z0-9_-]+:[[:space:]]*$/ { salta = ($0 ~ "^  " s ":") }
        !salta { print }
    ' "$f" > "$tmp"
    cat "$tmp" > "$f"; rm -f "$tmp"
}
for s in "${SERVEIS_FORA[@]}" "${VOLUMS_FORA[@]}"; do
    treure_servei "$PROJECTE/$COMPOSE_FILE" "$s" && info "$COMPOSE_FILE: tret '$s'"
done
# Ports cap a la ràdio de la sessió 2 (també els fa servir la gNB simulada):
# N2 = AMF 38412/sctp, N3 = UPF 2152/udp. A l'original estan comentats.
sed -i -z \
    -e 's|    # ports:\n    #   - "2152:2152/udp"|    ports:\n      - "2152:2152/udp"|' \
    -e 's|    # ports:\n    #   - "38412:38412/sctp"|    ports:\n      - "38412:38412/sctp"|' \
    "$PROJECTE/$COMPOSE_FILE"
# Xarxa Docker del nucli amb un nom d'interfície fix (br-5g) en lloc de br-<id>:
# així la captura és sempre  sudo tcpdump -i br-5g ...
if ! grep -q "com.docker.network.bridge.name" "$PROJECTE/$COMPOSE_FILE"; then
    sed -i "s|^    name: docker_open5gs_default\$|    name: docker_open5gs_default\n    driver_opts:\n      com.docker.network.bridge.name: $PONT|" "$PROJECTE/$COMPOSE_FILE"
fi
grep -q "com.docker.network.bridge.name: $PONT" "$PROJECTE/$COMPOSE_FILE" \
    && info "$COMPOSE_FILE: la xarxa del nucli es veurà a la màquina com la interfície $PONT" \
    || avis "no he pogut posar el nom $PONT a la xarxa del nucli"
grep -q '"38412:38412/sctp"' "$PROJECTE/$COMPOSE_FILE" && grep -q '"2152:2152/udp"' "$PROJECTE/$COMPOSE_FILE" \
    && info "$COMPOSE_FILE: ports 38412/sctp (AMF, N2) i 2152/udp (UPF, N3) oberts a la xarxa" \
    || avis "no he trobat on obrir els ports 38412/2152 a $COMPOSE_FILE"

# .env: fora les variables que ja no fa servir cap fitxer conservat (i els seus comentaris).
# Les que encara surten als *_init.sh o als .yaml es queden, encara que siguin de VoIP
# (p. ex. PCSCF_IP): si faltessin, la substitució deixaria buits i el NF no arrencaria.
netejar_env() {
    local env="$PROJECTE/.env" var fora=() tmp
    while IFS= read -r var; do
        grep -rqw --exclude='.env*' --exclude='*.original' --exclude='VERSIO_SUPREETH.txt' \
            -- "$var" "$PROJECTE" || fora+=("$var")
    done < <(sed -n 's/^\([A-Za-z_][A-Za-z0-9_]*\)=.*/\1/p' "$env")
    (( ${#fora[@]} )) || return 0
    tmp="$(mktemp)"
    awk -v llista=" ${fora[*]} " '
        function buida() {
            if (!(teVars && !queden)) for (i = 1; i <= n; i++) print bloc[i]
            n = 0; teVars = 0; queden = 0
        }
        /^[[:space:]]*$/ { buida(); print; next }
        /^[A-Za-z_][A-Za-z0-9_]*=/ {
            v = $0; sub(/=.*/, "", v); teVars = 1
            if (index(llista, " " v " ")) next
            queden = 1
        }
        { bloc[++n] = $0 }
        END { buida() }
    ' "$env" | cat -s > "$tmp"
    cat "$tmp" > "$env"; rm -f "$tmp"
    info ".env: tretes ${#fora[@]} variables que no fa servir cap NF del nucli 5G"
}
netejar_env

# =============================================================================
pas 5 "Configuració del .env (grup $GRUP)"
# =============================================================================
posar_env() {   # posar_env <VARIABLE> <valor>
    if grep -qE "^$1=" "$PROJECTE/.env"; then
        sed -i "s|^$1=.*|$1=$2|" "$PROJECTE/.env"
    else
        echo "$1=$2" >> "$PROJECTE/.env"
    fi
}
posar_env MCC "$MCC"
posar_env MNC "$MNC"
posar_env TAC "$TAC"
posar_env UPF_ADVERTISE_IP "$IP"     # IP on la ràdio ha d'enviar les dades (N3)
posar_env NETWORK_NAME "5GPrivada-G$GRUP"
posar_env COMPOSE_FILE "$COMPOSE_FILE"   # així n'hi ha prou amb "docker compose ps" (sense -f)
grep -E '^(MCC|MNC|TAC|UPF_ADVERTISE_IP|NETWORK_NAME|TEST_NETWORK|UE_IPV4_INTERNET|COMPOSE_FILE)=' \
    "$PROJECTE/.env" | sed 's/^/    /'
chown -R "$USUARI": "$BASE"

# =============================================================================
pas 6 "Imatges Docker"
# =============================================================================
if docker image inspect "$IMATGE_CORE" >/dev/null 2>&1 && (( ! FORCAR )); then
    info "la imatge $IMATGE_CORE ja hi és"
else
    ok=0
    if (( ! COMPILAR )); then
        info "descarregant la imatge ja feta $IMATGE_CORE_GHCR (uns 550 MB)"
        if docker pull -q "$IMATGE_CORE_GHCR" >/dev/null; then
            docker tag "$IMATGE_CORE_GHCR" "$IMATGE_CORE"; ok=1
        else
            avis "no s'ha pogut descarregar feta: es compilarà"
        fi
    fi
    if (( ! ok )); then
        info "compilant $IMATGE_CORE a partir de $PROJECTE/base (20-40 minuts)"
        docker build -t "$IMATGE_CORE" "$PROJECTE/base" || error "la compilació de la imatge ha fallat (mira l'error de sobre)"
    fi
fi
info "descarregant la base de dades (mongo)"
compose pull --quiet mongo || avis "no s'ha pogut descarregar mongo (es tornarà a provar en arrencar)"
docker images --format '    {{.Repository}}:{{.Tag}}  {{.Size}}' | grep -E "^    ($IMATGE_CORE|mongo):" || true

# =============================================================================
pas 7 "Arrencada del nucli i comprovació"
# =============================================================================
# Si UERANSIM està en marxa, va enganxat a la xarxa del nucli: es para abans
if [[ -f "$DIR_UER/ueransim.yaml" ]]; then
    docker compose --project-directory "$DIR_UER" -f "$DIR_UER/ueransim.yaml" down >/dev/null 2>&1 || true
fi
# Una xarxa creada abans sense el nom fix (br-5g) s'ha de tornar a crear
if [[ ! -e "/sys/class/net/$PONT" ]] && docker network inspect docker_open5gs_default >/dev/null 2>&1; then
    compose down --remove-orphans >/dev/null 2>&1 || true
fi
compose up -d --remove-orphans

printf "    esperant que tots els contenidors estiguin en marxa "
falten=()
for _ in $(seq 1 30); do
    falten=()
    for c in "${CONTENIDORS[@]}"; do
        [[ "$(docker inspect -f '{{.State.Running}}' "$c" 2>/dev/null)" == true ]] || falten+=("$c")
    done
    (( ${#falten[@]} == 0 )) && break
    printf "."; sleep 2
done
echo
if (( ${#falten[@]} )); then
    avis "no estan en marxa: ${falten[*]}  (mira: docker logs <nom>)"
else
    info "els ${#CONTENIDORS[@]} contenidors estan en marxa"
fi

printf "    esperant la interfície web (WebUI) "
for _ in $(seq 1 45); do
    curl -fsS -m 3 -o /dev/null "http://127.0.0.1:9999" && { WEBUI_OK=1; break; }
    printf "."; sleep 2
done
echo
[[ "${WEBUI_OK:-0}" == 1 ]] && info "WebUI disponible a http://$IP:9999" \
    || avis "la WebUI encara no respon (pot trigar una mica més): docker logs webui"

sleep 3
if grep -q 'ngap_server.*38412' < <(docker logs amf 2>&1); then
    info "l'AMF escolta la ràdio (NGAP) al port 38412/sctp"
else
    avis "no veig l'AMF escoltant al 38412: docker logs amf"
fi
if docker exec amf grep -qwE 'mcc: MCC|mnc: MNC' /open5gs/install/etc/open5gs/amf.yaml 2>/dev/null; then
    avis "l'AMF té el PLMN sense substituir (MCC/MNC literals): revisa amf/amf_init.sh"
fi
if grep -q 'PFCP associated' < <(docker logs smf 2>&1); then
    info "l'SMF i l'UPF estan associats (PFCP, interfície N4)"
fi

# =============================================================================
pas 8 "UERANSIM i perfil del Wireshark"
# =============================================================================
# Les eines internes (ueransim.sh, captura.sh, alta_abonat.sh) van a $BASE/eines:
# l'alumne treballa amb ordres de docker i tcpdump, no amb aquests scripts.
EINES="$BASE/eines"
install -d "$EINES"
for s in "${SCRIPTS_AUX[@]}"; do
    if [[ -f "$DIR_SCRIPT/$s" && "$DIR_SCRIPT" != "$EINES" ]]; then
        cp -f "$DIR_SCRIPT/$s" "$EINES/$s"
    elif [[ "$DIR_SCRIPT" != "$EINES" || ! -f "$EINES/$s" ]]; then
        curl -fsSL -m 30 "$URL_SCRIPTS/$s" -o "$EINES/$s" || { avis "no s'ha pogut descarregar $s"; continue; }
    fi
    chmod +x "$EINES/$s"
    rm -f "$BASE/$s"                       # versions anteriors, a l'arrel de la carpeta
done
if [[ "$DIR_SCRIPT" != "$BASE" ]]; then
    cp -f "$0" "$BASE/instalar_core.sh" 2>/dev/null && chmod +x "$BASE/instalar_core.sh" || true
fi
UER_OK=0
if [[ -x "$EINES/ueransim.sh" ]]; then
    if SUDO_USER="$USUARI" bash "$EINES/ueransim.sh" prepara 2>&1 | sed 's/^/  /'; then
        [[ -f "$DIR_UER/ueransim.yaml" ]] && docker image inspect docker_ueransim >/dev/null 2>&1 && UER_OK=1
    fi
fi
(( UER_OK )) && info "UERANSIM preparat a $DIR_UER (no s'arrenca fins que l'alumne ho fa)" \
    || avis "UERANSIM no ha quedat preparat: sudo bash $EINES/ueransim.sh prepara"
if [[ -x "$EINES/captura.sh" ]]; then
    SUDO_USER="$USUARI" bash "$EINES/captura.sh" perfil >/dev/null 2>&1 \
        && info "perfil del Wireshark a $BASE/wireshark/perfil_5G" \
        || avis "no s'ha pogut generar el perfil del Wireshark: sudo bash $EINES/captura.sh perfil"
fi
chown -R "$USUARI": "$BASE"

# --- Resum --------------------------------------------------------------------
cat <<RESUM

============================================================
 Nucli 5G instal·lat i en marxa
============================================================
  Grup:              $GRUP
  PLMN:              $MCC$MNC   (MCC $MCC · MNC $MNC)
  TAC:               $TAC
  IP de la màquina:  $IP
  Projecte:          $PROJECTE  ($COMPOSE_FILE)
  WebUI (abonats):   http://$IP:9999   usuari admin · contrasenya 1423

  Nucli (des de $PROJECTE):
    docker compose ps              estat dels contenidors
    docker logs -f amf             registre de l'AMF (també smf, upf...)
    docker compose restart         reiniciar tot el nucli (restart smf: només un NF)

  UERANSIM (des de $DIR_UER):
    docker compose up -d nr_gnb    arrencar la gNB simulada
    docker compose up -d nr_ue     arrencar el mòbil simulat (abans, dona'l d'alta a la WebUI)
    docker compose stop            parar-los

  Captures:  sudo tcpdump -i $PONT -w fitxer.pcap
  Perfil del Wireshark:  $BASE/wireshark/perfil_5G
RESUM
if [[ "${GRUP_DOCKER_NOU:-0}" == 1 ]]; then
    echo
    echo "  IMPORTANT: tanca la sessió i torna a entrar (o executa 'newgrp docker')"
    echo "  per poder fer servir 'docker' sense sudo."
fi
