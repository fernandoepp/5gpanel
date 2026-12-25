#!/usr/bin/env bash
# =============================================================================
#  Pràctica 1 de xarxes 5G privades - Alta d'un abonat al nucli 5G
# =============================================================================
#  Dona d'alta un abonat (una targeta SIM, real o simulada) a la base de dades
#  del nucli (MongoDB), igual que ho faria la WebUI. Per defecte, el mòbil
#  simulat de UERANSIM del grup: IMSI 001 0X 0000000100.
#
#  Ús:
#     sudo ./alta_abonat.sh                        alta del mòbil simulat del grup
#     sudo ./alta_abonat.sh --imsi 001030000000001 --k <32 hex> --opc <32 hex>
#     sudo ./alta_abonat.sh --llista               llista els abonats
#     sudo ./alta_abonat.sh --esborra <IMSI>       esborra un abonat
#     ./alta_abonat.sh --help
#
#  Explicat a docs/alta_abonat.md
# =============================================================================
set -euo pipefail

CONF="/etc/practica5g.conf"
# Mòbil simulat per defecte (claus de prova del projecte de Supreeth, NOMÉS per al laboratori)
MSIN_DEFECTE="0000000100"
K_DEFECTE="8baf473f2f8fd09487cccbd7097c6862"
OP_DEFECTE="11111111111111111111111111111111"
AMF_DEFECTE="8000"

IMSI=""; K=""; OP=""; OPC=""; AMFV=""; DNN="internet"; SST=1; SUBSTITUIR=0; ACCIO=alta; ESBORRAR=""

ajuda() {
    sed -n '2,18p' "$0" | sed 's/^# \{0,1\}//'
    cat <<'TXT'
Opcions:
  --imsi N        IMSI de 15 xifres (per defecte: MCC + MNC del grup + 0000000100)
  --k HEX         clau K de la targeta (32 xifres hexadecimals)
  --op HEX        clau OP de l'operador (32 hex)       } una de les dues;
  --opc HEX       clau OPc de la targeta (32 hex)      } per defecte, l'OP de prova
  --amf HEX       camp AMF d'autenticació (4 hex, per defecte 8000)
  --dnn NOM       nom de la xarxa de dades (DNN/APN, per defecte internet)
  --sst N         tipus de slice (per defecte 1, eMBB)
  --substitueix   si l'abonat ja existeix, l'esborra i el torna a crear
  --llista        mostra els abonats donats d'alta
  --esborra IMSI  esborra aquest abonat
TXT
}

while (( $# )); do
    case "$1" in
        --imsi) IMSI="${2:-}"; shift ;;
        --k)    K="${2:-}"; shift ;;
        --op)   OP="${2:-}"; shift ;;
        --opc)  OPC="${2:-}"; shift ;;
        --amf)  AMFV="${2:-}"; shift ;;
        --dnn)  DNN="${2:-}"; shift ;;
        --sst)  SST="${2:-}"; shift ;;
        --substitueix) SUBSTITUIR=1 ;;
        --llista)  ACCIO=llista ;;
        --esborra) ACCIO=esborra; ESBORRAR="${2:-}"; shift ;;
        -h|--help) ajuda; exit 0 ;;
        *) echo "Opció desconeguda: $1 (mira --help)" >&2; exit 1 ;;
    esac
    shift
done

info()  { echo "    $*"; }
error() { echo "ERROR: $*" >&2; exit 1; }

docker info >/dev/null 2>&1 || error "no puc parlar amb Docker: executa'l amb sudo"
[[ "$(docker inspect -f '{{.State.Running}}' mongo 2>/dev/null)" == true ]] \
    || error "el contenidor mongo (base de dades del nucli) no està en marxa. Arrenca el nucli primer"

mongo() { docker exec -i mongo mongosh --quiet --norc open5gs --eval "$1"; }

if [[ "$ACCIO" == llista ]]; then
    echo "Abonats donats d'alta al nucli:"
    mongo '
        const l = db.subscribers.find({}, {imsi: 1, security: 1, slice: 1}).sort({imsi: 1}).toArray();
        if (!l.length) print("    (cap)");
        l.forEach(a => {
            const s = a.slice && a.slice[0] ? a.slice[0] : {};
            const dnn = s.session ? s.session.map(x => x.name).join(",") : "-";
            const tipus = a.security.opc ? "OPc " + a.security.opc : "OP " + a.security.op;
            print("    IMSI " + a.imsi + " · K " + a.security.k + " · " + tipus +
                  " · SST " + s.sst + " · DNN " + dnn);
        });'
    exit 0
fi

if [[ "$ACCIO" == esborra ]]; then
    [[ "$ESBORRAR" =~ ^[0-9]{6,15}$ ]] || error "--esborra necessita un IMSI"
    r="$(mongo "print(db.subscribers.deleteOne({imsi: '$ESBORRAR'}).deletedCount)" | tail -1)"
    [[ "$r" == 1 ]] && info "abonat $ESBORRAR esborrat" || info "no hi havia cap abonat amb IMSI $ESBORRAR"
    exit 0
fi

