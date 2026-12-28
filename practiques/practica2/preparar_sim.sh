#!/usr/bin/env bash
# =============================================================================
#  Pràctica 2 de xarxes 5G privades - Preparar la màquina virtual per a la SIM
# =============================================================================
#  Deixa la màquina virtual del nucli a punt per programar la targeta SIM amb
#  pySim (projecte d'Osmocom) a través d'un lector de targetes USB.
#
#  Ús:
#     sudo bash preparar_sim.sh
#
#  Què fa, pas a pas (explicat a docs/preparar_sim.md):
#     1. Comprova la màquina (usuari, Internet, grup de la pràctica 1).
#     2. Instal·la el servei de targetes intel·ligents (pcscd) i el que cal
#        per compilar les llibreries de pySim.
#     3. Permet fer servir el lector des d'una sessió SSH.
#     4. Descarrega pySim, l'instal·la en un entorn Python propi i crea les
#        ordres pySim-read, pySim-prog i pySim-shell.
#     5. Copia genera_claus.sh i la plantilla de la gNB a ~/practica5g.
#     6. Comprova si la màquina veu el lector de targetes.
#
#  Tornar-lo a executar és segur: el que ja està fet no es repeteix.
# =============================================================================
set -euo pipefail

# --- Valors fixos -------------------------------------------------------------
REPO_PYSIM="https://gitea.osmocom.org/sim-card/pysim.git"
REPO_PYSIM_MIRALL="https://github.com/osmocom/pysim.git"
URL_SCRIPTS="${P5G_URL_SCRIPTS:-https://raw.githubusercontent.com/fernandoepp/5gpanel/main/practiques/practica2}"
CONF="/etc/practica5g.conf"
FITXERS=(genera_claus.sh gnb_plantilla.yml)

# --- Funcions d'ajuda ---------------------------------------------------------
pas()   { echo; echo "==> [$1/6] $2"; }
info()  { echo "    $*"; }
avis()  { echo "    AVÍS: $*"; }
error() { echo; echo "ERROR: $*" >&2; exit 1; }
apt_inst() { DEBIAN_FRONTEND=noninteractive apt-get -o DPkg::Lock::Timeout=900 install -y -qq "$@" >/dev/null; }

if [[ "${1:-}" == "-h" || "${1:-}" == "--help" ]]; then
    sed -n '8,20p' "$0" | sed 's/^#//'; exit 0
fi

# --- Usuari i carpetes --------------------------------------------------------
(( EUID == 0 )) || error "executa'l amb sudo:  sudo bash $0"
USUARI="${SUDO_USER:-root}"
GRUP_USUARI="$(id -gn "$USUARI")"
CASA="$(getent passwd "$USUARI" | cut -d: -f6)"
BASE="$CASA/practica5g"
PYSIM="$BASE/pysim"
DIR_SCRIPT="$(cd "$(dirname "$0")" && pwd)"

echo "============================================================"
echo " Pràctica 2 - Preparar la màquina per programar la SIM"
echo "============================================================"
echo " Usuari: $USUARI   ·   Carpeta: $BASE"

# =============================================================================
pas 1 "Comprovacions"
# =============================================================================
[[ "$USUARI" != root ]] || avis "l'executes com a root directe: pySim quedarà a /root/practica5g"
curl -sS -m 10 -o /dev/null https://github.com \
    || error "no hi ha connexió a Internet (no arribo a github.com)"
info "connexió a Internet correcta"
GRUP="" MCC="" MNC=""
if [[ -r "$CONF" ]]; then
    GRUP="$(sed -n 's/^GRUP=//p' "$CONF")"
    MCC="$(sed -n 's/^MCC=//p' "$CONF")"
    MNC="$(sed -n 's/^MNC=//p' "$CONF")"
    info "grup $GRUP (PLMN $MCC$MNC), de la instal·lació de la pràctica 1"
else
    avis "no trobo $CONF: el nucli no s'ha instal·lat amb instalar_core.sh (no passa res per a la SIM)"
fi

# =============================================================================
pas 2 "Servei de targetes (pcscd) i eines de compilació"
# =============================================================================
info "esperant que Ubuntu acabi les actualitzacions automàtiques, si n'hi ha (apt)"
apt-get -o DPkg::Lock::Timeout=900 update -qq
apt_inst pcscd pcsc-tools libpcsclite-dev usbutils swig build-essential \
         python3-dev python3-venv python3-pip git openssl
systemctl enable --now pcscd.socket >/dev/null 2>&1 || true
info "pcscd (servei que parla amb els lectors de targetes) i eines a punt"

# =============================================================================
pas 3 "Permís per fer servir el lector des d'SSH"
# =============================================================================
# Ubuntu només deixa fer servir el lector a qui ha entrat a la consola de la
# màquina (polkit). Des d'SSH donaria "Access denied": s'autoritza l'usuari.
if [[ -d /etc/polkit-1/rules.d ]]; then
    cat > /etc/polkit-1/rules.d/50-practica5g-pcscd.rules <<EOF
