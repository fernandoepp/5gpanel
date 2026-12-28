# `gnb_plantilla.yml`: què és cada camp

Plantilla del fitxer de configuració de la gNB **ocudu** amb una **USRP B210**. Els camps marcats
amb `<-- OMPLE` estan buits: l'alumne els omple a l'estudi previ. La resta ja tenen el valor que cal.

ocudu llegeix el fitxer en arrencar (`sudo gnb -c gnb_grup_X.yml`): si falta un valor obligatori o
n'hi ha un de fora de rang, s'atura i diu quin camp és.

## Com es fa servir

1. A la màquina virtual del nucli (la plantilla la deixa `preparar_sim.sh` a `~/practica5g/`):

   ```bash
   cd ~/practica5g
   cp gnb_plantilla.yml gnb_grup_X.yml
   nano gnb_grup_X.yml
   ```

2. Es copia al PC de la ràdio (192.168.1.2) i s'hi engega la gNB:

   ```bash
   scp gnb_grup_X.yml alumne@192.168.1.2:
   ssh alumne@192.168.1.2
   sudo gnb -c gnb_grup_X.yml
   ```

   La gNB s'atura amb `Ctrl+C`.

## Camps

### `cu_cp.amf`: connexió amb el nucli (interfície N2)

| Camp | A omplir | Què és |
|---|---|---|
| `addrs` | Sí | IP on escolta l'AMF: la de la màquina virtual del nucli del grup (el port 38412/sctp està obert a la màquina des de la pràctica 1) |
| `port` | No | Port SCTP de l'NGAP (38412, estàndard) |
| `bind_addrs` | No | IP del PC de la ràdio, des d'on surt la connexió (192.168.1.2) |
| `supported_tracking_areas[].tac` | Sí | TAC: el mateix que el nucli (`TAC` al `.env`). Si no coincideix, l'AMF rebutja la gNB |
| `plmn_list[].plmn` | Sí | PLMN = MCC + MNC (5 o 6 xifres, entre cometes perquè no es llegeixi com a número i no es perdi el 0 inicial) |
| `tai_slice_support_list[].sst` | No | *Slice* que ofereix la gNB: 1 = eMBB (banda ampla), el que té el nucli per defecte |

### `ru_sdr`: la ràdio (USRP B210 amb el controlador UHD)

| Camp | A omplir | Què és |
|---|---|---|
| `device_driver` | No | `uhd`: controlador de les USRP d'Ettus Research |
| `device_args` | No | `type=b200` (família B200/B210) i mida de les cues USB |
| `srate` | Sí | Freqüència de mostreig en MHz. Ha de ser prou gran per a l'ample de banda del canal i la B210 té un límit pel bus USB |
| `otw_format` | No | Format de les mostres pel cable (`sc12`: 12 bits, menys trànsit USB que `sc16`) |
| `tx_gain`, `rx_gain` | Sí | Guany de transmissió i de recepció en dB, dins del rang de la B210 (pàgina d'Ettus) |

### `cell_cfg`: la cel·la 5G

| Camp | A omplir | Què és |
|---|---|---|
| `dl_arfcn` | Sí | NR-ARFCN de la freqüència central del canal (3GPP TS 38.104, apartat 5.4.2) |
| `band` | Sí | Banda NR que conté aquesta freqüència (n77, n78...). En TDD la pujada i la baixada fan servir la mateixa freqüència |
| `channel_bandwidth_MHz` | Sí | Ample de banda del canal en MHz (5, 10, 15, 20, 40...) |
| `common_scs` | Sí | Separació entre subportadores en kHz (15 o 30 en aquestes bandes) |
| `plmn`, `tac` | Sí | Els mateixos que a `cu_cp` |
| `pci` | Sí | *Physical Cell Identity* (0-1007): distingeix les cel·les que es veuen alhora. Es fa servir el número del grup |

### Altres blocs (ja omplerts)

- `expert_phy`: el rellotge intern de la B210 té un petit error de freqüència; l'estimador de canal
  de pujada el compensa.
- `metrics.autostart_stdout_metrics: true`: la gNB escriu una línia de mètriques per mòbil cada
  segon a la consola (la tecla `t` + Enter les amaga o les torna a mostrar).
- `log`: registre a `/tmp/gnb.log` del PC de la ràdio, amb l'NGAP i l'RRC a nivell `info`.
- `pcap`: captura dels missatges NGAP a `/tmp/gnb_ngap.pcap` del PC de la ràdio.

La plantilla parteix de l'exemple oficial d'ocudu `configs/gnb_rf_b200_tdd_n78_20mhz.yml`.
