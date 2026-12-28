# Pràctica 2 de xarxes 5G privades: SIM i ràdio

Fitxers per a la sessió 2. Cada grup programa una SIM amb pySim, la dona d'alta al nucli que va
instal·lar a la pràctica 1, omple la configuració de la gNB i l'engega al PC de la ràdio
(192.168.1.2, amb ocudu i una USRP B210 ja instal·lats). Després hi connecta un mòbil real.

| Fitxer | Què fa | Explicació detallada |
|---|---|---|
| `preparar_sim.sh` | Instal·la pySim i el servei de lectors de targetes a la màquina virtual del nucli i hi copia els dos fitxers següents | [docs/preparar_sim.md](docs/preparar_sim.md) |
| `genera_claus.sh` | Genera la K i l'OP a l'atzar amb OpenSSL i en calcula l'OPc | [docs/genera_claus.md](docs/genera_claus.md) |
| `gnb_plantilla.yml` | Plantilla de la gNB (ocudu + B210) amb els valors numèrics buits | [docs/gnb_plantilla.md](docs/gnb_plantilla.md) |

## Inici ràpid (a la màquina virtual del nucli)

```bash
curl -fsSLO https://raw.githubusercontent.com/fernandoepp/5gpanel/main/practiques/practica2/preparar_sim.sh
sudo bash preparar_sim.sh                       # pySim, genera_claus.sh i plantilla
~/practica5g/genera_claus.sh                    # K, OP i OPc
pySim-read -p 0                                 # ICCID de la targeta
pySim-prog -p 0 -t sysmoISIM-SJA5 -a <ADM1> -s <ICCID> -x 001 -y 0X -i 0010X0000000001 -k <K> -o <OPc>
# abonat a la WebUI (http://IP:9999): IMSI, K i OPc (tipus OPc)
cp ~/practica5g/gnb_plantilla.yml ~/practica5g/gnb_grup_X.yml && nano ~/practica5g/gnb_grup_X.yml
scp ~/practica5g/gnb_grup_X.yml alumne@192.168.1.2:
ssh alumne@192.168.1.2                          # i allà:  sudo gnb -c gnb_grup_X.yml
```

El lector de targetes es connecta al PC del laboratori i es passa a la màquina virtual des de
VirtualBox (**Dispositius > USB**).

## Regla
Cada script de les pràctiques té el seu document a `docs/` que explica exactament què fa. Si es
canvia un script, s'actualitza el seu document.
