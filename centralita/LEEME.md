# Centralita del core

La instala `scripts/install_extres.sh centralita` en `/opt/agent5g/centralita` y la maneja el panel
(pestaña Telefonía). Los datos están en `/var/lib/agent5g/telefonia`.

    cd /opt/agent5g/centralita && sudo docker compose stop     # parar
    cd /opt/agent5g/centralita && sudo docker compose up -d    # arrancar
    sudo docker logs --tail 50 centralita

La voz va directa entre la centralita y los móviles, por eso tiene una ruta hacia ellos por el UPF.
Con el UPF en otro PC esa ruta no está probada.

## Desde otro PC (`eines/`)

    ./llamar.sh -n "Laboratorio" -d 1000 1004 "Hola"     # necesita SSH con el core
    ./enviar_sms.sh -d 1000 1004 "Hola"

`telefono_pc/` es un teléfono con micro y auriculares, número 2000:

    docker build -t telefono_pc telefono_pc
    # guarda en telefono_pc/clave el valor CLAVE_PC de /opt/agent5g/centralita/.env del core
    ./telefono_pc/telefono.sh 600     # eco, sin llamar a nadie
    ./telefono_pc/telefono.sh 1004    # llama a un móvil; Ctrl+C para colgar

Solo se aceptan teléfonos de la red local del core (UDP 5090 y 10000-10100). No subas `clave` a GitHub.
