# `captura.sh`: què fa exactament

Grava amb `tcpdump` el trànsit entre els contenidors del nucli (i de UERANSIM) en fitxers `.pcap`
per obrir-los amb el Wireshark, i prepara el **perfil del Wireshark** que els fa llegibles. És el
procediment de l'annex D.1 del TFG, automatitzat.

Tots els contenidors estan connectats a la xarxa Docker `docker_open5gs_default`. A la màquina,
aquesta xarxa és una interfície pont (*bridge*) que es diu `br-` + els 12 primers caràcters de
l'identificador de la xarxa (per exemple `br-830cdb866085`). Tot el que es diuen els NF entre ells
passa per aquesta interfície, i és la que es grava.

## Ús

```bash
sudo ./captura.sh perfil            # perfil del Wireshark amb les IP reals
sudo ./captura.sh arrencada [s]     # grava l'arrencada del nucli
sudo ./captura.sh ue [s]            # grava el registre del mòbil simulat
sudo ./captura.sh grava <nom>       # grava fins a Ctrl+C
sudo ./captura.sh llista            # captures fetes
```
`[s]`: segons que continua gravant després de l'esdeveniment (per defecte 20).
Les captures es desen a `~/practica5g/captures/<nom>_<data>_<hora>.pcap`.

## `perfil`
Crea `~/practica5g/wireshark/perfil_5G/` (i un `perfil_5G.tar.gz`) amb tres fitxers:

| Fitxer | Contingut | Efecte al Wireshark |
|---|---|---|
| `hosts` | IP i nom de cada contenidor connectat ara a la xarxa (`docker network inspect`), la porta d'enllaç (`docker-gw`), la IP de la màquina (`maquina-nucli`) i, encara que no estiguin en marxa, `nr_gnb` i `nr_ue` | Mostra `amf`, `smf`, `nrf`... en lloc de les IP |
| `decode_as_entries` | Ports TCP 7777, 7778 i 7779 → HTTP2 | És la regla «Analitza > Descodifica com...»: els NF es parlen per HTTP/2 sense xifrar al port 7777 (interfícies SBI) i el Wireshark no ho sap |
| `preferences` | `nameres.network_name: TRUE` | Activa la resolució de noms d'adreça (fa servir el `hosts`) |

Si la xarxa del nucli no existeix, el `hosts` es fa amb les IP del `.env`. El repositori també
porta una còpia del perfil amb les IP per defecte de Supreeth (`wireshark/perfil_5G/`).

Per fer-lo servir: copiar la carpeta `perfil_5G` dins la carpeta de perfils del Wireshark
(`%APPDATA%\Wireshark\profiles\` a Windows, `~/.config/wireshark/profiles/` a Linux i macOS) i
triar-lo a la barra d'estat (a baix a la dreta). Provat amb Wireshark 4.2: amb el perfil, una
captura HTTP/2 al port 7777 es descodifica i les IP surten amb el nom.

## `arrencada [s]`
Per veure com es registren els NF al NRF i com s'hi subscriu l'SCP, cal gravar **des d'abans**
que arrenquin, però la interfície `br-` no existeix fins que Docker crea la xarxa. Per això:
1. Para UERANSIM, si hi és (va enganxat a la xarxa del nucli).
2. Para el nucli (`docker compose down`; els abonats es conserven, són en un volum).
3. Crea la xarxa i els contenidors **sense arrencar-los** (`docker compose up --no-start`).
4. Busca la interfície `br-` i comença a gravar en segon pla (`tcpdump -i br-... -n -s0 -U -w`).
5. Arrenca el nucli (`docker compose up -d`).
6. Espera que l'SMF s'associï amb l'UPF (missatge `PFCP associated`, fins a 60 s), continua
   gravant `s` segons i para la captura.

UERANSIM queda aturat: cal tornar-lo a arrencar amb `sudo ./ueransim.sh arrenca`.

## `ue [s]`
1. Para UERANSIM.
2. Comença a gravar la interfície `br-`.
3. Arrenca `nr_gnb` i `nr_ue` (`docker compose -f ueransim.yaml up -d`).
4. Espera que el mòbil tingui sessió de dades (`TUN interface[...]` al registre, fins a 60 s),
   continua gravant `s` segons (temps per fer un ping des del mòbil) i para la captura.

La captura conté el *NG Setup* (gNB-AMF), el registre del mòbil (NGAP/NAS: *Registration Request*,
identitat SUCI, autenticació), els missatges HTTP/2 entre AMF, AUSF, UDM, UDR, SMF, PCF... a
través de l'SCP, l'establiment de la sessió a l'UPF (PFCP) i les dades del mòbil encapsulades en
GTP-U.

## `grava <nom>`
Grava la interfície `br-` fins que es prem **Ctrl+C**. Serveix per a qualsevol altra prova: s'obre
una segona terminal (o sessió SSH) i s'hi fa la prova mentre grava.

## En acabar cada captura
- Mostra el fitxer i el nombre de paquets.
- El fitxer passa a ser de l'usuari (no de root), per poder-lo copiar sense `sudo`.
- Mostra l'ordre per copiar-lo a l'ordinador des del PC:
  `scp <usuari>@<IP>:practica5g/captures/<fitxer>.pcap .`

## Què NO fa
- No grava el trànsit que surt de la màquina cap a fora (per exemple, cap a una ràdio real): per a
  això cal gravar la interfície de xarxa de la màquina (`enp0s3`...) amb `tcpdump -i`.
- No obre el Wireshark (la màquina virtual no té entorn gràfic): s'obre a l'ordinador.
