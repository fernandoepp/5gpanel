#!/usr/bin/env bash
# ============================================================================
# compilar_gnb.sh - compilación incremental del gNB de ocudu (modo desarrollador).
# Lo instala install_radio.sh --desarrollo en <ocudu>/docker/. Desde VS Code: Ctrl+Shift+B.
#
#   bash docker/compilar_gnb.sh            compila solo lo que ha cambiado y crea la imagen ocudu/gnb nueva
#   bash docker/compilar_gnb.sh --arranca  lo mismo y además reinicia ocudu_gnb (corta la radio unos segundos)
#   bash docker/compilar_gnb.sh --original vuelve a la imagen ocudu/gnb de antes (ocudu/gnb:original)
#
# Cómo funciona:
#   * contenedor ocudu_dev (imagen ocudu/dev): compiladores + UHD/DPDK/ROHC, sin código dentro;
#     el código se monta desde el host y la compilación (.o) se guarda en <ocudu>/../ocudu-build,
#     así solo se recompilan los .cpp más nuevos que su .o (y los que incluyen un .h cambiado);
#   * solo se compila el programa gnb (no los 11 de la imagen normal);
#   * la imagen ocudu/gnb pasa a ser ocudu/gnb:original + el binario nuevo, con las mismas
#     capabilities: el docker-compose.yml, el panel y el agente no cambian.
# El Dockerfile de ocudu no se modifica: se genera docker/Dockerfile.dev (Dockerfile + etapa "dev").
# Variables: NUM_JOBS (por defecto nproc), OCUDU_BUILD_DIR, HOST_UID/HOST_GID.
# ============================================================================
set -euo pipefail

DIR=$(cd "$(dirname "$(readlink -f "$0")")" && pwd)   # <ocudu>/docker
OCUDU=$(dirname "$DIR")
export OCUDU_BUILD_DIR=${OCUDU_BUILD_DIR:-$(dirname "$OCUDU")/ocudu-build}
export HOST_UID=${HOST_UID:-$(id -u)} HOST_GID=${HOST_GID:-$(id -g)}
JOBS=${NUM_JOBS:-$(nproc)}
DEV="docker compose -f $DIR/docker-compose.dev.yml"
ARRANCA=0

case "${1:-}" in
  --original)
    docker image inspect ocudu/gnb:original >/dev/null 2>&1 || { echo "No hay ocudu/gnb:original"; exit 1; }
    docker tag ocudu/gnb:original ocudu/gnb
    echo "ocudu/gnb vuelve a ser la imagen original. Para aplicarlo:"
    echo "  docker compose -f $DIR/docker-compose.yml up -d --no-deps --force-recreate gnb"
    exit 0 ;;
  --arranca|--arrenca) ARRANCA=1 ;;
  "") ;;
  *) sed -n '2,10p' "$0" | sed 's/^# \{0,1\}//'; exit 1 ;;
esac

# 1. Dockerfile.dev = Dockerfile de ocudu (sin una etapa "dev" antigua) + etapa dev
DF="$DIR/Dockerfile"; DFD="$DIR/Dockerfile.dev"
for st in builder-base builder-rohc builder-uhd builder-dpdk; do
  grep -qE "^FROM .* AS $st\s*$" "$DF" || { echo "El Dockerfile de ocudu no tiene la etapa $st: esta versión de ocudu no es compatible con compilar_gnb.sh"; exit 1; }
done
if [[ ! -f "$DFD" || "$DF" -nt "$DFD" || "$0" -nt "$DFD" ]]; then
  { awk '/^FROM [^ ]+ AS dev[[:space:]]*$/{s=1;next} s&&/^FROM /{s=0} !s' "$DF"
    cat <<'EOF'

# ---- Etapa añadida por compilar_gnb.sh (5gpanel): contenedor de desarrollo ----
# Compiladores + UHD/DPDK/ROHC, sin código: el código y la compilación se montan desde el host.
FROM builder-base AS dev
ARG UHD_VERSION
ARG DPDK_VERSION
COPY --from=builder-rohc /opt/rohc /opt/rohc
COPY --from=builder-uhd /opt/uhd/${UHD_VERSION} /opt/uhd/${UHD_VERSION}
COPY --from=builder-dpdk /opt/dpdk/${DPDK_VERSION} /opt/dpdk/${DPDK_VERSION}
ENV ROHC_DIR=/opt/rohc
ENV UHD_DIR=/opt/uhd/${UHD_VERSION}
ENV DPDK_DIR=/opt/dpdk/${DPDK_VERSION}
ENV LD_LIBRARY_PATH=/opt/rohc/lib:/opt/uhd/${UHD_VERSION}/lib:/opt/uhd/${UHD_VERSION}/lib/x86_64-linux-gnu:/opt/dpdk/${DPDK_VERSION}/lib:/opt/dpdk/${DPDK_VERSION}/lib/x86_64-linux-gnu
ENV PATH=$PATH:/opt/uhd/${UHD_VERSION}/bin/
ENV CCACHE_DIR=/build/.ccache
WORKDIR /src
CMD ["sleep", "infinity"]
EOF
  } > "$DFD.tmp"
  mv "$DFD.tmp" "$DFD"
  docker image rm -f ocudu/dev >/dev/null 2>&1 || true   # Dockerfile cambiado: rehacer la imagen dev
