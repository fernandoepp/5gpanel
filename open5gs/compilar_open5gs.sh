#!/usr/bin/env bash
# ============================================================================
# compilar_open5gs.sh - aplica los parches de panel5g a Open5GS y compila solo lo que ha cambiado
# (como compilar_gnb.sh de ocudu). Para un core ya instalado con docker_open5gs.
#
#   sudo compilar-open5gs                     aplica los parches, compila y crea la imagen nueva
#   sudo compilar-open5gs --arranca smf       lo mismo y recrea esos servicios (coma: smf,pcf)
#   sudo compilar-open5gs --original [--arranca smf]   vuelve a la imagen de antes de los parches
#   sudo compilar-open5gs --estado            qué parches hay, cuáles están aplicados, qué imagen se usa
#   Opciones: --proyecto <carpeta docker_open5gs>  (por defecto la del agente del core)
#
# Cómo funciona:
#   * código en <docker_open5gs>/../open5gs-panel5g: git clone de Open5GS en el MISMO commit que
#     fija base/Dockerfile, con los parches de open5gs/pegats/ aplicados (git apply --3way).
#     Puedes editar ahí tus propios cambios: también se compilan.
#   * contenedor open5gs_dev (imagen docker_open5gs:dev = etapa "builder" de base/Dockerfile, que
#     ya trae Open5GS compilado): se le copian solo los ficheros que difieren del commit y ninja
#     recompila solo esos (y lo que dependa de ellos);
#   * la imagen docker_open5gs pasa a ser docker_open5gs:original + bin/ y lib/ nuevos: el compose,
#     el panel y el agente no cambian. Los contenedores siguen con la imagen vieja hasta recrearlos.
# Recrear un servicio corta lo que pase por él (smf: las sesiones de datos se vuelven a abrir).
# ============================================================================
set -euo pipefail

DIR=$(cd "$(dirname "$(readlink -f "$0")")" && pwd)
PEGATS=${PEGATS_DIR:-$DIR/pegats}
IMG=docker_open5gs
JOBS=${NUM_JOBS:-$(nproc)}
PROJ="" ARRANCA="" MODE=compila

while (( $# )); do
  case "$1" in
    --proyecto|--projecte) PROJ=${2:?}; shift ;;
    --arranca|--arrenca) ARRANCA=${2:?servicios separados por comas, p. ej. smf}; shift ;;
    --original) MODE=original ;;
    --estado|--estat) MODE=estado ;;
    -h|--help) sed -n '2,22p' "$0" | sed 's/^# \{0,1\}//'; exit 0 ;;
    *) echo "Opción desconocida: $1 (mira --help)"; exit 1 ;;
  esac
  shift
done
[[ $EUID -eq 0 ]] || { echo "Ejecútalo con sudo"; exit 1; }

# --- carpeta docker_open5gs
if [[ -z $PROJ && -f /etc/agent5g/agent5g.json ]]; then
  PROJ=$(python3 -c 'import json;print(json.load(open("/etc/agent5g/agent5g.json")).get("project_dir",""))' 2>/dev/null || true)
fi
[[ -n $PROJ ]] || PROJ=/home/core/docker_open5gs
[[ -f $PROJ/base/Dockerfile ]] || { echo "No encuentro $PROJ/base/Dockerfile (usa --proyecto <carpeta docker_open5gs>)"; exit 1; }
PROPI=$(stat -c %U:%G "$PROJ")
COMMIT=$(grep -oE 'git checkout [0-9a-f]{7,40}' "$PROJ/base/Dockerfile" | head -1 | awk '{print $3}')
[[ -n $COMMIT ]] || { echo "base/Dockerfile no fija ningún commit de Open5GS (git checkout <commit>)"; exit 1; }
SRC=${OPEN5GS_SRC:-$(dirname "$PROJ")/open5gs-panel5g}
ESTAT=$SRC/.git/panel5g-sincronitzats

