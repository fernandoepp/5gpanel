# `alta_abonat.sh`: què fa exactament

Dona d'alta un **abonat** (una targeta SIM, real o simulada) a la base de dades del nucli
(MongoDB, contenidor `mongo`, base de dades `open5gs`, col·lecció `subscribers`). Escriu el mateix
document que crea la WebUI d'Open5GS, de manera que l'abonat es veu i es pot editar des de
`http://<IP>:9999`.

Sense opcions, dona d'alta el **mòbil simulat de UERANSIM** del grup, amb els mateixos valors que
fa servir `ueransim.sh`.

## Ús

```bash
sudo ./alta_abonat.sh                       # mòbil simulat del grup
sudo ./alta_abonat.sh --llista              # llista dels abonats
sudo ./alta_abonat.sh --imsi 001030000000001 --k <32 hex> --opc <32 hex>   # una SIM real (sessió 2)
sudo ./alta_abonat.sh --esborra 001030000000100
```

| Opció | Per defecte | Significat |
|---|---|---|
| `--imsi` | `MCC MNC 0000000100` del grup (p. ex. `001030000000100`) | Identitat permanent de la SIM: MCC (3) + MNC (2) + MSIN (10) |
| `--k` | `8baf473f2f8fd09487cccbd7097c6862` | Clau secreta de la SIM (128 bits) |
| `--op` / `--opc` | OP `11111111111111111111111111111111` | Clau de l'operador (OP) o la derivada per a aquesta SIM (OPc). Només una de les dues |
| `--amf` | `8000` | Camp AMF de l'autenticació (no és la funció AMF) |
| `--dnn` | `internet` | Xarxa de dades (DNN, l'APN del 4G) |
| `--sst` | `1` | Tipus de slice (1 = eMBB, banda ampla mòbil) |
| `--substitueix` | | Si l'abonat ja existeix, l'esborra i el torna a crear |
| `--llista` | | Mostra IMSI, K, OP/OPc, slice i DNN de cada abonat |
| `--esborra IMSI` | | Esborra aquest abonat |

La K i l'OP per defecte són les claus de prova del projecte de Supreeth: **només per al
laboratori**. El PLMN del grup es llegeix de `/etc/practica5g.conf` (el crea `instalar_core.sh`).

## Pas a pas
1. Comprova que pot parlar amb Docker (cal `sudo`) i que el contenidor `mongo` està en marxa.
2. `--llista` i `--esborra` fan la consulta o l'esborrat i acaben aquí.
3. Calcula els valors per defecte a partir del grup i **valida** els que s'han donat: IMSI de 15
   xifres, K i OP/OPc de 32 xifres hexadecimals, AMF de 4. Si l'IMSI no comença pel PLMN del
   nucli, avisa: el nucli l'acceptarà, però el mòbil buscarà una altra xarxa.
4. Executa `mongosh` dins del contenidor `mongo`:
   - si l'IMSI ja existeix i no hi ha `--substitueix`, **no el toca** i ho diu;
   - si no, insereix l'abonat amb aquests valors:
     - seguretat: K, OP o OPc (l'altre camp a `null`), AMF, SQN = 64;
     - velocitat màxima (AMBR) d'1 Gbps amunt i avall;
     - un slice SST 1 per defecte amb una sessió IPv4 al DNN `internet`, QoS 5QI 9 i ARP 8.
   Els números es desen amb el mateix tipus que la WebUI (enters de 32 bits i SQN de 64): si no,
   Open5GS no llegeix el camp.
5. Mostra el resultat (IMSI, K, OP/OPc, AMF, slice i DNN).

## OP o OPc?
Totes dues serveixen per autenticar la SIM (algoritme MILENAGE). L'OP és una clau de tot l'operador;
l'OPc es calcula a partir de la K i l'OP i és la que es grava a cada SIM. UERANSIM rep la K i l'OP
i calcula ell mateix l'OPc, per això el mòbil simulat es dona d'alta amb OP. A la sessió 2, les SIM
es graven amb OPc i es donen d'alta amb `--opc`.

**Compte amb la WebUI**: quan dones d'alta un abonat des de la web, el camp que surt per defecte és
l'OPc. Si hi poses l'OP del mòbil simulat com si fos OPc, l'autenticació falla (*Synch failure* /
*MAC failure* al registre de l'AMF).

## Què NO fa
- No toca cap altre abonat ni la configuració del nucli.
- No reinicia res: el nucli llegeix l'abonat de la base de dades en el moment del registre.