fi

mkdir -p "$OCUDU_BUILD_DIR"

# 2. Guardar la imagen original una sola vez (para --original y como base de la nueva)
if ! docker image inspect ocudu/gnb:original >/dev/null 2>&1; then
  docker image inspect ocudu/gnb >/dev/null 2>&1 \
    || { echo "No encuentro la imagen ocudu/gnb: constrúyela antes (docker compose -f docker/docker-compose.yml build)"; exit 1; }
  docker tag ocudu/gnb ocudu/gnb:original
  echo "== Imagen original guardada como ocudu/gnb:original"
fi

# 3. Contenedor de compilación (la imagen solo se crea la primera vez)
if ! docker image inspect ocudu/dev >/dev/null 2>&1; then
  echo "== Creando la imagen ocudu/dev (solo la primera vez)"
  $DEV build dev
fi
$DEV up -d dev >/dev/null

# 4. Compilar solo el programa gnb, aprovechando la compilación anterior
echo "== Compilando gnb con $JOBS hilos (en $OCUDU_BUILD_DIR)"
docker exec ocudu_dev bash -c "
  set -e
  if [ ! -f /build/CMakeCache.txt ] || [ ! -f /build/compile_commands.json ]; then
    cmake -S /src -B /build -DBUILD_TESTING=False -DENABLE_UHD=On -DENABLE_DPDK=On \
          -DMARCH=native -DCMAKE_INSTALL_PREFIX=/opt/ocudu -DCMAKE_EXPORT_COMPILE_COMMANDS=ON
  fi
  cmake --build /build --target gnb -j$JOBS
"
BIN="$OCUDU_BUILD_DIR/apps/gnb/gnb"
[[ -x "$BIN" ]] || { echo "No se ha generado $BIN"; exit 1; }

# 4b. compile_commands.json para VS Code (clangd): cómo se compila cada fichero, con las rutas
#     del contenedor (/src, /build) cambiadas por las del host. Así VS Code encuentra las cabeceras,
#     las definiciones y los valores de las constantes.
CC_DEV="$OCUDU_BUILD_DIR/compile_commands.json"; CC_HOST="$OCUDU/compile_commands.json"
if [[ -f "$CC_DEV" && ( ! -f "$CC_HOST" || "$CC_DEV" -nt "$CC_HOST" ) ]]; then
  sed -e "s#\\([\" =I]\\)/src/#\\1$OCUDU/#g"   -e "s#\\([\" =I]\\)/src\\([\" ]\\)#\\1$OCUDU\\2#g" \
      -e "s#\\([\" =I]\\)/build/#\\1$OCUDU_BUILD_DIR/#g" -e "s#\\([\" =I]\\)/build\\([\" ]\\)#\\1$OCUDU_BUILD_DIR\\2#g" \
      "$CC_DEV" > "$CC_HOST.tmp" && mv "$CC_HOST.tmp" "$CC_HOST"
  echo "== VS Code: $CC_HOST actualizado"
fi

# 5. Imagen ocudu/gnb = original + binario nuevo (segundos, no recompila nada)
USUARIO_IMG=$(docker image inspect -f '{{.Config.User}}' ocudu/gnb:original)
CTX=$(mktemp -d); trap 'rm -rf "$CTX"' EXIT
cp "$BIN" "$CTX/gnb"
docker build -q -t ocudu/gnb -f - "$CTX" >/dev/null <<EOF
FROM ocudu/gnb:original
USER root
COPY gnb /usr/local/bin/gnb
RUN setcap cap_sys_nice,cap_ipc_lock,cap_perfmon+ep /usr/local/bin/gnb
USER ${USUARIO_IMG:-root}
EOF
echo "== Imagen ocudu/gnb actualizada con el binario nuevo ($(date +%H:%M:%S))"

# 6. Reiniciar el gNB si se ha pedido
if (( ARRANCA )); then
  docker compose -f "$DIR/docker-compose.yml" up -d --no-deps --force-recreate gnb
else
  echo "Para probarla: bash $DIR/compilar_gnb.sh --arranca   (o docker compose -f $DIR/docker-compose.yml up -d --no-deps --force-recreate gnb)"
fi
