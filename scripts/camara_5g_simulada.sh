#!/usr/bin/env bash
# camara_5g_simulada.sh — prueba de streaming SIN radio: una gNB y un móvil simulados (UERANSIM)
# en contenedores del core, y una cámara (ffmpeg) que emite por el túnel 5G del móvil simulado
# hasta el servidor de vídeo (streaming5g) que está junto al UPF.
#
#   cámara (ffmpeg) -> móvil simulado (uesimtun0) -> gNB simulada -> UPF -> streaming5g
#
# Se ejecuta en el PC del core (el del UPF local). Requisitos: core en marcha y streaming activado
# en el panel (pestaña Streaming). Todo lo demás (imágenes, abonado de prueba) lo hace el script.
#
# Uso:
#   sudo bash camara_5g_simulada.sh iniciar [srt|tcp|rtsp] [tasa]   (por defecto: srt 3M)
#   sudo bash camara_5g_simulada.sh estado
#   sudo bash camara_5g_simulada.sh logs [gnb|ue|camara]
#   sudo bash camara_5g_simulada.sh parar
#   sudo bash camara_5g_simulada.sh limpiar   (parar y borrar las imágenes descargadas, ~450 MB)
#
# Variables opcionales: CORE_DIR (carpeta de docker_open5gs), DNN (internet), SST (1), SD (vacío),
# CAM5G_DIR (/opt/camara5g), CAM5G_GNB_SUFIJO (61), CAM5G_UE_SUFIJO (62).
set -euo pipefail

IMG_UERANSIM="gradiant/ueransim:3.2.6"
IMG_FFMPEG="jrottenberg/ffmpeg:7.1-alpine"   # ~150 MB (linuxserver/ffmpeg ocupa >1 GB)
MIN_LIBRE_MB=3000                            # no descargar nada con menos espacio libre
DIR="${CAM5G_DIR:-/opt/camara5g}"
DNN="${DNN:-internet}"; SST="${SST:-1}"; SD="${SD:-}"
SUF_GNB="${CAM5G_GNB_SUFIJO:-61}"; SUF_UE="${CAM5G_UE_SUFIJO:-62}"
C_GNB=cam5g_gnb; C_UE=cam5g_ue; C_CAM=cam5g_camara
# Abonado de prueba (valores de prueba conocidos, solo para el laboratorio)
K="465B5CE8B199B49FAA5F0A2EE238A6BC"; OPC="E8ED289DEBA952E4283B54E88E6183CA"
CAMINO="ue5g"

info()  { printf '\033[1;32m==>\033[0m %s\n' "$*"; }
aviso() { printf '\033[1;33m!!\033[0m %s\n' "$*"; }
error() { printf '\033[1;31mERROR:\033[0m %s\n' "$*" >&2; exit 1; }
en_marcha() { [[ "$(docker inspect -f '{{.State.Running}}' "$1" 2>/dev/null)" == true ]]; }

