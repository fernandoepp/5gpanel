#!/usr/bin/env bash
# =============================================================================
#  Pràctica 1 de xarxes 5G privades - gNB i mòbil 5G simulats (UERANSIM)
# =============================================================================
#  Posa en marxa, a la mateixa màquina del nucli, dos contenidors amb el
#  programa UERANSIM (imatge de herlesupreeth/docker_open5gs):
#     nr_gnb  estació base 5G simulada  -> parla amb l'AMF (N2) i l'UPF (N3)
#     nr_ue   mòbil 5G simulat          -> interfície de dades uesimtun0
#  Tots dos van dins la xarxa Docker del nucli (docker_open5gs_default).
#
#  Ús:
#     sudo ./ueransim.sh prepara      imatge + fitxers de configuració (.env i ueransim.yaml)
#     sudo ./ueransim.sh arrenca      prepara (si cal), arrenca i comprova la connexió
#     sudo ./ueransim.sh atura        para els dos contenidors
#     sudo ./ueransim.sh estat        estat, IP del mòbil i últimes línies del registre
#     sudo ./ueransim.sh registres [gnb|ue]    segueix el registre (Ctrl+C per sortir)
#     sudo ./ueransim.sh terminal     obre una terminal dins del mòbil simulat
#     Opció --forcar (amb prepara/arrenca): torna a generar el .env i la imatge
#
#  Explicat a docs/ueransim.md
# =============================================================================
set -euo pipefail

CONF="/etc/practica5g.conf"
IMATGE_GHCR="ghcr.io/herlesupreeth/docker_ueransim:master"
IMATGE="docker_ueransim"
REPO_SUPREETH="https://github.com/herlesupreeth/docker_open5gs"
# Mòbil simulat: els mateixos valors que alta_abonat.sh dona d'alta per defecte
MSIN_DEFECTE="0000000100"
K_DEFECTE="8baf473f2f8fd09487cccbd7097c6862"
OP_DEFECTE="11111111111111111111111111111111"
AMF_DEFECTE="8000"

ACCIO="${1:-}"; shift || true
FORCAR=0; QUIN="ue"
for a in "$@"; do
    case "$a" in
        --forcar) FORCAR=1 ;;
        gnb|ue)   QUIN="$a" ;;
        *) echo "Opció desconeguda: $a" >&2; exit 1 ;;
    esac
done

info()  { echo "    $*"; }
avis()  { echo "    AVÍS: $*"; }
error() { echo "ERROR: $*" >&2; exit 1; }

ajuda() { sed -n '2,22p' "$0" | sed 's/^# \{0,1\}//'; }
case "$ACCIO" in
    prepara|arrenca|atura|estat|registres|terminal) ;;
    -h|--help|"") ajuda; exit 0 ;;
    *) echo "Acció desconeguda: $ACCIO" >&2; ajuda; exit 1 ;;
esac

docker info >/dev/null 2>&1 || error "no puc parlar amb Docker: executa'l amb sudo"

USUARI="${SUDO_USER:-root}"
BASE="$(getent passwd "$USUARI" | cut -d: -f6)/practica5g"
[[ -f "$CONF" ]] && BASE="$(sed -n 's/^BASE=//p' "$CONF")"
PROJECTE="$BASE/docker_open5gs"
DIR="$BASE/ueransim"
ENV="$DIR/.env"
YML="$DIR/ueransim.yaml"

uer() { docker compose --project-directory "$DIR" -f "$YML" "$@"; }
val() { sed -n "s/^$1=//p" "${2:-$ENV}" 2>/dev/null | tail -1 | tr -d "\"'\r" | sed 's/[[:space:]]*#.*//; s/[[:space:]]*$//'; }
ip_cont() { docker inspect -f '{{range .NetworkSettings.Networks}}{{.IPAddress}} {{end}}' "$1" 2>/dev/null | awk '{print $1}'; }
en_marxa() { [[ "$(docker inspect -f '{{.State.Running}}' "$1" 2>/dev/null)" == true ]]; }
ip_mobil() { docker exec nr_ue ip -4 -o addr show dev uesimtun0 2>/dev/null | awk '{print $4}' | cut -d/ -f1; }