# --- Valors per defecte a partir del grup (fitxer de instalar_core.sh) --------
MCC="001"; MNC="01"
if [[ -f "$CONF" ]]; then
    MCC="$(sed -n 's/^MCC=//p' "$CONF")"; MNC="$(sed -n 's/^MNC=//p' "$CONF")"
fi
IMSI="${IMSI:-$MCC$MNC$MSIN_DEFECTE}"
K="${K:-$K_DEFECTE}"
AMFV="${AMFV:-$AMF_DEFECTE}"
if [[ -n "$OP" && -n "$OPC" ]]; then error "posa --op o --opc, no les dues"; fi
if [[ -z "$OP" && -z "$OPC" ]]; then OP="$OP_DEFECTE"; fi

[[ "$IMSI" =~ ^[0-9]{15}$ ]]       || error "l'IMSI ha de tenir 15 xifres (MCC 3 + MNC 2 + MSIN 10): '$IMSI'"
[[ "$K" =~ ^[0-9A-Fa-f]{32}$ ]]     || error "la K ha de tenir 32 xifres hexadecimals"
[[ -z "$OP"  || "$OP"  =~ ^[0-9A-Fa-f]{32}$ ]] || error "l'OP ha de tenir 32 xifres hexadecimals"
[[ -z "$OPC" || "$OPC" =~ ^[0-9A-Fa-f]{32}$ ]] || error "l'OPc ha de tenir 32 xifres hexadecimals"
[[ "$AMFV" =~ ^[0-9A-Fa-f]{4}$ ]]   || error "el camp AMF ha de tenir 4 xifres hexadecimals"
[[ "$DNN" =~ ^[A-Za-z0-9.-]{1,32}$ ]] || error "DNN no vàlid"
[[ "$SST" =~ ^[0-9]{1,3}$ ]]        || error "SST no vàlid"
if [[ "${IMSI:0:5}" != "$MCC$MNC" ]]; then
    echo "    AVÍS: l'IMSI comença per ${IMSI:0:5} i el PLMN del nucli és $MCC$MNC."
    echo "          El nucli l'acceptarà, però el mòbil no trobarà la seva xarxa (home)."
fi

if [[ -n "$OPC" ]]; then
    SEGURETAT="k: '${K,,}', op: null, opc: '${OPC,,}'"; TIPUS="OPc"
else
    SEGURETAT="k: '${K,,}', op: '${OP,,}', opc: null"; TIPUS="OP"
fi

# Mateix document (i mateixos tipus de número) que crea la WebUI d'Open5GS: si un camp
# no és del tipus que espera (enter de 32 bits, SQN de 64), Open5GS no el llegeix.
r="$(mongo "
const imsi = '$IMSI';
let accio = 'ALTA';
if (db.subscribers.findOne({imsi: imsi})) {
  if ($SUBSTITUIR) { db.subscribers.deleteOne({imsi: imsi}); accio = 'SUBSTITUIT'; }
  else { accio = 'EXISTEIX'; }
}
if (accio !== 'EXISTEIX') {
  const ambr = {downlink: {value: NumberInt(1), unit: NumberInt(3)}, uplink: {value: NumberInt(1), unit: NumberInt(3)}};
  db.subscribers.insertOne({
    schema_version: NumberInt(1), imsi: imsi, msisdn: [], imeisv: [], mme_host: [], mme_realm: [], purge_flag: [],
    security: {$SEGURETAT, amf: '${AMFV^^}', sqn: NumberLong(64)},
    ambr: ambr,
    slice: [{sst: NumberInt($SST), default_indicator: true, _id: new ObjectId(), session: [{
      name: '$DNN', type: NumberInt(1),
      qos: {index: NumberInt(9), arp: {priority_level: NumberInt(8), pre_emption_capability: NumberInt(1), pre_emption_vulnerability: NumberInt(1)}},
      ambr: ambr, pcc_rule: [], _id: new ObjectId()}]}],
    access_restriction_data: NumberInt(32), subscriber_status: NumberInt(0), operator_determined_barring: NumberInt(0),
    network_access_mode: NumberInt(0), subscribed_rau_tau_timer: NumberInt(12), __v: NumberInt(0)});
}
print(accio);" 2>&1 | tail -1)"

case "$r" in
    ALTA|SUBSTITUIT)
        [[ "$r" == ALTA ]] && echo "Abonat donat d'alta:" || echo "Abonat substituït:"
        info "IMSI $IMSI"
        info "K    ${K,,}"
        info "$TIPUS  $(tr "A-F" "a-f" <<<"${OPC:-$OP}")"
        info "AMF  ${AMFV^^} · slice SST $SST · DNN $DNN · 1 Gbps amunt i avall"
        info "Comprova'l a la WebUI: http://<IP de la màquina>:9999 (admin / 1423)" ;;
    EXISTEIX)
        echo "L'abonat $IMSI ja existia: no s'ha tocat."
        info "Ha de tenir la mateixa K i OP/OPc que la targeta. Per tornar-lo a crear: --substitueix" ;;
    *)  error "no s'ha pogut donar d'alta: $r" ;;
esac
