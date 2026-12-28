# `genera_claus.sh`: què fa exactament

Genera les claus secretes d'una SIM 5G amb **OpenSSL**, sense cap altre programa. Són les claus que
fa servir l'algorisme d'autenticació **MILENAGE** (3GPP TS 35.205/35.206), el que porten les SIM de
sysmocom i el que fa servir Open5GS per defecte.

| Clau | Mida | Què és |
|---|---|---|
| `K` (o Ki) | 128 bits (32 xifres hexadecimals) | Clau secreta de l'abonat. Només la saben la SIM i el nucli (l'UDM/UDR). Mai viatja per la ràdio |
| `OP` | 128 bits | Clau de l'operador: la mateixa per a totes les SIM d'una xarxa |
| `OPc` | 128 bits | L'OP "barrejada" amb la K de cada SIM: `OPc = AES-128_K(OP) XOR OP`. És la que es grava a la SIM i al nucli |

Gravar l'OPc en lloc de l'OP té un avantatge: si algú llegeix una SIM, no obté l'OP de l'operador
(que serviria per a totes les SIM), només una dada que val per a aquella SIM.

## Ús

```bash
~/practica5g/genera_claus.sh                  # genera K i OP a l'atzar i calcula l'OPc
~/practica5g/genera_claus.sh <K> <OP>         # només calcula l'OPc d'unes claus que ja tens
~/practica5g/genera_claus.sh --prova          # comprova el càlcul amb el joc de prova de 3GPP
```

`preparar_sim.sh` el copia a `~/practica5g/`. No cal `sudo`.

## Pas a pas

1. **Comprova** que hi ha `openssl` (Ubuntu el porta de sèrie).
2. **Claus**:
   - sense arguments, genera la K i l'OP amb `openssl rand -hex 16` (16 bytes a l'atzar del
     generador criptogràfic d'OpenSSL = 128 bits = 32 xifres hexadecimals);
   - amb dos arguments, fa servir la K i l'OP donades (comprova que tinguin 32 xifres hexadecimals).
3. **OPc** (funció `calcula_opc`), tal com diu 3GPP TS 35.206, apartat 4.1:
   1. passa l'OP d'hexadecimal a bytes (`printf` amb `\xNN`);
   2. xifra aquests 16 bytes amb AES-128 en mode ECB, fent servir la K com a clau i sense farciment:
      `openssl enc -aes-128-ecb -K <K> -nopad`;
   3. torna el resultat a hexadecimal (`od`) i en fa l'XOR byte a byte amb l'OP.
4. **Grup**: si existeix `/etc/practica5g.conf` (el deixa `instalar_core.sh` de la pràctica 1), en
   llegeix el grup, l'MCC i l'MNC i mostra l'IMSI de la SIM del grup: `MCC MNC 0000000001`
   (per exemple `001030000000001` per al grup 3).
5. **Desa** les claus generades (no les calculades a partir d'arguments) a
   `~/practica5g/sim/claus_grup_X.txt`, amb permisos només per a l'usuari. Si el fitxer ja existeix,
   en crea un de nou amb la data i l'hora al nom: no en sobreescriu mai cap.

## Comprovació (`--prova`)

Calcula l'OPc del joc de prova 1 de 3GPP TS 35.208 i el compara amb el que dona l'especificació:

| | Valor |
|---|---|
| K | `465b5ce8b199b49faa5f0a2ee238a6bc` |
| OP | `cdc202d5123e20f62b6d676ac72cb318` |
| OPc esperat | `cd63cb71954a9f4e48a5994e37a02baf` |

També es pot comprovar amb les claus de prova de UERANSIM de la pràctica 1:
K `8baf473f2f8fd09487cccbd7097c6862` i OP `11111111111111111111111111111111` donen
OPc `8e27b6af0e692e750f32667a3b14605d`.

## Què no fa

- No escriu res a la SIM: això ho fa `pySim-prog` (vegeu l'enunciat).
- No dona d'alta l'abonat al nucli: es fa a la WebUI.