# --- prepara -----------------------------------------------------------------
plantilles() {
    if [[ -f "$DIR/supreeth/ueransim-gnb_init.sh" ]] && (( ! FORCAR )); then return 0; fi
    local tmp; tmp="$(mktemp -d)"
    info "descarregant els fitxers de UERANSIM de $REPO_SUPREETH"
    git clone -q --depth 1 "$REPO_SUPREETH" "$tmp/d" || { rm -rf "$tmp"; error "no s'ha pogut descarregar"; }
    rm -rf "$DIR/supreeth"; install -d "$DIR"
    cp -a "$tmp/d/ueransim" "$DIR/supreeth"
    rm -rf "$tmp"
}

imatge() {
    if docker image inspect "$IMATGE" >/dev/null 2>&1 && (( ! FORCAR )); then
        info "imatge $IMATGE: ja hi és"; return 0
    fi
    local base
    info "descarregant la imatge ja feta $IMATGE_GHCR (uns 100 MB)"
    if docker pull -q "$IMATGE_GHCR" >/dev/null; then
        base="$IMATGE_GHCR"
    else
        info "no es pot descarregar: es compila amb el Dockerfile de Supreeth (10-20 minuts)"
        docker build -t "$IMATGE:supreeth" "$DIR/supreeth" || error "la compilació ha fallat"
        base="$IMATGE:supreeth"
    fi
    # La imatge de Supreeth porta ping però no iperf3 ni traceroute: s'hi afegeixen
    info "afegint iperf3, traceroute, tcpdump i curl a la imatge (proves de xarxa)"
    if ! printf '%s\n' "FROM $base" \
        "RUN apt-get update && DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends iperf3 traceroute tcpdump iputils-ping curl ca-certificates && rm -rf /var/lib/apt/lists/*" \
        | docker build -q -t "$IMATGE" - >/dev/null; then
        avis "no s'han pogut afegir les eines: es fa servir la imatge tal qual (sense iperf3)"
        docker tag "$base" "$IMATGE"
    fi
}

escriure_env() {
    [[ -f "$PROJECTE/.env" ]] || error "no trobo el nucli a $PROJECTE (executa abans instalar_core.sh)"
    en_marxa amf || error "l'AMF no està en marxa: arrenca el nucli (cd $PROJECTE && docker compose -f sa-deploy.yaml up -d)"
    local mcc mnc tac amf upf adv pre xarxa
    mcc="$(val MCC "$PROJECTE/.env")"; mnc="$(val MNC "$PROJECTE/.env")"
    tac="$(val TAC "$PROJECTE/.env")"; tac="${tac%%,*}"
    amf="$(ip_cont amf)"; upf="$(ip_cont upf)"
    adv="$(val UPF_ADVERTISE_IP "$PROJECTE/.env")"
    pre="$(val TEST_NETWORK "$PROJECTE/.env")"; pre="${pre%/*}"; pre="${pre%.*}"; pre="${pre:-172.22.0}"
    xarxa="$(docker inspect -f '{{range $k, $v := .NetworkSettings.Networks}}{{$k}} {{end}}' amf | awk '{print $1}')"

    if [[ -f "$ENV" ]] && (( ! FORCAR )); then
        info "es conserva $ENV (els teus canvis); per tornar-lo a generar: --forcar"
        [[ "$(val MCC)$(val MNC)" == "$mcc$mnc" ]] \
            || avis "el .env de UERANSIM té el PLMN $(val MCC)$(val MNC) i el nucli $mcc$mnc"
    else
        [[ -f "$ENV" ]] && cp -p "$ENV" "$ENV.anterior"
        cat > "$ENV" <<ENV
# UERANSIM: gNB i mòbil 5G simulats. Generat per ueransim.sh el $(date '+%F %T').
# Pots canviar valors; per aplicar-los:  docker compose up -d --force-recreate
# El PLMN, el TAC i les claus han de coincidir amb el nucli i amb l'abonat donat d'alta.

# PLMN (MCC + MNC) i TAC: els mateixos que el nucli (fitxer .env del nucli)
MCC=$mcc
MNC=$mnc
TAC=$tac

# AMF del nucli (interfície N2, port 38412/sctp)
AMF_IP=$amf

# IP de la gNB simulada i del mòbil simulat dins la xarxa Docker del nucli
NR_GNB_IP=$pre.23
NR_UE_IP=$pre.24

# Mòbil simulat = abonat del nucli (s'ha de donar d'alta a la WebUI, tipus OP). Clau K i OP:
# UERANSIM calcula l'OPc a partir de K i OP. DNN "internet" i slice SST 1.
UE1_IMSI=$mcc$mnc$MSIN_DEFECTE
UE1_KI=$K_DEFECTE
UE1_OP=$OP_DEFECTE
UE1_AMF=$AMF_DEFECTE
UE1_IMEI=356938035643803
UE1_IMEISV=4370816125816151

# Dades (GTP-U, 2152/udp). El nucli anuncia l'UPF a la IP de la màquina (UPF_ADVERTISE_IP),
# que és la que necessita una ràdio real. Des de dins de Docker, anar a la IP de la màquina
# i tornar a entrar pel port publicat no sempre funciona: la gNB simulada envia aquest
# trànsit directament a la IP interna de l'UPF (UPF_IP). Buida UPF_IP per desactivar-ho.
UPF_ADVERTISE_IP=$adv
UPF_IP=$upf

# Xarxa Docker del nucli (la fa servir ueransim.yaml)
XARXA_NUCLI=$xarxa

# Fitxer de docker compose d'aquesta carpeta: així n'hi ha prou amb
#   docker compose up -d nr_gnb   ·   docker compose up -d nr_ue   ·   docker compose stop
COMPOSE_FILE=ueransim.yaml
ENV
        info "generat $ENV"
    fi
    grep -q '^COMPOSE_FILE=' "$ENV" || printf '\n# Fitxer de docker compose d'"'"'aquesta carpeta\nCOMPOSE_FILE=ueransim.yaml\n' >> "$ENV"
}

