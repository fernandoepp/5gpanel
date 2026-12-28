# `ueransim.sh`: què fa exactament

Posa en marxa **UERANSIM** a la mateixa màquina del nucli: un programa que simula una estació base
5G (gNB) i un mòbil (UE) sense cap ràdio. Fa servir la imatge de UERANSIM del projecte de Supreeth i
dos contenidors dins la xarxa Docker del nucli:

| Contenidor | IP | Què fa |
|---|---|---|
| `nr_gnb` | 172.22.0.23 | gNB simulada. Es connecta a l'AMF (N2, NGAP sobre SCTP 38412) i envia les dades a l'UPF (N3, GTP-U 2152/udp) |
| `nr_ue` | 172.22.0.24 | Mòbil simulat. Es registra a la xarxa i, quan té sessió de dades, crea la interfície `uesimtun0` amb una IP de `192.168.100.0/24` |

## Ús
A la pràctica, `instalar_core.sh` el copia a `~/practica5g/eines/` i hi executa `prepara`: l'alumne
no el fa servir. Arrenca la gNB i el mòbil directament amb Docker, des de `~/practica5g/ueransim`:

```bash
docker compose up -d nr_gnb       # gNB simulada
docker compose up -d nr_ue        # mòbil simulat
docker logs -f nr_gnb             # registre (també nr_ue)
docker exec -it nr_ue bash        # terminal dins del mòbil
docker compose stop               # parar-los
```

Ús directe de l'script (professor, proves):

```bash
sudo ./ueransim.sh arrenca        # prepara si cal, arrenca i comprova
sudo ./ueransim.sh estat          # contenidors, IP del mòbil i últimes línies del registre
sudo ./ueransim.sh registres ue   # segueix el registre del mòbil (o «gnb»); Ctrl+C per sortir
sudo ./ueransim.sh terminal       # terminal dins del mòbil simulat
sudo ./ueransim.sh atura          # para els dos contenidors
sudo ./ueransim.sh prepara        # només prepara (imatge i fitxers), sense arrencar
```
Amb `--forcar` (a `prepara` o `arrenca`) torna a generar el `.env` i la imatge.

Abans cal tenir el nucli en marxa (`instalar_core.sh`) i el mòbil donat d'alta (a la WebUI, amb
tipus de clau **OP**, o amb `alta_abonat.sh`).

## `prepara`, pas a pas
1. **Fitxers de Supreeth**: fa servir `~/practica5g/ueransim/supreeth` (el copia `instalar_core.sh`)
   o, si no hi és, els descarrega de GitHub. Són les plantilles `ueransim-gnb.yaml`,
   `ueransim-ue.yaml` i els scripts d'inici que hi substitueixen els valors del `.env`.
2. **`.env`** (`~/practica5g/ueransim/.env`). Si ja existeix, el conserva (pots haver-lo canviat per
   a un exercici) i només avisa si el PLMN no coincideix amb el del nucli. Si no existeix, el crea
   amb valors llegits del nucli en marxa:
   - `MCC`, `MNC`, `TAC`: del `.env` del nucli;
   - `AMF_IP`: la IP real del contenidor `amf`;
   - `NR_GNB_IP` / `NR_UE_IP`: `.23` i `.24` de la xarxa del nucli;
   - `UE1_IMSI` = `MCC MNC 0000000100`, `UE1_KI`, `UE1_OP`, `UE1_AMF`: **els mateixos que dona
     d'alta `alta_abonat.sh` per defecte** i els que l'enunciat demana posar a la WebUI;
   - `UPF_ADVERTISE_IP` (la IP de la màquina) i `UPF_IP` (IP interna del contenidor `upf`): vegeu
     «El desviament de les dades»;
   - `XARXA_NUCLI`: nom de la xarxa Docker del nucli (`docker_open5gs_default`);
   - `COMPOSE_FILE=ueransim.yaml`: perquè `docker compose` en aquesta carpeta faci servir aquest
     fitxer sense `-f`. Si el `.env` ja existia i no la tenia, l'afegeix al final.
3. **`ueransim.yaml`**: el fitxer de Docker Compose amb els dos contenidors. Tots dos munten
   `./supreeth` a `/mnt/ueransim`, llegeixen el `.env`, tenen permisos de xarxa (`NET_ADMIN`,
   `privileged`, per poder crear la interfície `uesimtun0`) i una IP fixa a la xarxa del nucli
   (declarada com a xarxa externa: la crea el nucli, no UERANSIM).
