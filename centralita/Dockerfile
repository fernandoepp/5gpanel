# Centralita del core: només el que cal de l'Asterisk de docker_open5gs/ibcf (compilat a centralita_obra).
# La imatge final no porta el codi font ni el compilador.
FROM centralita_obra AS obra
FROM debian:bookworm-slim
RUN apt-get update && apt-get install -y --no-install-recommends espeak-ng sox iproute2 ca-certificates \
      libedit2 libjansson4 libsqlite3-0 libuuid1 libxml2 libxslt1.1 libssl3 libgsm1 liburiparser1 \
      libopencore-amrnb0 libopencore-amrwb0 libvo-amrwbenc0 && rm -rf /var/lib/apt/lists/*
COPY --from=obra /usr/sbin/asterisk /usr/sbin/
COPY --from=obra /usr/lib/libasteriskssl.so.1 /usr/lib/libasteriskpj.so.2 /usr/lib/
COPY --from=obra /usr/lib/asterisk /usr/lib/asterisk
COPY --from=obra /var/lib/asterisk /var/lib/asterisk
COPY --from=obra /etc/asterisk /etc/asterisk
COPY config/ /etc/centralita/
COPY inicio.sh /inicio.sh
# si falta cap biblioteca dels mòduls que es carreguen, la construcció falla aquí
RUN ldconfig && mkdir -p /var/log/asterisk /var/run/asterisk /var/spool/asterisk/outgoing && \
    for m in $(sed -n 's/^load = //p' /etc/centralita/modules.conf); do \
      ldd /usr/lib/asterisk/modules/$m | grep 'not found' && echo "falta a $m" && exit 1; done; \
    ! ldd /usr/sbin/asterisk | grep 'not found'
CMD ["/bin/bash","/inicio.sh"]