escriure_yml() {
    cat > "$YML" <<'YML'
# UERANSIM: gNB (nr_gnb) i mòbil (nr_ue) 5G simulats. Generat per ueransim.sh.
# Els valors surten de .env (mateixa carpeta). Fitxers de Supreeth a ./supreeth
#   arrencar:   docker compose -f ueransim.yaml up -d
#   parar:      docker compose -f ueransim.yaml down
#   registre:   docker logs -f nr_gnb   ·   docker logs -f nr_ue
#   terminal:   docker exec -it nr_ue bash   (interfície del mòbil: uesimtun0)
name: ueransim
services:
  nr_gnb:
    image: docker_ueransim
    container_name: nr_gnb
    stdin_open: true
    tty: true
    volumes:
      - ./supreeth:/mnt/ueransim
      - /etc/localtime:/etc/localtime:ro
    env_file:
      - .env
    environment:
      - COMPONENT_NAME=ueransim-gnb
    cap_add:
      - NET_ADMIN
    privileged: true
    # Abans d'arrencar la gNB: les dades cap a UPF_ADVERTISE_IP:2152 es desvien a l'UPF interna
    entrypoint:
      - /bin/bash
      - -c
      - 'if [ -n "$$UPF_IP" ] && [ -n "$$UPF_ADVERTISE_IP" ] && [ "$$UPF_IP" != "$$UPF_ADVERTISE_IP" ]; then iptables -t nat -A OUTPUT -d "$$UPF_ADVERTISE_IP" -p udp --dport 2152 -j DNAT --to-destination "$$UPF_IP:2152" && echo "dades a $$UPF_ADVERTISE_IP:2152 -> UPF $$UPF_IP"; fi; exec /ueransim_image_init.sh'
    networks:
      default:
        ipv4_address: ${NR_GNB_IP}
  nr_ue:
    image: docker_ueransim
    container_name: nr_ue
    depends_on:
      - nr_gnb
    stdin_open: true
    tty: true
    volumes:
      - ./supreeth:/mnt/ueransim
      - /etc/localtime:/etc/localtime:ro
    env_file:
      - .env
    environment:
      - COMPONENT_NAME=ueransim-ue
    cap_add:
      - NET_ADMIN
    privileged: true
    networks:
      default:
        ipv4_address: ${NR_UE_IP}
networks:
  default:
    external: true
    name: ${XARXA_NUCLI}
YML
    info "generat $YML"
}

prepara() {
    echo "==> Preparant UERANSIM a $DIR"
    install -d "$DIR"
    plantilles
    escriure_env
    escriure_yml
    imatge
    chown -R "$USUARI": "$DIR"
}

abonat_existeix() {
    local imsi; imsi="$(val UE1_IMSI)"
    [[ "$(docker exec mongo mongosh --quiet --norc open5gs --eval "print(db.subscribers.countDocuments({imsi: '$imsi'}))" 2>/dev/null | tail -1)" == 1 ]]
}