comprobar() {
    command -v docker >/dev/null || error "no hay docker"
    docker info >/dev/null 2>&1 || error "no puedo usar docker (¿sudo?)"
    for c in amf smf upf mongo; do
        en_marcha "$c" || error "el contenedor '$c' no está en marcha. Arranca el core (con el UPF en este PC)."
    done
    en_marcha streaming5g || error "el servidor de vídeo no está en marcha: panel → Streaming → Activar."
    RED=$(docker inspect -f '{{range $k, $v := .NetworkSettings.Networks}}{{$k}} {{end}}' amf | awk '{print $1}')
    [[ -n "$RED" ]] || error "no encuentro la red Docker del core"
    docker inspect -f "{{with index .NetworkSettings.Networks \"$RED\"}}ok{{end}}" upf | grep -q ok \
        || error "el UPF no está en la red del core ($RED): con el UPF en otro PC este script no sirve (la gNB simulada tiene que llegar al UPF)."
    SUBRED=$(docker network inspect -f '{{range .IPAM.Config}}{{.Subnet}} {{end}}' "$RED" | awk '{print $1}')
    [[ "$SUBRED" =~ ^([0-9]+\.[0-9]+\.[0-9]+)\.0/24$ ]] || error "subred inesperada: $SUBRED"
    PRE="${BASH_REMATCH[1]}"
    IP_GNB="$PRE.$SUF_GNB"; IP_UE="$PRE.$SUF_UE"
    IP_AMF=$(docker inspect -f "{{(index .NetworkSettings.Networks \"$RED\").IPAddress}}" amf)
    IP_STR=$(docker inspect -f "{{with index .NetworkSettings.Networks \"$RED\"}}{{.IPAddress}}{{end}}" streaming5g)
    [[ -n "$IP_STR" ]] || error "streaming5g no está en la red del UPF ($RED)"
    # PLMN y TAC del .env del core
    if [[ -z "${CORE_DIR:-}" ]]; then
        CORE_DIR=$(docker inspect -f '{{index .Config.Labels "com.docker.compose.project.working_dir"}}' amf 2>/dev/null || true)
    fi
    [[ -f "$CORE_DIR/.env" ]] || error "no encuentro el .env del core (pon CORE_DIR=carpeta de docker_open5gs)"
    leer() { grep -E "^$1=" "$CORE_DIR/.env" | tail -1 | cut -d= -f2- | tr -d '"'"'"' \r'; }
    MCC=$(leer MCC); MNC=$(leer MNC); TAC=$(leer TAC); TAC="${TAC%%,*}"; TAC="${TAC:-1}"
    [[ "$MCC" =~ ^[0-9]{3}$ && "$MNC" =~ ^[0-9]{2,3}$ && "$TAC" =~ ^[0-9]+$ ]] \
        || error "MCC/MNC/TAC raros en $CORE_DIR/.env: '$MCC' '$MNC' '$TAC'"
    local n=$(( 15 - ${#MCC} - ${#MNC} ))
    IMSI="$MCC$MNC$(printf "%0${n}d" 9901)"
    for ip in "$IP_GNB" "$IP_UE"; do
        local quien
        quien=$(docker network inspect -f '{{range .Containers}}{{.Name}} {{.IPv4Address}}{{"\n"}}{{end}}' "$RED" \
                | awk -v ip="$ip/" 'index($2, ip) == 1 {print $1}')
        [[ -z "$quien" || "$quien" == "$C_GNB" || "$quien" == "$C_UE" ]] \
            || error "la IP $ip ya la usa '$quien' (cambia CAM5G_GNB_SUFIJO / CAM5G_UE_SUFIJO)"
    done
}

alta_abonado() {
    local sd_js=""
    [[ -n "$SD" ]] && { [[ "$SD" =~ ^[0-9A-Fa-f]{6}$ ]] || error "SD: 6 cifras hexadecimales"; sd_js=", sd: '$SD'"; }
    [[ "$DNN" =~ ^[A-Za-z0-9.-]+$ && "$SST" =~ ^[0-9]+$ ]] || error "DNN/SST no válidos"
    # Mismos tipos que la WebUI de Open5GS (enteros int32, sqn int64): si no, Open5GS los ignora.
    local js="
const r = db.subscribers.updateOne({imsi: '$IMSI'}, {\$setOnInsert: {
  imsi: '$IMSI', msisdn: [], imeisv: [], mme_host: [], mme_realm: [], purge_flag: [],
  security: {k: '$K', op: null, opc: '$OPC', amf: '8000', sqn: NumberLong(64)},
  ambr: {downlink: {value: NumberInt(1), unit: NumberInt(3)}, uplink: {value: NumberInt(1), unit: NumberInt(3)}},
  slice: [{sst: NumberInt($SST)$sd_js, default_indicator: true, session: [{
    name: '$DNN', type: NumberInt(3),
    qos: {index: NumberInt(9), arp: {priority_level: NumberInt(8), pre_emption_capability: NumberInt(1), pre_emption_vulnerability: NumberInt(1)}},
    ambr: {downlink: {value: NumberInt(1), unit: NumberInt(3)}, uplink: {value: NumberInt(1), unit: NumberInt(3)}},
    pcc_rule: []}]}],
  access_restriction_data: NumberInt(32), subscriber_status: NumberInt(0), network_access_mode: NumberInt(0),
  subscribed_rau_tau_timer: NumberInt(12), schema_version: NumberInt(1), __v: NumberInt(0)}}, {upsert: true});
print(r.upsertedCount ? 'NUEVO' : 'YA_EXISTIA');"
    local out
    out=$(docker exec mongo mongosh --quiet --norc open5gs --eval "$js" 2>&1) || error "MongoDB: $out"
    case "$out" in
        *NUEVO*) info "abonado de prueba dado de alta: IMSI $IMSI (DNN $DNN, SST $SST${SD:+, SD $SD})" ;;
        *YA_EXISTIA*) info "el abonado $IMSI ya existía (no lo toco; tiene que tener K/OPc de prueba y DNN $DNN)" ;;
        *) error "MongoDB: $out" ;;
    esac
}

