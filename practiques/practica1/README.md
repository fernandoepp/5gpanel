# Pràctica 1 de xarxes 5G privades: el nucli 5G

Scripts per a la sessió 1: cada grup instal·la el seu nucli 5G (Open5GS, projecte de Supreeth,
versió genèrica 5G autònoma, sense VoIP ni 4G) en una màquina virtual Ubuntu Server, hi dona d'alta
un abonat i hi connecta un mòbil simulat amb UERANSIM, a la mateixa màquina.

| Script | Què fa | Explicació detallada |
|---|---|---|
| `instalar_core.sh` | Instal·la Docker, descarrega el nucli, n'esborra el que no és 5G, el configura amb el PLMN/TAC del grup, l'arrenca i deixa preparat UERANSIM | [docs/instalar_core.md](docs/instalar_core.md) |
| `ueransim.sh` | Eina interna: prepara (i, si es vol, arrenca) la gNB i el mòbil simulats dins la xarxa del nucli | [docs/ueransim.md](docs/ueransim.md) |
| `captura.sh` | Opcional (professor): grava el trànsit entre NF i genera un perfil del Wireshark. L'instal·lador ja no el fa servir | [docs/captura.md](docs/captura.md) |
| `alta_abonat.sh` | Eina interna (professor): dona d'alta, llista o esborra abonats sense la WebUI | [docs/alta_abonat.md](docs/alta_abonat.md) |
| `wireshark/perfil_5G/` | Opcional: perfil del Wireshark (noms dels contenidors i HTTP/2 al port 7777) amb les IP per defecte | [docs/captura.md](docs/captura.md) |

L'alumne només executa `instalar_core.sh`; la resta de la pràctica es fa amb la WebUI i ordres de
`docker` i `tcpdump`. Les eines internes queden a `~/practica5g/eines/`. Les captures es fan amb `tcpdump` a la màquina
virtual i s'obren amb el Wireshark del PC.

## Inici ràpid (a la màquina virtual)

```bash
curl -fsSLO https://raw.githubusercontent.com/fernandoepp/5gpanel/main/practiques/practica1/instalar_core.sh
sudo bash instalar_core.sh          # grup X -> PLMN 0010X, TAC X
# abonat a la WebUI (http://IP:9999): IMSI 0010X0000000100, K i OP de prova (tipus OP)
cd ~/practica5g/ueransim
docker compose up -d nr_gnb         # gNB simulada
docker compose up -d nr_ue          # mòbil simulat
sudo tcpdump -i br-5g -w captura.pcap   # gravar la xarxa del nucli
```

Requisits de la màquina virtual: Ubuntu Server 24.04 LTS o posterior (x86_64), 2 processadors o més, 4 GB de
memòria o més, 25 GB de disc i accés a Internet.

## Regla
Cada script de les pràctiques té el seu document a `docs/` que explica exactament què fa. Si es
canvia un script, s'actualitza el seu document.