compose_de() {   # servicio -> fichero compose que lo tiene
  local f
  for f in sa-deploy.yaml sa-vonr-deploy.yaml; do
    [[ -f $PROJ/$f ]] || continue
    if (cd "$PROJ" && docker compose -f "$f" config --services 2>/dev/null | grep -qx "$1"); then echo "$f"; return; fi
  done
}
recrea() {
  [[ -n $ARRANCA ]] || { echo "Para usarla: sudo $0 --arranca smf   (o recrea a mano los servicios que quieras)"; return; }
  local s f
  for s in ${ARRANCA//,/ }; do
    [[ $s =~ ^[a-z0-9_-]+$ ]] || { echo "Servicio inválido: $s"; exit 1; }
    f=$(compose_de "$s"); [[ -n $f ]] || { echo "Ningún compose de $PROJ tiene el servicio $s"; exit 1; }
    echo "== Recreando $s ($f)"
    (cd "$PROJ" && docker compose -f "$f" up -d --no-deps --force-recreate "$s")
  done
}
pegat_estat() {   # 0 aplicado, 1 se puede aplicar, 2 no se aplica
  if git -C "$SRC" apply --reverse --check "$1" 2>/dev/null; then return 0; fi
  if git -C "$SRC" apply --check "$1" 2>/dev/null || git -C "$SRC" apply --3way --check "$1" 2>/dev/null; then return 1; fi
  return 2
}

if [[ $MODE == estado ]]; then
  echo "docker_open5gs: $PROJ (Open5GS $COMMIT)"
  echo "imagen en uso:  $(docker image inspect -f '{{index .Config.Labels "panel5g.pegats"}}' $IMG 2>/dev/null | sed 's/^$/sin parches de panel5g/')"
  docker image inspect $IMG:original >/dev/null 2>&1 && echo "imagen original guardada: $IMG:original"
  for p in "$PEGATS"/*.patch; do
    if [[ -d $SRC/.git ]]; then
      pegat_estat "$p" && e="aplicado" || { [[ $? == 1 ]] && e="sin aplicar" || e="NO SE APLICA a este commit"; }
    else e="(sin código en $SRC)"; fi
    echo "  $(basename "$p"): $e"
  done
  exit 0
fi

if [[ $MODE == original ]]; then
  docker image inspect $IMG:original >/dev/null 2>&1 || { echo "No hay $IMG:original (nunca se ha compilado con parches)"; exit 1; }
  docker tag $IMG:original $IMG
  echo "== $IMG vuelve a ser la imagen original (sin parches)"
  recrea; exit 0
fi

# --- 1. código de Open5GS en el commit de docker_open5gs + parches
if [[ ! -d $SRC/.git ]]; then
  echo "== Descargando Open5GS ($COMMIT) en $SRC"
  git clone -q https://github.com/open5gs/open5gs "$SRC"
  git -C "$SRC" -c advice.detachedHead=false checkout -q "$COMMIT"
  chown -R "$PROPI" "$SRC"
fi
git -C "$SRC" cat-file -e "$COMMIT^{commit}" 2>/dev/null || git -C "$SRC" fetch -q origin "$COMMIT"
if [[ $(git -C "$SRC" rev-parse HEAD) != $(git -C "$SRC" rev-parse "$COMMIT^{commit}") ]]; then
  echo "!! $SRC no está en el commit $COMMIT de docker_open5gs (¿has hecho commit o checkout?)."
  echo "   Guarda tus cambios y vuelve: git -C $SRC checkout $COMMIT   (o borra $SRC y se descarga de nuevo)"
  exit 1
fi
APLICATS=()
for p in "$PEGATS"/*.patch; do
  [[ -f $p ]] || continue
  n=$(basename "$p" .patch)
  if pegat_estat "$p"; then APLICATS+=("$n"); continue; fi
  if git -C "$SRC" apply --3way "$p" 2>/dev/null || git -C "$SRC" apply "$p"; then
    echo "== Parche aplicado: $n"; APLICATS+=("$n")
  else
    echo "!! El parche $n no se aplica a Open5GS $COMMIT: corrígelo en $PEGATS o en $SRC"; exit 1
  fi
done
chown -R "$PROPI" "$SRC"

# --- 2. qué ficheros difieren del commit (parches + cambios propios)
mapfile -t CANVIATS < <( { git -C "$SRC" diff --name-only "$COMMIT"; git -C "$SRC" ls-files --others --exclude-standard; } | sort -u)
echo "== Ficheros distintos del commit: ${#CANVIATS[@]}"

# --- 3. imagen y contenedor de compilación
if ! docker image inspect $IMG:dev >/dev/null 2>&1 || [[ $PROJ/base/Dockerfile -nt $SRC/.git/panel5g-dev ]]; then
  echo "== Creando la imagen $IMG:dev (etapa builder de base/Dockerfile; si la caché de Docker no la tiene, tarda 15-30 min)"
  docker build --target builder -t $IMG:dev "$PROJ/base"
  docker rm -f open5gs_dev >/dev/null 2>&1 || true
  touch "$SRC/.git/panel5g-dev"
fi
if ! docker ps --format '{{.Names}}' | grep -qx open5gs_dev; then
  docker rm -f open5gs_dev >/dev/null 2>&1 || true
  docker run -d --name open5gs_dev --network none $IMG:dev sleep infinity >/dev/null
  rm -f "$ESTAT"        # contenedor nuevo: tiene el código del commit, hay que copiarlo todo
fi

# --- 4. copiar al contenedor solo lo que ha cambiado desde la última vez (huella git de cada
#        fichero en .git/panel5g-sincronitzats); los que vuelven a ser como el commit, también
declare -A ABANS=() ARA=()
if [[ -f $ESTAT ]]; then while read -r h f; do [[ -n $f ]] && ABANS[$f]=$h; done < "$ESTAT"; fi
for f in "${CANVIATS[@]}"; do
  [[ -f $SRC/$f ]] && ARA[$f]=$(git -C "$SRC" hash-object "$f") || ARA[$f]=esborrat
done
COPIATS=0
for f in $(printf '%s\n' "${!ARA[@]}" "${!ABANS[@]}" | sort -u); do
  [[ "${ARA[$f]:-original}" == "${ABANS[$f]:-original}" ]] && continue
  if [[ -f $SRC/$f ]]; then
    docker exec open5gs_dev mkdir -p "/open5gs/$(dirname "$f")"
    docker cp -q "$SRC/$f" "open5gs_dev:/open5gs/$f"
    docker exec open5gs_dev touch "/open5gs/$f"
  else
    docker exec open5gs_dev rm -f "/open5gs/$f"
  fi
  COPIATS=$((COPIATS + 1))
done
echo "== Copiados al contenedor: $COPIATS (el resto ya estaba)"
echo "== Compilando con $JOBS hilos"
docker exec open5gs_dev bash -c "cd /open5gs && ninja -C build -j$JOBS && ninja -C build install >/dev/null"
for f in "${!ARA[@]}"; do echo "${ARA[$f]} $f"; done > "$ESTAT"

# --- 5. imagen docker_open5gs = original + bin/ y lib/ nuevos
if ! docker image inspect $IMG:original >/dev/null 2>&1; then
  docker image inspect $IMG >/dev/null 2>&1 || { echo "No encuentro la imagen $IMG: constrúyela antes (docker build -t $IMG $PROJ/base)"; exit 1; }
  if [[ -n $(docker image inspect -f '{{index .Config.Labels "panel5g.pegats"}}' $IMG) ]]; then
    echo "!! $IMG ya tiene parches y no hay $IMG:original: sigo, pero --original no podrá volver atrás"
  else
    docker tag $IMG $IMG:original
    echo "== Imagen original guardada como $IMG:original"
  fi
fi
BASE_IMG=$IMG:original; docker image inspect $BASE_IMG >/dev/null 2>&1 || BASE_IMG=$IMG
CTX=$(mktemp -d); trap 'rm -rf "$CTX"' EXIT
docker cp -q open5gs_dev:/open5gs/install/bin "$CTX/bin"
docker cp -q open5gs_dev:/open5gs/install/lib "$CTX/lib"
ETIQ="${APLICATS[*]:-cap}"; (( ${#CANVIATS[@]} )) || ETIQ="cap"
docker build -q -t $IMG -f - "$CTX" >/dev/null <<EOD
FROM $BASE_IMG
COPY bin /open5gs/install/bin
COPY lib /open5gs/install/lib
LABEL panel5g.pegats="${ETIQ// /,}" panel5g.commit="$COMMIT"
EOD
echo "== Imagen $IMG actualizada ($(date +%H:%M:%S)); parches: ${ETIQ}"
recrea