// Pràctica 5G: l'usuari $USUARI pot fer servir el lector de targetes des d'SSH
polkit.addRule(function(action, subject) {
    if ((action.id == "org.debian.pcsc-lite.access_pcsc" ||
         action.id == "org.debian.pcsc-lite.access_card") &&
        subject.user == "$USUARI") {
        return polkit.Result.YES;
    }
});
EOF
fi
if [[ -d /etc/polkit-1/localauthority ]]; then      # versions antigues de polkit
    install -d /etc/polkit-1/localauthority/50-local.d
    cat > /etc/polkit-1/localauthority/50-local.d/50-practica5g-pcscd.pkla <<EOF
[Pràctica 5G: lector de targetes des d'SSH]
Identity=unix-user:$USUARI
Action=org.debian.pcsc-lite.access_pcsc;org.debian.pcsc-lite.access_card
ResultAny=yes
ResultInactive=yes
ResultActive=yes
EOF
fi
systemctl restart polkit >/dev/null 2>&1 || true
info "l'usuari $USUARI pot fer servir el lector per SSH"

# =============================================================================
pas 4 "pySim"
# =============================================================================
install -d -o "$USUARI" -g "$GRUP_USUARI" "$BASE"
if [[ -d "$PYSIM/.git" ]]; then
    info "ja està descarregat a $PYSIM: s'actualitza"
    sudo -u "$USUARI" git -C "$PYSIM" pull -q --ff-only || avis "no s'ha pogut actualitzar (es fa servir el que hi ha)"
else
    rm -rf "$PYSIM"
    info "descarregant pySim"
    sudo -u "$USUARI" git clone -q "$REPO_PYSIM" "$PYSIM" 2>/dev/null \
        || sudo -u "$USUARI" git clone -q "$REPO_PYSIM_MIRALL" "$PYSIM" \
        || error "no s'ha pogut descarregar pySim"
fi
info "versió: $(sudo -u "$USUARI" git -C "$PYSIM" log -1 --format='%h (%cs)')"
if [[ ! -x "$PYSIM/venv/bin/python3" ]]; then
    sudo -u "$USUARI" python3 -m venv "$PYSIM/venv"
fi
info "instal·lant les llibreries de Python de pySim (pot trigar uns minuts)"
sudo -u "$USUARI" "$PYSIM/venv/bin/pip" install -q --upgrade pip >/dev/null
sudo -u "$USUARI" "$PYSIM/venv/bin/pip" install -q -r "$PYSIM/requirements.txt" \
    || error "no s'han pogut instal·lar les llibreries de pySim (mira l'error de sobre)"
# Opcional: completar ordres amb el tabulador dins de pySim-shell
sudo -u "$USUARI" "$PYSIM/venv/bin/pip" install -q gnureadline >/dev/null 2>&1 || true
for ordre in pySim-read pySim-prog pySim-shell; do
    cat > "/usr/local/bin/$ordre" <<EOF
#!/bin/sh
# Pràctica 5G: executa $ordre.py de pySim amb el seu entorn de Python
exec "$PYSIM/venv/bin/python3" "$PYSIM/$ordre.py" "\$@"
EOF
    chmod 755 "/usr/local/bin/$ordre"
done
pySim-read --help >/dev/null 2>&1 || error "pySim-read no arrenca: $PYSIM/venv/bin/python3 $PYSIM/pySim-read.py --help"
info "ordres creades: pySim-read, pySim-prog i pySim-shell"

# =============================================================================
pas 5 "genera_claus.sh i plantilla de la gNB"
# =============================================================================
for f in "${FITXERS[@]}"; do
    if [[ -f "$DIR_SCRIPT/$f" && "$DIR_SCRIPT" != "$BASE" ]]; then
        cp -f "$DIR_SCRIPT/$f" "$BASE/$f"
    elif [[ "$DIR_SCRIPT" != "$BASE" || ! -f "$BASE/$f" ]]; then
        curl -fsSL -m 30 "$URL_SCRIPTS/$f" -o "$BASE/$f" || { avis "no s'ha pogut descarregar $f"; continue; }
    fi
    info "$BASE/$f"
done
chmod +x "$BASE/genera_claus.sh" 2>/dev/null || true
chown -R "$USUARI": "$BASE"

# =============================================================================
pas 6 "Lector de targetes"
# =============================================================================
LECTORS="$(timeout 5 pcsc_scan -r 2>/dev/null | grep -E '^[0-9]+:' || true)"
if [[ -n "$LECTORS" ]]; then
    info "lector trobat:"
    sed 's/^/      /' <<<"$LECTORS"
else
    avis "la màquina virtual no veu cap lector de targetes."
    info "A VirtualBox: Dispositius > USB > marca el lector (o afegeix-lo a"
    info "Configuració > USB com a filtre) i torna a provar:  pcsc_scan -r"
    lsusb 2>/dev/null | grep -iE 'smart|card|omnikey|identiv|gemalto|reader' | sed 's/^/      /' || true
fi

# --- Resum --------------------------------------------------------------------
cat <<RESUM

============================================================
 Màquina a punt per programar la SIM
============================================================
  Llegir la SIM:       pySim-read -p 0
  Generar les claus:   ~/practica5g/genera_claus.sh
  Programar la SIM:    pySim-prog -p 0 -t sysmoISIM-SJA5 -a <ADM1> -s <ICCID> \\
                         -x 001 -y ${MNC:-0X} -i ${MCC:-001}${MNC:-0X}0000000001 -k <K> -o <OPc>
  Plantilla de la gNB: ~/practica5g/gnb_plantilla.yml
RESUM