4. **Imatge `docker_ueransim`**: descarrega la feta `ghcr.io/herlesupreeth/docker_ueransim:master`
   (uns 100 MB) o, si no pot, la compila amb el `Dockerfile` de Supreeth (10-20 min). Hi afegeix
   una capa amb `iperf3`, `traceroute`, `tcpdump` i `curl`, que no porta i calen per a les proves.

## `arrenca`, pas a pas
1. Si falta el `.env`, el `ueransim.yaml` o la imatge, fa `prepara`.
2. Comprova a MongoDB que l'IMSI del `.env` està donat d'alta; si no, avisa (el mòbil no es podrà
   registrar).
3. `docker compose -f ueransim.yaml up -d --force-recreate`: sempre torna a crear els contenidors,
   de manera que cada `arrenca` és un registre nou.
4. Espera fins a 40 s el missatge `NG Setup procedure is successful` de `nr_gnb` (la gNB s'ha
   presentat a l'AMF). Si no arriba, mostra les últimes línies del registre i s'atura.
5. Espera fins a 40 s el missatge `TUN interface[uesimtun0, ...] is up` de `nr_ue` (el mòbil s'ha
   autenticat, registrat i té sessió PDU). Si no arriba, mostra el registre i s'atura.
6. Mostra la IP del mòbil i les ordres de prova (ping, iperf3) amb les IP reals.

## El desviament de les dades (per què hi ha `UPF_IP`)
El nucli diu a la ràdio que enviï les dades dels mòbils a `UPF_ADVERTISE_IP`, la IP de la màquina,
perquè és on arribarà la ràdio real de la sessió 2 (port 2152 publicat). La gNB simulada, però, és
**dins** de Docker, i anar a la IP de la màquina per tornar a entrar pel port publicat no sempre
funciona: el registre es completava però els paquets no arribaven a l'UPF (provat al laboratori).
Per això, abans d'arrencar la gNB, `nr_gnb` afegeix aquesta regla al seu tallafoc:

```
iptables -t nat -A OUTPUT -d $UPF_ADVERTISE_IP -p udp --dport 2152 -j DNAT --to-destination $UPF_IP:2152
```

És a dir: el que la gNB envia a la IP de la màquina pel port 2152 va directament a la IP interna de
l'UPF. Només afecta el contenidor `nr_gnb`. Si buides `UPF_IP` al `.env`, no s'aplica.

## Proves que proposa (les fan els alumnes)
```bash
docker exec nr_ue ping -I uesimtun0 -c 4 192.168.100.1          # mòbil -> UPF
docker exec nr_ue ping -I uesimtun0 -c 4 8.8.8.8                # mòbil -> Internet
docker exec -d upf iperf3 -s                                    # servidor a l'UPF
docker exec nr_ue iperf3 -c 192.168.100.1 -B <IP del mòbil>     # mòbil -> UPF (-R al revés)
docker exec upf ping -c 4 <IP del mòbil>                        # UPF -> mòbil
```
`-I uesimtun0` i `-B <IP>` obliguen a fer servir la interfície del mòbil 5G; sense, el paquet
sortiria per la xarxa Docker (`eth0`) i no passaria pel nucli. La IP del mòbil pot canviar quan es
torna a registrar: `sudo ./ueransim.sh estat`.

## Què NO fa
- No dona d'alta l'abonat (`alta_abonat.sh`) ni toca la configuració del nucli.
- No s'instal·la en un altre ordinador: aquesta versió és només per a la mateixa màquina del nucli.
- Els contenidors no arrenquen sols si es reinicia la màquina (cal `sudo ./ueransim.sh arrenca`).

## Problemes habituals
| Símptoma | Causa probable |
|---|---|
| No arriba el *NG Setup* | PLMN o TAC del `.env` de UERANSIM diferent del nucli; AMF aturada |
| *NG Setup* correcte però el mòbil no té sessió | Abonat no donat d'alta o amb una altra K/OP (mira `docker logs amf`) |
| `Synch failure` / `MAC failure` a l'AMF | L'abonat té l'OP posat com a OPc (alta feta a mà a la WebUI) |
| El ping a `192.168.100.1` no respon | Desviament desactivat o la IP de la màquina ha canviat: `sudo ./ueransim.sh arrenca --forcar` |
