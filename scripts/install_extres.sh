#!/usr/bin/env bash
# Instal·la els extres de telefonia sobre un core que ja funciona. Es pot executar quan es vulgui
# i només instal·la el que falta (també des de core5g.sh > Core > Instalar extras).
#
#   sudo bash scripts/install_extres.sh estat
#   sudo bash scripts/install_extres.sh sms|centralita|troncal|apk|tot [--forcar]
#
#   sms         comprova el SMSC de Kamailio (ve amb la telefonia VoIP)
#   centralita  Asterisk amb AMR i veu sintètica: compila l'ibcf de docker_open5gs (30-60 min el primer cop)
#   troncal     la mateixa centralita: el proveïdor i la contrasenya es posen després al panell
#   apk         baixa l'APK de SOM5G; el servidor i el QR s'activen al panell
#
# No recrea cap contenidor del core ni toca la base de dades.
set -euo pipefail
QUE=${1:-estat}; FORCAR=0; [[ ${2:-} == --forcar ]] && FORCAR=1
SRC=$(cd "$(dirname "$0")/.." && pwd)
CFG=/etc/agent5g/agent5g.json; OPT=/opt/agent5g/centralita; DADES=/var/lib/agent5g/telefonia
[[ $QUE =~ ^(estat|sms|centralita|troncal|apk|tot)$ ]] || { sed -n '2,13p' "$0"; exit 2; }
[[ $EUID -eq 0 ]] || { echo "Ejecútalo con sudo"; exit 1; }
[[ -f $CFG ]] || { echo "Falta el agente del core: instálalo antes (core5g.sh > Core, con panel5g)"; exit 1; }
camp() { python3 -c 'import json,sys; print(json.load(open(sys.argv[1])).get(sys.argv[2]) or "")' "$CFG" "$1"; }
[[ $(camp role) == core ]] || { echo "Estos extras solo van en el PC del core"; exit 1; }
PROJ=$(camp project_dir)
info() { echo "    $*"; }
var() { sed -n "s/^$1=//p" "$PROJ/.env" | tail -1 | tr -d "\"'\r"; }
viu() { [[ $(docker inspect -f '{{.State.Running}}' "$1" 2>/dev/null) == true ]]; }

fes_sms() {
  if viu smsc; then info "SMS: listo (contenedor smsc en marcha)"
  else info "SMS: falta la telefonía. Actívala en el panel: Abonados y VoIP > Servicio de telefonía"; fi
}