arrenca() {
    if [[ ! -f "$YML" || ! -f "$ENV" ]] || ! docker image inspect "$IMATGE" >/dev/null 2>&1 || (( FORCAR )); then
        prepara
    fi
    echo "==> Arrencant UERANSIM"
    abonat_existeix || avis "l'abonat $(val UE1_IMSI) no està donat d'alta al nucli: el mòbil no es podrà registrar (dona'l d'alta a la WebUI)"
    modprobe sctp 2>/dev/null || true
    uer up -d --force-recreate --remove-orphans

    local t=0 ok=0
    printf "    esperant que la gNB simulada es connecti a l'AMF (NG Setup) "
    while (( t < 40 )); do
        grep -q 'NG Setup procedure is successful' < <(docker logs nr_gnb 2>&1) && { ok=1; break; }
        printf "."; sleep 2; t=$((t + 2))
    done
    echo
    if (( ! ok )); then
        avis "la gNB simulada no s'ha connectat a l'AMF. Últimes línies de docker logs nr_gnb:"
        docker logs --tail 12 nr_gnb 2>&1 | sed 's/^/      /'
        info "sol ser el PLMN/TAC diferent del nucli o la IP de l'AMF (.env de UERANSIM)"
        exit 1
    fi
    info "NG Setup correcte: gNB simulada connectada a l'AMF $(val AMF_IP)"

    t=0; ok=0
    printf "    esperant que el mòbil simulat es registri i obri la sessió de dades "
    while (( t < 40 )); do
        grep -q 'TUN interface\[' < <(docker logs nr_ue 2>&1) && { ok=1; break; }
        printf "."; sleep 2; t=$((t + 2))
    done
    echo
    if (( ! ok )); then
        avis "el mòbil simulat no té sessió de dades. Últimes línies de docker logs nr_ue:"
        docker logs --tail 12 nr_ue 2>&1 | sed 's/^/      /'
        info "sol ser l'abonat (IMSI, K o OP diferents): mira també docker logs amf"
        exit 1
    fi
    local ip; ip="$(ip_mobil)"
    info "mòbil registrat: interfície uesimtun0, IP ${ip:-?}"
    resum "$ip"
}

resum() {
    local ip="${1:-<IP del mòbil>}" gw
    gw="$(val UE_IPV4_INTERNET "$PROJECTE/.env")"; gw="${gw%/*}"; gw="${gw%.*}.1"
    [[ "$gw" == .1 ]] && gw="192.168.100.1"
    cat <<TXT

  Proves des del mòbil simulat (la IP pot canviar si es torna a registrar):
    docker exec -it nr_ue bash                         terminal dins del mòbil
    docker exec nr_ue ping -I uesimtun0 -c 4 $gw       ping a l'UPF (porta d'enllaç dels mòbils)
    docker exec nr_ue ping -I uesimtun0 -c 4 8.8.8.8   ping a Internet a través del nucli
    docker exec -d upf iperf3 -s                       servidor iperf3 a l'UPF
    docker exec nr_ue iperf3 -c $gw -B $ip       iperf3 mòbil -> UPF (-R: UPF -> mòbil)
  Des de l'UPF cap al mòbil:
    docker exec upf ping -c 4 $ip
TXT
}

case "$ACCIO" in
    prepara) prepara ;;
    arrenca) arrenca ;;
    atura)
        [[ -f "$YML" ]] || error "UERANSIM no està preparat ($YML no existeix)"
        uer down --remove-orphans; info "UERANSIM aturat" ;;
    estat)
        for c in nr_gnb nr_ue; do
            if en_marxa "$c"; then info "$c: en marxa ($(ip_cont "$c"))"; else info "$c: aturat"; fi
        done
        if en_marxa nr_ue; then
            ip="$(ip_mobil)"
            info "IP del mòbil (uesimtun0): ${ip:-cap: no té sessió de dades}"
            echo "    --- últimes línies de nr_ue ---"
            docker logs --tail 6 nr_ue 2>&1 | sed 's/^/    /'
        fi ;;
    registres)
        docker logs -f "nr_$QUIN" ;;
    terminal)
        en_marxa nr_ue || error "el mòbil simulat no està en marxa (sudo ./ueransim.sh arrenca)"
        echo "Dins del mòbil simulat. La interfície de dades és uesimtun0. Per sortir: exit"
        exec docker exec -it nr_ue bash ;;
esac