configs() {
    mkdir -p "$DIR"
    local sd_y=""; [[ -n "$SD" ]] && sd_y="
    sd: 0x$SD"
    cat > "$DIR/gnb.yaml" <<EOF
mcc: '$MCC'
mnc: '$MNC'
nci: '0x000000990'
idLength: 32
tac: $TAC
linkIp: $IP_GNB
ngapIp: $IP_GNB
gtpIp: $IP_GNB
amfConfigs:
  - address: $IP_AMF
    port: 38412
slices:
  - sst: $SST$sd_y
ignoreStreamIds: true
EOF
    cat > "$DIR/ue.yaml" <<EOF
supi: 'imsi-$IMSI'
mcc: '$MCC'
mnc: '$MNC'
key: '$K'
op: '$OPC'
opType: 'OPC'
amf: '8000'
imei: '356938035643803'
imeiSv: '4370816125816151'
gnbSearchList:
  - $IP_GNB
uacAic: {mps: false, mcs: false}
uacAcc: {normalClass: 0, class11: false, class12: false, class13: false, class14: false, class15: false}
sessions:
  - type: 'IPv4'
    apn: '$DNN'
    slice:
      sst: $SST$( [[ -n "$SD" ]] && printf '\n      sd: 0x%s' "$SD")
    emergency: false
configured-nssai:
  - sst: $SST$sd_y
default-nssai:
  - sst: $SST$sd_y
integrity: {IA1: true, IA2: true, IA3: true}
ciphering: {EA1: true, EA2: true, EA3: true}
integrityMaxRate: {uplink: 'full', downlink: 'full'}
EOF
    # Cámara: la hora real (con ms) sobreimpresa, para medir el retardo de extremo a extremo.
    cat > "$DIR/camara.sh" <<'EOF'
#!/bin/sh
URL=$1; TAXA=${2:-3M}
# OFF lo calcula el PC (hora local); el contenedor va en UTC.
OFF=${OFF:-$(( $(date -d "$(date +%F) 00:00:00" +%s) * -1 ))}
case "$URL" in srt://*) FMT="-f mpegts" ;; *) FMT="-f rtsp -rtsp_transport ${RTSP_TRANSPORT:-udp} -pkt_size 1200" ;; esac
exec ffmpeg -hide_banner -loglevel warning -re -readrate_initial_burst 0 \
  -f lavfi -i testsrc2=size=1280x720:rate=30 \
  -vf "settb=1/1000,setpts='RTCTIME/1000',drawtext=fontfile=/usr/share/fonts/dejavu/DejaVuSans-Bold.ttf:text='%{pts\:hms\:$OFF}':fontsize=72:fontcolor=white:box=1:boxcolor=black@0.7:x=40:y=40" \
  -c:v libx264 -preset veryfast -tune zerolatency -b:v "$TAXA" -maxrate "$TAXA" -bufsize "$TAXA" -g 30 $FMT "$URL"
EOF
}

