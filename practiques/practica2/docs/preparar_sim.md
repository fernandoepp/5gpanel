# `preparar_sim.sh`: què fa exactament

Prepara la màquina virtual del nucli (la de la pràctica 1) per programar la targeta SIM del grup
amb **pySim**, el programa d'Osmocom per llegir i escriure SIM, a través d'un lector de targetes USB
connectat al PC i passat a la màquina virtual per VirtualBox.

## Ús

```bash
curl -fsSLO https://raw.githubusercontent.com/fernandoepp/5gpanel/main/practiques/practica2/preparar_sim.sh
sudo bash preparar_sim.sh
```

No fa preguntes. Tornar-lo a executar és segur: actualitza pySim i torna a crear les ordres.

## Pas a pas

1. **Comprovacions**: que s'executa amb `sudo`, que hi ha Internet (`github.com`) i, si existeix,
   llegeix `/etc/practica5g.conf` de la pràctica 1 (grup, MCC i MNC) per mostrar l'IMSI del grup al
   final. Si no hi és, només avisa: per a la SIM no cal.
2. **Paquets d'Ubuntu** (`apt`):
   - `pcscd`: servei que parla amb els lectors de targetes (estàndard PC/SC). S'activa
     `pcscd.socket`, que l'engega quan algun programa el necessita;
   - `pcsc-tools`: l'ordre `pcsc_scan`, per veure si hi ha lector i targeta;
   - `libpcsclite-dev`, `swig`, `build-essential`, `python3-dev`: per compilar `pyscard`, la
     llibreria de Python que fa servir pySim per parlar amb `pcscd`;
   - `python3-venv`, `python3-pip`, `git`, `openssl`, `usbutils` (`lsusb`).
3. **Permís per SSH**: Ubuntu (polkit) només deixa fer servir el lector a qui ha entrat a la consola
   de la màquina; des d'SSH, pySim donaria *Access denied*. L'script crea una regla que autoritza
   l'usuari que l'ha executat amb `sudo` (normalment `core`) per a les dues accions de `pcscd`
   (`org.debian.pcsc-lite.access_pcsc` i `access_card`):
   - `/etc/polkit-1/rules.d/50-practica5g-pcscd.rules` (polkit nou, Ubuntu 24.04 o posterior);
   - `/etc/polkit-1/localauthority/50-local.d/50-practica5g-pcscd.pkla` (polkit antic, si hi és).
   Després reinicia `polkit`.
4. **pySim**:
   - el descarrega a `~/practica5g/pysim` de `gitea.osmocom.org` (o del mirall de GitHub, si el
     primer no respon). Si ja hi és, l'actualitza amb `git pull`;
   - crea un entorn de Python propi (`~/practica5g/pysim/venv`) i hi instal·la les llibreries de
     `requirements.txt`. Així no toca el Python del sistema. També hi posa `gnureadline` (opcional:
     completar ordres amb el tabulador a `pySim-shell`);
   - crea tres ordres a `/usr/local/bin` que executen l'script corresponent de pySim amb aquest
     entorn: `pySim-read` (llegir la SIM), `pySim-prog` (programar-la de cop) i `pySim-shell`
     (consola per llegir i escriure fitxer a fitxer);
   - comprova que `pySim-read --help` funciona.
5. **Fitxers de la pràctica**: copia a `~/practica5g/` `genera_claus.sh` (vegeu
   [genera_claus.md](genera_claus.md)) i `gnb_plantilla.yml` (la plantilla de la gNB). Els agafa de
   la mateixa carpeta de l'script o, si no hi són, de GitHub.
6. **Lector**: llista els lectors que veu `pcscd` (`pcsc_scan -r`). Si no en veu cap, recorda com
   passar-lo a la màquina virtual (VirtualBox: **Dispositius > USB**) i mostra els dispositius USB
   que semblen un lector.

Al final mostra les ordres principals, amb l'IMSI i l'MNC del grup ja posats.

## Fitxers que crea o modifica

| Fitxer o carpeta | Què és |
|---|---|
| `~/practica5g/pysim/` | pySim i el seu entorn de Python (`venv/`) |
| `/usr/local/bin/pySim-read`, `pySim-prog`, `pySim-shell` | Ordres curtes per executar pySim |
| `/etc/polkit-1/rules.d/50-practica5g-pcscd.rules` | Permís per fer servir el lector des d'SSH |
| `~/practica5g/genera_claus.sh` | Script per generar les claus K, OP i OPc |
| `~/practica5g/gnb_plantilla.yml` | Plantilla de configuració de la gNB |

## Què no fa

- No toca el nucli ni la seva configuració.
- No escriu res a cap SIM.
- No passa el lector a la màquina virtual: això es fa a VirtualBox.

## Si alguna cosa falla

| Missatge | Causa i solució |
|---|---|
| `pcsc_scan -r` no mostra cap lector | El lector és del PC (Windows), no de la màquina virtual. A VirtualBox, **Dispositius > USB** i marca'l |
| *Access denied* o *SCardEstablishContext* a pySim | Falta el permís de polkit: torna a executar `sudo bash preparar_sim.sh` o, com a alternativa, `sudo pySim-read -p 0` |
| *Sharing violation* | Un altre programa (un altre pySim) té el lector obert: tanca'l |
| Error compilant `pyscard` | Falta algun paquet del pas 2: torna a executar l'script i mira el primer error |
