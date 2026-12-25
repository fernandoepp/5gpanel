# Pràctica 1 de xarxes 5G privades: el nucli 5G

Scripts per a la sessió 1: cada grup instal·la el seu nucli 5G (Open5GS, projecte de Supreeth,
versió genèrica 5G autònoma, sense VoIP ni 4G) en una màquina virtual Ubuntu Server, hi dona d'alta
un abonat i hi connecta un mòbil simulat amb UERANSIM, a la mateixa màquina.

| Script | Què fa | Explicació detallada |
|---|---|---|
| `instalar_core.sh` | Instal·la Docker, descarrega el nucli, n'esborra el que no és 5G, el configura amb el PLMN/TAC del grup i l'arrenca | [docs/instalar_core.md](docs/instalar_core.md) |
| `alta_abonat.sh` | Dona d'alta (o llista, o esborra) abonats a la base de dades del nucli | [docs/alta_abonat.md](docs/alta_abonat.md) |
| `ueransim.sh` | Prepara i arrenca la gNB i el mòbil simulats dins la xarxa del nucli | [docs/ueransim.md](docs/ueransim.md) |
| `captura.sh` | Grava el trànsit entre NF per al Wireshark i en genera el perfil | [docs/captura.md](docs/captura.md) |
| `wireshark/perfil_5G/` | Perfil del Wireshark (noms dels contenidors i HTTP/2 al port 7777) amb les IP per defecte | [docs/captura.md](docs/captura.md) |

## Inici ràpid (a la màquina virtual)

```bash
curl -fsSLO https://raw.githubusercontent.com/fernandoepp/5gpanel/main/practiques/practica1/instalar_core.sh
sudo bash instalar_core.sh          # grup X -> PLMN 0010X, TAC X
cd ~/practica5g
sudo ./alta_abonat.sh               # mòbil simulat: IMSI 0010X0000000100
sudo ./ueransim.sh arrenca          # gNB + mòbil simulats
sudo ./captura.sh perfil            # perfil del Wireshark
```

Requisits de la màquina virtual: Ubuntu Server 24.04 LTS (x86_64), 2 processadors o més, 4 GB de
memòria o més, 25 GB de disc i accés a Internet.

## Regla
Cada script de les pràctiques té el seu document a `docs/` que explica exactament què fa. Si es
canvia un script, s'actualitza el seu document.