esperar_log() {   # contenedor, texto, segundos
    local i
    for ((i = 0; i < $3; i++)); do
        docker logs "$1" 2>&1 | grep -q "$2" && return 0
        en_marcha "$1" || return 1
        sleep 1
    done
    return 1
}

parar() {
    docker rm -f "$C_CAM" "$C_UE" "$C_GNB" >/dev/null 2>&1 || true
    info "parado (el abonado de prueba se queda en la base de datos; bórralo desde el panel si quieres)"
}

iniciar() {
    local proto="${1:-srt}" taxa="${2:-3M}"
    [[ "$proto" =~ ^(rtsp|tcp|srt)$ ]] || error "protocolo: srt, tcp o rtsp"
    # RTSP sobre UDP no pasa el NAT del UPF: el UPF cambia el puerto de origen del RTP y el servidor
    # descarta los paquetes (no vienen del puerto anunciado) -> "session timed out" a los 10 s.
    [[ "$proto" == rtsp ]] && aviso "RTSP/UDP no funciona a través del NAT del UPF (se corta a los 10 s); usa srt o tcp"
    [[ "$taxa" =~ ^[0-9]+[kKM]?$ ]] || error "tasa: p. ej. 3M o 1500k"
    comprobar
    info "core: red $RED, AMF $IP_AMF, PLMN $MCC/$MNC, TAC $TAC · vídeo en $IP_STR"
    local falta=0 img raiz libre
    for img in "$IMG_UERANSIM" "$IMG_FFMPEG"; do docker image inspect "$img" >/dev/null 2>&1 || falta=1; done
    raiz=$(docker info -f '{{.DockerRootDir}}' 2>/dev/null || echo /var/lib/docker)
    libre=$(df -Pm "$raiz" | awk 'NR == 2 {print $4}')
    if (( falta && libre < MIN_LIBRE_MB )); then
        error "solo quedan ${libre} MB libres en el disco de Docker ($raiz). Las imágenes ocupan ~450 MB y un disco lleno tumba MongoDB. Libera espacio (docker builder prune, docker image prune) y vuelve a probar."
    fi
    (( libre < MIN_LIBRE_MB )) && aviso "quedan ${libre} MB libres: vigila el disco (MongoDB se cae si se llena)"
    for img in "$IMG_UERANSIM" "$IMG_FFMPEG"; do
        docker image inspect "$img" >/dev/null 2>&1 || { info "descargando $img"; docker pull -q "$img" >/dev/null; }
    done
    alta_abonado
    configs
    docker rm -f "$C_CAM" "$C_UE" "$C_GNB" >/dev/null 2>&1 || true

    info "gNB simulada ($IP_GNB) -> AMF"
    docker run -d --name "$C_GNB" --network "$RED" --ip "$IP_GNB" --label panel5g=camara5g \
        -v "$DIR/gnb.yaml:/gnb.yaml:ro" --entrypoint /usr/local/bin/nr-gnb "$IMG_UERANSIM" -c /gnb.yaml >/dev/null
    esperar_log "$C_GNB" "NG Setup procedure is successful" 20 || {
        docker logs --tail 20 "$C_GNB" 2>&1
        docker logs "$C_GNB" 2>&1 | grep -q "SCTP socket could not be created" \
            && error "el kernel no tiene SCTP cargado: sudo modprobe sctp y vuelve a probar"
        error "la gNB simulada no se ha conectado al AMF (mira arriba; suele ser PLMN/TAC distinto del core)"; }

    info "móvil simulado ($IP_UE) -> registro y sesión de datos (DNN $DNN)"
    docker run -d --name "$C_UE" --network "$RED" --ip "$IP_UE" --label panel5g=camara5g \
        --cap-add NET_ADMIN --device /dev/net/tun \
        -v "$DIR/ue.yaml:/ue.yaml:ro" --entrypoint /usr/local/bin/nr-ue "$IMG_UERANSIM" -c /ue.yaml >/dev/null
    esperar_log "$C_UE" "TUN interface\[uesimtun0" 30 || {
        docker logs --tail 12 "$C_UE" 2>&1
        echo "--- AMF / SMF (últimos errores y avisos) ---"
        docker logs --since 2m amf 2>&1 | grep -E "\] (ERROR|WARNING)|\[(error|warning)\]" | tail -12
        docker logs --since 2m smf 2>&1 | grep -E "\] (ERROR|WARNING)|\[(error|warning)\]" | tail -8
        error "el móvil simulado no tiene sesión de datos (mira arriba: abonado, DNN o slice)"; }
    local ip_movil
    ip_movil=$(docker exec "$C_UE" ip -4 -o addr show uesimtun0 | awk '{print $4}' | cut -d/ -f1)
    info "móvil simulado con IP $ip_movil (dentro del 5G)"

    # Solo el tráfico hacia el servidor de vídeo va por el túnel 5G (el resto, por la red normal).
    docker exec "$C_UE" ip route replace "$IP_STR/32" dev uesimtun0
    if docker exec "$C_UE" ping -c 3 -W 2 "$IP_STR" >/dev/null 2>&1; then
        info "ping por el 5G al servidor de vídeo: OK"
        docker exec "$C_UE" ping -c 5 -i 0.3 "$IP_STR" | tail -1
    else
        aviso "el ping por el 5G al servidor de vídeo no responde (sigo, por si el UPF filtra ICMP)"
    fi

    local url env_tr=()
    case "$proto" in
        rtsp) url="rtsp://$IP_STR:8554/$CAMINO" ;;
        tcp)  url="rtsp://$IP_STR:8554/$CAMINO"; env_tr=(-e RTSP_TRANSPORT=tcp) ;;
        srt)  url="srt://$IP_STR:8890?streamid=publish:$CAMINO" ;;
    esac
    info "cámara simulada: $url a $taxa (por el túnel del móvil)"
    local off=$(( $(date -d "$(date +%F) 00:00:00" +%s) * -1 ))
    docker run -d --name "$C_CAM" --network "container:$C_UE" --label panel5g=camara5g "${env_tr[@]}" -e OFF="$off" \
        -v "$DIR/camara.sh:/camara.sh:ro" --entrypoint sh "$IMG_FFMPEG" /camara.sh "$url" "$taxa" >/dev/null
    sleep 4
    en_marcha "$C_CAM" || { docker logs --tail 20 "$C_CAM" 2>&1; error "la cámara se ha parado (mira arriba)"; }
    info "listo. Panel → Streaming: aparece la cámara '$CAMINO' desde ${ip_movil} o la IP del UPF (NAT). Pulsa Ver."
    echo "    Parar: sudo bash $0 parar · Logs: sudo bash $0 logs camara"
}

estado() {
    for c in "$C_GNB" "$C_UE" "$C_CAM"; do
        printf '%-14s %s\n' "$c" "$(docker inspect -f '{{.State.Status}}' "$c" 2>/dev/null || echo 'no existe')"
    done
    en_marcha "$C_UE" && docker exec "$C_UE" ip -4 -o addr show uesimtun0 2>/dev/null | awk '{print "IP del móvil:  " $4}' || true
}

case "${1:-}" in
    iniciar) shift; iniciar "$@" ;;
    parar)   parar ;;
    limpiar) parar; docker rmi "$IMG_FFMPEG" "$IMG_UERANSIM" 2>/dev/null || true; info "imágenes borradas" ;;
    estado)  estado ;;
    logs)    case "${2:-camara}" in gnb) docker logs --tail 50 "$C_GNB" ;; ue) docker logs --tail 50 "$C_UE" ;;
                 *) docker logs --tail 50 "$C_CAM" ;; esac ;;
    *) sed -n '2,20p' "$0" | sed 's/^# \{0,1\}//'; exit 1 ;;
esac
