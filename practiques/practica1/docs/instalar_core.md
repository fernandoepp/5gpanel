# `instalar_core.sh`: què fa exactament

Instal·la i arrenca el nucli (core) 5G de la pràctica 1 a la màquina virtual Ubuntu Server.
Fa servir el projecte [herlesupreeth/docker_open5gs](https://github.com/herlesupreeth/docker_open5gs)
(Open5GS dins de contenidors Docker), **versió genèrica 5G autònoma (`sa-deploy.yaml`), sense
VoIP/IMS i sense 4G**. Tot el que no forma part del nucli 5G s'esborra.

## Ús

```bash
curl -fsSLO https://raw.githubusercontent.com/fernandoepp/5gpanel/main/practiques/practica1/instalar_core.sh
sudo bash instalar_core.sh
```

Pregunta dues coses: el **número del grup** (1-99) i la **IP de la màquina** (proposa la de la
interfície que té la ruta per defecte). Després demana confirmació i ja no pregunta res més.

| Opció | Què fa |
|---|---|
| `--grup N` | Número del grup, sense preguntar-lo |
| `--ip A.B.C.D` | IP de la màquina, sense preguntar-la |
| `--si` | No pregunta res (accepta els valors per defecte o els de les opcions) |
| `--forcar` | Torna a descarregar `docker_open5gs` i la imatge, encara que ja hi siguin |
| `--compilar` | Compila la imatge a la màquina en lloc de descarregar-la feta (20-40 min) |
| `--desinstalar` | Para el nucli i UERANSIM, esborra `~/practica5g`, les imatges i `/etc/practica5g.conf` (Docker es queda) |

Exemple sense preguntes: `sudo bash instalar_core.sh --grup 3 --si`.

## Valors que depenen del grup

Amb el grup **X**:

| Paràmetre | Valor | Exemple grup 3 |
|---|---|---|
| MCC (país) | `001` (xarxa de proves) | 001 |
| MNC (operador) | `0X` (dues xifres) | 03 |
| PLMN = MCC + MNC | `0010X` | 00103 |
| TAC (àrea de seguiment) | `X` | 3 |
| Nom de la xarxa (el que mostra el mòbil) | `5GPrivada-GX` | 5GPrivada-G3 |

Són els mateixos valors que farà servir la SIM de la sessió 2 (IMSI `0010X0000000001`).

## Pas a pas

### 1. Comprovacions de la màquina
- Ha d'executar-se amb `sudo`. L'usuari que l'executa (`$SUDO_USER`) és el propietari de tot el
  que es crea, a la carpeta `~/practica5g`.
- Mostra el sistema, la memòria, els processadors i el disc lliure. Avisa si hi ha menys de 4 GB
  de memòria o un sol processador, i **s'atura si hi ha menys de 10 GB lliures**.
- Comprova que arriba a `github.com` (si no, s'atura: sense Internet no es pot instal·lar).
- Si la màquina no és x86_64 (per exemple, ARM), passa a compilar la imatge, perquè la feta
  només existeix per a x86_64.
- Desa els valors a `/etc/practica5g.conf` (grup, PLMN, TAC, IP, usuari i carpeta). Els altres
  scripts de la pràctica el llegeixen.

### 2. Programes necessaris i mòdul SCTP
- `apt-get update` i instal·la `git`, `curl`, `ca-certificates`, `tcpdump`, `iproute2` i `python3`.
  Si Ubuntu està fent les actualitzacions automàtiques (passa sovint just després d'instal·lar-lo),
  espera fins a 15 minuts que acabin en lloc de fallar.
- Carrega el mòdul `sctp` del nucli de Linux. L'AMF parla amb la ràdio pel protocol SCTP i els
  contenidors fan servir el nucli de Linux de la màquina. Si el mòdul no hi és, instal·la
  `linux-modules-extra-<versió del nucli>`. Escriu `/etc/modules-load.d/sctp.conf` perquè es
  carregui sol a cada arrencada.

### 3. Docker i Docker Compose
- Si `docker compose` ja funciona, no toca res.
- Si no, instal·la `docker.io` i `docker-compose-v2` dels repositoris d'Ubuntu. Si això falla, fa
  servir l'instal·lador oficial de Docker (`get.docker.com`).
- Afegeix l'usuari al grup `docker` (per fer servir `docker` sense `sudo` cal tancar la sessió i
  tornar a entrar). No cal reiniciar la màquina.

### 4. Descàrrega i neteja
- Clona `docker_open5gs` (només l'última versió, `--depth 1`) a `~/practica5g/docker_open5gs`.
  Si ja hi és, no el torna a descarregar (llevat de `--forcar`).
- Copia la carpeta `ueransim/` del projecte a `~/practica5g/ueransim/supreeth` (la fa servir
  `ueransim.sh`).
- **Esborra tot el que no és nucli 5G**. Només es queden:
  - `sa-deploy.yaml` (desplegament 5G autònom) i `.env` (adreces i paràmetres),
  - `LICENSE` (la llicència BSD del projecte obliga a conservar-la),
  - `base/` (el `Dockerfile` de la imatge, per si s'ha de compilar),
  - una carpeta per a cada funció de xarxa (NF): `nrf scp ausf udr udm smf upf amf pcf bsf nssf`
    i `webui` (la web per donar d'alta abonats).

  Desapareixen: els desplegaments 4G i VoLTE/VoNR (`4g-*.yaml`, `sa-vonr-*.yaml`, `deploy-all.yaml`),
  els components 4G (`mme hss pcrf sgwc sgwu`), els d'IMS/VoIP (`pcscf icscf scscf ibcf pyhss mysql dns
  rtpengine smsc ims_base opensips_*`), les ràdios i mòbils (`srsran srslte oai ueransim` i els seus
  `.yaml`), i altres (`osmo*`, `ocs`, `eupf`, `swu_client`, `custom_deployments`, `grafana`, `metrics`,
  `README.md`, `.git`...).
- Desa la versió exacta descarregada a `VERSIO_SUPREETH.txt` (commit i data) i còpies dels fitxers
  originals (`.env.original`, `sa-deploy.yaml.original`).
- A `sa-deploy.yaml`:
  - treu els serveis `grafana` i `metrics` i el volum `grafana_data` (gràfiques que no es fan servir),
  - **publica els ports cap a la ràdio**: `38412/sctp` a l'AMF (interfície N2) i `2152/udp` a l'UPF
    (interfície N3). A l'original estan comentats; calen per a la ràdio real de la sessió 2.
- Al `.env`, treu les variables que ja no fa servir cap fitxer que es conserva (per exemple les de
  l'MME, l'HSS o el P-CSCF de VoIP...) i els seus comentaris. **Les que encara surten en algun
  `*_init.sh` o `.yaml` es queden**, encara que siguin de 4G o VoIP (per exemple `PCSCF_IP`,
  `PCRF_IP`, `UE_IPV4_IMS`): els scripts d'inici substitueixen aquests noms dins dels fitxers de
  configuració i, si la variable no existís, deixarien un buit i el NF no arrencaria.

### 5. Configuració del `.env`
Canvia (o afegeix) aquestes variables:

| Variable | Valor | Per a què serveix |
|---|---|---|
| `MCC`, `MNC` | `001`, `0X` | PLMN que anuncien l'AMF i el NRF |
| `TAC` | `X` | Àrea de seguiment que serveix l'AMF |
| `UPF_ADVERTISE_IP` | IP de la màquina | Adreça on la ràdio ha d'enviar les dades dels mòbils (N3) |
| `NETWORK_NAME` | `5GPrivada-GX` | Nom de la xarxa que l'AMF envia al mòbil |
| `COMPOSE_FILE` | `sa-deploy.yaml` | Fitxer que fa servir `docker compose` en aquesta carpeta: n'hi ha prou amb `docker compose ps` o `docker compose restart`, sense `-f` |

La resta (adreces dels contenidors a la xarxa `172.22.0.0/24`, rang d'IP dels mòbils
`192.168.100.0/24`...) queda com al projecte original.

A més, a `sa-deploy.yaml` posa a la xarxa del nucli l'opció
`com.docker.network.bridge.name: br-5g`: a la màquina, la xarxa Docker és la interfície `br-5g`
(en lloc de `br-` + 12 caràcters de l'identificador). Per gravar-la n'hi ha prou amb
`sudo tcpdump -i br-5g -w fitxer.pcap`.

### 6. Imatges Docker
- Descarrega la imatge **ja feta** `ghcr.io/herlesupreeth/docker_open5gs:master` (uns 550 MB) i li
  posa el nom `docker_open5gs`, que és el que espera `sa-deploy.yaml`. Totes les NF (i la WebUI)
  fan servir aquesta mateixa imatge; cada contenidor sap quina NF és per la variable `COMPONENT_NAME`.
  Aquesta imatge la publica el mateix projecte a cada canvi de la branca `master`, de manera que
  coincideix amb els fitxers que s'acaben de descarregar.
- Si no es pot descarregar (o amb `--compilar`), la compila amb `base/Dockerfile` (20-40 minuts).
- Descarrega la imatge de la base de dades, `mongo:6.0`.

### 7. Arrencada i comprovació
- Si UERANSIM estava en marxa, el para (va enganxat a la xarxa del nucli i no deixaria refer-la).
- Si la xarxa del nucli ja existia sense el nom `br-5g` (instal·lacions anteriors), para el nucli
  perquè `up` la torni a crear amb el nom nou.
- `docker compose -f sa-deploy.yaml up -d`: arrenca 13 contenidors: `mongo webui nrf scp ausf udr
  udm smf upf amf pcf bsf nssf`.
- Espera que tots estiguin en marxa (fins a 60 s) i que la WebUI respongui al port 9999 (fins a 90 s).
- Mira el registre de l'AMF (que escolti el 38412) i de l'SMF (que estigui associat amb l'UPF per
  PFCP). Avisa si l'AMF té el PLMN sense substituir.

### 8. UERANSIM i perfil del Wireshark
- Copia (o descarrega de GitHub) les eines internes `ueransim.sh`, `captura.sh` i `alta_abonat.sh`
  a `~/practica5g/eines/`. L'alumne no les fa servir: treballa amb ordres de `docker`, `tcpdump` i
  la WebUI. Si hi havia versions anteriors a `~/practica5g/`, les esborra.
- `eines/ueransim.sh prepara` ([docs/ueransim.md](ueransim.md)): descarrega la imatge de UERANSIM,
  hi afegeix iperf3, traceroute, tcpdump i curl i genera `~/practica5g/ueransim/.env` i
  `ueransim.yaml`. **No l'arrenca**: l'alumne arrenca primer la gNB i després el mòbil:
  `cd ~/practica5g/ueransim && docker compose up -d nr_gnb` i `docker compose up -d nr_ue`.
- `eines/captura.sh perfil` ([docs/captura.md](captura.md)): genera el perfil del Wireshark a
  `~/practica5g/wireshark/perfil_5G` amb les IP reals dels contenidors.
- No dona d'alta cap abonat: a la pràctica, l'alumne el dona d'alta a la WebUI.
- Al final mostra un resum amb la WebUI, les ordres útils i com gravar (`tcpdump -i br-5g`).

## Què queda a la màquina

```
/etc/practica5g.conf                  grup, PLMN, TAC, IP, usuari, carpeta
/etc/modules-load.d/sctp.conf         mòdul sctp a cada arrencada
~/practica5g/
├── instalar_core.sh
├── eines/                            ueransim.sh  captura.sh  alta_abonat.sh (ús intern)
├── docker_open5gs/                   el nucli (sa-deploy.yaml, .env, una carpeta per NF)
├── ueransim/                         .env, ueransim.yaml i supreeth/ (gNB i mòbil simulats)
└── wireshark/perfil_5G/              perfil del Wireshark (hosts, HTTP/2 al port 7777)
```

Contenidors: `mongo webui nrf scp ausf udr udm smf upf amf pcf bsf nssf`, a la xarxa Docker
`docker_open5gs_default` (172.22.0.0/24), que a la màquina és la interfície `br-5g`. Ports oberts a la màquina: 9999/tcp (WebUI),
38412/sctp (AMF) i 2152/udp (UPF). Els contenidors **no** arrenquen sols si es reinicia la
màquina: `cd ~/practica5g/docker_open5gs && docker compose up -d`.

## Tornar-lo a executar
És segur: no torna a descarregar res que ja hi sigui, torna a aplicar la configuració del grup i
la IP (per exemple, si la IP ha canviat) i rearrenca el nucli. Els abonats es conserven (són al
volum de la base de dades).

## Què NO fa
- No instal·la l'agent ni el panell web (`panel5g`), no arrenca UERANSIM (només el deixa preparat)
  i no dona d'alta cap abonat.
- No canvia la configuració de xarxa de la màquina (la IP es fixa en instal·lar Ubuntu).
- No toca `smf.yaml` ni `upf.yaml`: hi continua definida la xarxa de dades `ims`, però sense VoIP
  no la fa servir cap mòbil.

## Problemes habituals
| Símptoma | Causa probable |
|---|---|
| `no hi ha connexió a Internet` | La màquina virtual no té xarxa (adaptador de VirtualBox, DNS) |
| Espera molt a «actualitzacions automàtiques» | Ubuntu acaba d'arrencar i s'està actualitzant: cal esperar |
| `no es pot carregar el mòdul sctp` | Nucli de Linux sense els mòduls extra (passa en imatges «minimal» o de núvol) |
| Algun contenidor no està en marxa | `docker logs <nom>`; sovint, poca memòria a la màquina virtual |
| `permission denied ... docker.sock` sense sudo | Cal tancar la sessió i tornar a entrar (grup `docker`) |