fes_centralita() {
  if viu centralita && [[ -f $OPT/.env ]] && (( ! FORCAR )); then info "centralita: ya instalada y en marcha"; return; fi
  [[ -d $PROJ/ibcf ]] || { info "centralita: falta $PROJ/ibcf (hace falta un docker_open5gs reciente)"; return 1; }
  viu pcscf || { info "centralita: antes activa la telefonía en el panel (Abonados y VoIP)"; return 1; }
  if (( FORCAR )) || ! docker image inspect centralita >/dev/null 2>&1 \
     || [[ $(docker image inspect -f '{{index .Config.Labels "agent5g.recepta"}}' centralita 2>/dev/null) != 1 ]]; then
    local lliure nova=0; lliure=$(df --output=avail -BG "$(docker info -f '{{.DockerRootDir}}')" | tail -1 | tr -dc 0-9)
    if docker image inspect docker_ibcf >/dev/null 2>&1; then docker tag docker_ibcf centralita_obra
    else
      (( lliure >= 12 )) || { info "centralita: hacen falta 12 GB libres para compilar y hay $lliure"; return 1; }
      local t; t=$(mktemp -d); cp -r "$PROJ/ibcf/." "$t/"
      # les proves internes i el còdec EVS no compilen amb les fonts actuals
      sed -i -e '/^MENUSELECT_CODECS=/s/$/ codec_evs /' \
             -e '/^MENUSELECT_TESTS=/s/$/ test_performance test_codec_translations /' "$t/menuselect.makeopts"
      info "centralita: compilando Asterisk (30-60 min; registro en $DADES/compilacio.log)"
      install -d -m 700 "$DADES"
      nice -n 19 docker build -t centralita_obra "$t" > "$DADES/compilacio.log" 2>&1 \
        || { rm -rf "$t"; info "centralita: la compilación ha fallado: $DADES/compilacio.log"; return 1; }
      rm -rf "$t"; nova=1
    fi
    docker build -q --label agent5g.recepta=1 -t centralita "$SRC/centralita" >/dev/null
    docker rmi centralita_obra >/dev/null 2>&1 || true        # 5 GB de codi font i compilador
    (( ! nova )) || docker builder prune -f --filter until=10m >/dev/null 2>&1 || true
  fi
  local clau ip lan xarxa dns upf pre
  clau=$(sed -n 's/^CLAVE_PC=//p' "$OPT/.env" 2>/dev/null || true)
  # centralita muntada a mà abans d'aquest script: es conserva la contrasenya del telèfon del PC
  [[ -n $clau ]] || clau=$(docker inspect -f '{{range .Config.Env}}{{println .}}{{end}}' centralita 2>/dev/null | sed -n 's/^CLAVE_PC=//p' || true)
  [[ $clau =~ ^[0-9a-f]{32}$ ]] || clau=$(openssl rand -hex 16)
  ip=$(cat /etc/agent5g/core_ip 2>/dev/null || true)
  ip -4 -o addr | grep -qF " $ip/" || ip=$(ip -4 route get 1.1.1.1 | sed -n 's/.* src \([0-9.]*\).*/\1/p')
  lan=$(ip -4 route show scope link | awk -v i="$ip" '$0 ~ "src "i"( |$)" {print $1; exit}')
  xarxa=$(docker inspect -f '{{range $k, $v := .NetworkSettings.Networks}}{{println $k}}{{end}}' pcscf | head -1)
  pre=$(var PCSCF_IP); pre=${pre%.*}
  install -d -m 755 "$OPT"; install -d -m 700 "$DADES" "$DADES/avisos" "$DADES/conf"
  cp -r "$SRC/centralita/." "$OPT/"; chmod 755 "$OPT"/eines/*.sh "$OPT"/eines/telefono_pc/telefono.sh
  ( umask 077
    { for v in MCC MNC UE_IPV4_IMS UPF_IP ICSCF_IP SCSCF_IP PCSCF_IP DNS_IP; do echo "$v=$(var $v)"; done
      echo "XARXA=$(docker network inspect -f '{{(index .IPAM.Config 0).Subnet}}' "$xarxa")"
      echo "XARXA_DOCKER=$xarxa"; echo "CENTRALITA_IP=${CENTRALITA_IP:-$pre.140}"
      echo "IP_LAN=$ip"; echo "LAN=${lan:-$ip/32}"; echo "CLAVE_PC=$clau"; } > "$OPT/.env" )
  docker rm -f centralita >/dev/null 2>&1 || true
  ( cd "$OPT" && docker compose up -d >/dev/null 2>&1 ) || { info "centralita: no arranca (cd $OPT && sudo docker compose up)"; return 1; }
  sleep 6
  if viu centralita && ! docker logs centralita 2>&1 | grep -q 'sense ruta'; then info "centralita: en marcha (número 1000; teléfono de PC: 2000, clave en $OPT/.env)"
  else info "centralita: AVISO, revisa docker logs centralita"; fi
}

fes_troncal() {
  fes_centralita || return 1
  info "troncal SIP: desactivada. Proveedor, usuario y contraseña: en el panel, Telefonía > Números reales"
}

fes_apk() {
  install -d -m 700 "$DADES"
  if [[ -s $DADES/som5g.apk ]] && (( ! FORCAR )); then info "APK: ya descargado (en el panel se puede actualizar)"; return; fi
  if curl -fsSL -m 300 -o "$DADES/som5g.apk.nou" https://github.com/fernandoepp/5gpanel/releases/download/som5g-latest/som5g.apk \
     && [[ $(head -c 2 "$DADES/som5g.apk.nou") == PK ]]; then
    mv "$DADES/som5g.apk.nou" "$DADES/som5g.apk"
    info "APK: descargado. Activa el servidor y el QR en el panel: Telefonía > Aplicación móvil"
  else rm -f "$DADES/som5g.apk.nou"; info "APK: no se ha podido descargar"; return 1; fi
}

fes_estat() {
  viu smsc && info "SMS         [sí]" || info "SMS         [no]"
  viu centralita && info "Centralita  [sí]" || info "Centralita  [no]"
  grep -q '^type=registration' "$DADES/conf/pjsip_troncal.conf" 2>/dev/null && info "Troncal SIP [sí]" || info "Troncal SIP [no]"
  [[ -s $DADES/som5g.apk ]] && info "APK SOM5G   [sí]" || info "APK SOM5G   [no]"
  grep -q "'/telefonia'" /opt/agent5g/agent5g.py || info "AVISO: el agente es antiguo. Actualízalo: sudo agent5g > Actualizar desde GitHub"
}

rc=0
case $QUE in
  tot) fes_sms; fes_centralita || rc=1; fes_apk || rc=1 ;;
  *)   "fes_$QUE" || rc=$? ;;
esac
exit $rc
