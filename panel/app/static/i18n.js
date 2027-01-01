// FITXER GENERAT per scripts/i18n_genera.py: no l'editis a mà.
// i18n.js - idioma del panell: ES, EN o CAT (selector a dalt a la dreta).
// El panell està escrit en català; aquest fitxer tradueix el que es mostra (textos, title i
// placeholder, i els avisos confirm/alert) amb el diccionari de sota. El que no hi és es veu
// en català. Es genera amb scripts/i18n_genera.py: per afegir textos, edita panel/i18n/dict.py.
(() => {
  'use strict';
  const IDIOMES = { es: 'ES', en: 'EN', ca: 'CAT' };
  const COL = { es: 0, en: 1 };
  const D = {
"Panell 5G": [
"Panel 5G",
"5G Panel"
],
"Gestió de la xarxa privada": [
"Gestión de la red privada",
"Private network management"
],
"Estat": [
"Estado",
"Status"
],
"Paràmetres": [
"Parámetros",
"Parameters"
],
"Dispositius": [
"Dispositivos",
"Devices"
],
"Abonats i VoIP": [
"Abonados y VoIP",
"Subscribers and VoIP"
],
"Registres": [
"Registros",
"Logs"
],
"Còpies i auditoria": [
"Copias y auditoría",
"Backups and audit"
],
"Tema": [
"Tema",
"Theme"
],
"Tema fosc": [
"Tema oscuro",
"Dark theme"
],
"Tema clar": [
"Tema claro",
"Light theme"
],
"Canvia entre tema clar i fosc": [
"Cambia entre tema claro y oscuro",
"Switch between light and dark theme"
],
"Sortir": [
"Salir",
"Exit"
],
"Usuari": [
"Usuario",
"User"
],
"Contrasenya": [
"Contraseña",
"Password"
],
"Entrar": [
"Entrar",
"Log in"
],
"Versió {}": [
"Versión {}",
"Version {}"
],
"sessió caducada": [
"sesión caducada",
"session expired"
],
"error {}": [
"error {}",
"error {}"
],
"Error del panell ({}): {}. Envia aquest text a qui manté el panell.": [
"Error del panel ({}): {}. Envía este texto a quien mantiene el panel.",
"Panel error ({}): {}. Send this text to whoever maintains the panel."
],
"Cercant…": [
"Buscando…",
"Searching…"
],
"encara no": [
"todavía no",
"not yet"
],
"Desa": [
"Guardar",
"Save"
],
"Validar": [
"Validar",
"Validate"
],
"Desant…": [
"Guardando…",
"Saving…"
],
"Aplicant…": [
"Aplicando…",
"Applying…"
],
"Activant…": [
"Activando…",
"Enabling…"
],
"Aturant…": [
"Deteniendo…",
"Stopping…"
],
"Cancel·la": [
"Cancelar",
"Cancel"
],
"Tanca": [
"Cerrar",
"Close"
],
"Edita": [
"Editar",
"Edit"
],
"Esborra": [
"Borrar",
"Delete"
],
"Importa": [
"Importar",
"Import"
],
"Restaurar": [
"Restaurar",
"Restore"
],
"Actualitza": [
"Actualizar",
"Refresh"
],
"Aplicar": [
"Aplicar",
"Apply"
],
"Cerca": [
"Buscar",
"Search"
],
"Filtre": [
"Filtro",
"Filter"
],
"Detall": [
"Detalle",
"Detail"
],
"Resultat": [
"Resultado",
"Result"
],
"Acció": [
"Acción",
"Action"
],
"Hora": [
"Hora",
"Time"
],
"Tipus": [
"Tipo",
"Type"
],
"Equip": [
"Equipo",
"Device"
],
"Contenidor": [
"Contenedor",
"Container"
],
"Contenidors": [
"Contenedores",
"Containers"
],
"Components": [
"Componentes",
"Components"
],
"Sistema": [
"Sistema",
"System"
],
"Xarxa": [
"Red",
"Network"
],
"Font": [
"Fuente",
"Source"
],
"Manual": [
"Manual",
"Manual"
],
"Model": [
"Modelo",
"Model"
],
"Identitat": [
"Identidad",
"Identity"
],
"Auditoria": [
"Auditoría",
"Audit"
],
"Activat": [
"Activado",
"Enabled"
],
"Desactivat": [
"Desactivado",
"Disabled"
],
"Connectat": [
"Conectado",
"Connected"
],
"Desconnectat": [
"Desconectado",
"Disconnected"
],
"Desconegut": [
"Desconocido",
"Unknown"
],
"Desregistrat": [
"Desregistrado",
"Deregistered"
],
"Desregistres": [
"Desregistros",
"Deregistrations"
],
"Incomplet": [
"Incompleto",
"Incomplete"
],
"Enviat": [
"Enviado",
"Sent"
],
"Rebut": [
"Recibido",
"Received"
],
"Rebuigs": [
"Rechazos",
"Rejections"
],
"Alliberaments": [
"Liberaciones",
"Releases"
],
"Repara": [
"Reparar",
"Repair"
],
"Separa": [
"Separar",
"Separate"
],
"Velocitat": [
"Velocidad",
"Speed"
],
"Línies": [
"Líneas",
"Lines"
],
"En directe": [
"En directo",
"Live"
],
"Actualització automàtica": [
"Actualización automática",
"Auto refresh"
],
"Gràfics": [
"Gráficos",
"Charts"
],
"Espectre": [
"Espectro",
"Spectrum"
],
"Freqüència": [
"Frecuencia",
"Frequency"
],
"Banda": [
"Banda",
"Band"
],
"Baixada": [
"Bajada",
"Downlink"
],
"Pujada": [
"Subida",
"Uplink"
],
"Període": [
"Periodo",
"Period"
],
"Cel·la": [
"Celda",
"Cell"
],
"Ràdio": [
"Radio",
"Radio"
],
"Número": [
"Número",
"Number"
],
"Números": [
"Números",
"Numbers"
],
"Claus": [
"Claves",
"Keys"
],
"Interfície": [
"Interfaz",
"Interface"
],
"operació": [
"operación",
"operation"
],
"connectat": [
"conectado",
"connected"
],
"desconnectat": [
"desconectado",
"disconnected"
],
"aturat": [
"detenido",
"stopped"
],
"en marxa": [
"en marcha",
"running"
],
"associat": [
"asociado",
"associated"
],
"desassociat": [
"desasociado",
"not associated"
],
"activa": [
"activa",
"active"
],
"inactiu": [
"inactivo",
"inactive"
],
"desconegut": [
"desconocido",
"unknown"
],
"mai": [
"nunca",
"never"
],
"cap": [
"ninguno",
"none"
],
"sí": [
"sí",
"yes"
],
"sense dades": [
"sin datos",
"no data"
],
"amb errors": [
"con errores",
"with errors"
],
"acceptat": [
"aceptado",
"accepted"
],
"tancada": [
"cerrada",
"closed"
],
"correcte": [
"correcto",
"correct"
],
"correcta": [
"correcta",
"correct"
],
"administrador": [
"administrador",
"administrator"
],
"res": [
"nada",
"nothing"
],
"cap canvi": [
"ningún cambio",
"no change"
],
"per defecte": [
"por defecto",
"default"
],
"per defecte {}": [
"por defecto {}",
"default {}"
],
"fa {} s": [
"hace {} s",
"{} s ago"
],
"fa {} min": [
"hace {} min",
"{} min ago"
],
"fa {} h": [
"hace {} h",
"{} h ago"
],
"{} MHz": [
"{} MHz",
"{} MHz"
],
"{} dB": [
"{} dB",
"{} dB"
],
"Estat de la xarxa": [
"Estado de la red",
"Network status"
],
"Equips, contenidors i indicadors. S'actualitza cada 5 s.": [
"Equipos, contenedores e indicadores. Se actualiza cada 5 s.",
"Devices, containers and indicators. Refreshes every 5 s."
],
"Configuració de cada equip. Els canvis s'apliquen en recrear els serveis afectats.": [
"Configuración de cada equipo. Los cambios se aplican al recrear los servicios afectados.",
"Configuration of each device. Changes take effect when the affected services are recreated."
],
"Estacions base (gNodeB)": [
"Estaciones base (gNodeB)",
"Base stations (gNodeB)"
],
"gNodeB associats a l'AMF, cel·les, slices i dispositius connectats.": [
"gNodeB asociados al AMF, celdas, slices y dispositivos conectados.",
"gNodeBs associated with the AMF, cells, slices and connected devices."
],
"UPF (pla d'usuari)": [
"UPF (plano de usuario)",
"UPF (user plane)"
],
"On passen les dades dels mòbils: dins del core o en un altre PC que truca al core.": [
"Por donde pasan los datos de los móviles: dentro del core o en otro PC que llama al core.",
"Where the phones' data goes through: inside the core or on another PC that calls the core."
],
"Mòbils i mòdems vistos pel core: identitat, cel·la, sessions i incidències.": [
"Móviles y módems vistos por el core: identidad, celda, sesiones e incidencias.",
"Phones and modems seen by the core: identity, cell, sessions and incidents."
],
"Abonats i telefonia": [
"Abonados y telefonía",
"Subscribers and telephony"
],
"Targetes SIM donades d'alta al core i el seu número de telèfon VoIP.": [
"Tarjetas SIM dadas de alta en el core y su número de teléfono VoIP.",
"SIM cards registered in the core and their VoIP phone number."
],
"Importa CSV": [
"Importar CSV",
"Import CSV"
],
"Abonats 5G": [
"Abonados 5G",
"5G subscribers"
],
"Les claus K i OPc no es mostren si no les demanes. En editar, deixa-les en blanc per conservar-les. Els canvis s'apliquen al següent registre del mòbil.": [
"Las claves K y OPc no se muestran si no las pides. Al editar, déjalas en blanco para conservarlas. Los cambios se aplican en el siguiente registro del móvil.",
"The K and OPc keys are not shown unless you ask. When editing, leave them blank to keep them. Changes apply at the phone's next registration."
],
"Sortida dels contenidors i dels fitxers de registre permesos.": [
"Salida de los contenedores y de los ficheros de registro permitidos.",
"Output of the containers and of the allowed log files."
],
"Còpies de seguretat de la configuració i registre de totes les accions.": [
"Copias de seguridad de la configuración y registro de todas las acciones.",
"Configuration backups and a log of every action."
],
"Còpies de la configuració": [
"Copias de la configuración",
"Configuration backups"
],
"IMSI o número": [
"IMSI o número",
"IMSI or number"
],
"text o expressió regular": [
"texto o expresión regular",
"text or regular expression"
],
"Trobat per la cerca a la xarxa: certificat de la CA del panell vàlid per a aquesta IP": [
"Encontrado por la búsqueda en la red: certificado de la CA del panel válido para esta IP",
"Found by the network search: panel CA certificate valid for this IP"
],
"Definit a la configuració del panell": [
"Definido en la configuración del panel",
"Defined in the panel configuration"
],
"{} truca al core amb el seu certificat de la CA (ara des de {}{})": [
"{} llama al core con su certificado de la CA (ahora desde {}{})",
"{} calls the core with its CA certificate (now from {}{})"
],
"Les ràdios es connecten soles al core (port 9544) amb el certificat del codi d'emparellament: no cal saber-ne la IP. Ràdio nova: al core, sudo emparella-radio <nom>. PC amb UPF: sudo emparella-upf <nom>.": [
"Las radios se conectan solas al core (puerto 9544) con el certificado del código de emparejamiento: no hace falta saber su IP. Radio nueva: en el core, sudo emparella-radio <nombre>. PC con UPF: sudo emparella-upf <nombre>.",
"Radios connect to the core on their own (port 9544) with the pairing-code certificate: their IP is not needed. New radio: on the core, sudo emparella-radio <name>. PC with UPF: sudo emparella-upf <name>."
],
"No puc preguntar a {} quines ràdios té: {}": [
"No puedo preguntar a {} qué radios tiene: {}",
"Cannot ask {} which radios it has: {}"
],
"També cerca agents antics a {} (port {}). Darrera cerca: {}.": [
"También busca agentes antiguos en {} (puerto {}). Última búsqueda: {}.",
"Also looks for old agents in {} (port {}). Last search: {}."
],
"Equips gestionats": [
"Equipos gestionados",
"Managed devices"
],
"Agent no accessible: {}": [
"Agente no accesible: {}",
"Agent not reachable: {}"
],
"Des de": [
"Desde",
"Since"
],
"Arrenca tot": [
"Arrancar todo",
"Start all"
],
"Atura tot": [
"Detener todo",
"Stop all"
],
"Canvis pendents d'aplicar: {}": [
"Cambios pendientes de aplicar: {}",
"Changes pending to apply: {}"
],
"contenidor aturat": [
"contenedor detenido",
"container stopped"
],
"no definit en aquest equip": [
"no definido en este equipo",
"not defined on this device"
],
"només lectura: es canvia per terminal (sudo agent5g)": [
"solo lectura: se cambia por terminal (sudo agent5g)",
"read-only: changed from the terminal (sudo agent5g)"
],
"només lectura en aquest equip": [
"solo lectura en este equipo",
"read-only on this device"
],
"{} (no vàlid aquí)": [
"{} (no válido aquí)",
"{} (not valid here)"
],
"Tria la banda i pica la freqüència central al dibuix.": [
"Elige la banda y pulsa la frecuencia central en el dibujo.",
"Choose the band and click the centre frequency on the drawing."
],
"n{} no és al selector ({}).": [
"n{} no está en el selector ({}).",
"n{} is not in the selector ({})."
],
"Banda n{}, canal a {} MHz": [
"Banda n{}, canal en {} MHz",
"Band n{}, channel at {} MHz"
],
"Pujada (UL) {}–{}": [
"Subida (UL) {}–{}",
"Uplink (UL) {}–{}"
],
"Baixada (DL) {}–{} · pica aquí": [
"Bajada (DL) {}–{} · pulsa aquí",
"Downlink (DL) {}–{} · click here"
],
"n{} TDD {}–{} (baixada i pujada a la mateixa freqüència) · pica aquí": [
"n{} TDD {}–{} (bajada y subida en la misma frecuencia) · pulsa aquí",
"n{} TDD {}–{} (downlink and uplink on the same frequency) · click here"
],
"Baixada {} MHz ({}–{}) · pujada {} MHz": [
"Bajada {} MHz ({}–{}) · subida {} MHz",
"Downlink {} MHz ({}–{}) · uplink {} MHz"
],
"{} MHz (separació dúplex de n{}) i el mòbil hi transmet sol.": [
"{} MHz (separación dúplex de n{}) y el móvil transmite ahí solo.",
"{} MHz (duplex spacing of n{}) and the phone transmits there on its own."
],
"Canal {}–{} MHz. En TDD la pujada i la baixada fan servir aquesta mateixa freqüència, alternant en el temps (patró TDD).": [
"Canal {}–{} MHz. En TDD la subida y la bajada usan esta misma frecuencia, alternando en el tiempo (patrón TDD).",
"Channel {}–{} MHz. In TDD uplink and downlink use this same frequency, alternating in time (TDD pattern)."
],
"Freqüència central (MHz)": [
"Frecuencia central (MHz)",
"Centre frequency (MHz)"
],
"(ajustada al raster: {} MHz)": [
"(ajustada al raster: {} MHz)",
"(snapped to raster: {} MHz)"
],
"· SCS {} kHz": [
"· SCS {} kHz",
"· SCS {} kHz"
],
"Període (slots)": [
"Periodo (slots)",
"Period (slots)"
],
"Slots de baixada": [
"Slots de bajada",
"Downlink slots"
],
"Símbols DL a l'slot especial": [
"Símbolos DL en el slot especial",
"DL symbols in the special slot"
],
"Slots de pujada": [
"Slots de subida",
"Uplink slots"
],
"Símbols UL a l'slot especial": [
"Símbolos UL en el slot especial",
"UL symbols in the special slot"
],
"Flexible (sense ús)": [
"Flexible (sin uso)",
"Flexible (unused)"
],
"Especial: {} DL · {} guarda · {} UL": [
"Especial: {} DL · {} guarda · {} UL",
"Special: {} DL · {} guard · {} UL"
],
"Slot {}: {}": [
"Slot {}: {}",
"Slot {}: {}"
],
"La configuració del gNB ja té un patró TDD definit manualment: el panell no el modifica.": [
"La configuración del gNB ya tiene un patrón TDD definido a mano: el panel no lo modifica.",
"The gNB configuration already has a manually defined TDD pattern: the panel does not modify it."
],
"Patró personalitzat actiu.": [
"Patrón personalizado activo.",
"Custom pattern active."
],
"Desactivat: el gNB fa servir el patró TDD per defecte.": [
"Desactivado: el gNB usa el patrón TDD por defecto.",
"Disabled: the gNB uses the default TDD pattern."
],
"Desat amb còpia de seguretat. Recrea el gNB (Aplicar canvis) perquè tingui efecte.": [
"Guardado con copia de seguridad. Recrea el gNB (Aplicar cambios) para que tenga efecto.",
"Saved with a backup. Recreate the gNB (Apply changes) for it to take effect."
],
"Patró TDD personalitzat": [
"Patrón TDD personalizado",
"Custom TDD pattern"
],
"Banda n{} · SCS {} kHz. Defineix quants slots i símbols de cada trama són de baixada i de pujada.": [
"Banda n{} · SCS {} kHz. Define cuántos slots y símbolos de cada trama son de bajada y de subida.",
"Band n{} · SCS {} kHz. Defines how many slots and symbols of each frame are downlink and uplink."
],
"Segon PLMN al core": [
"Segundo PLMN en el core",
"Second PLMN on the core"
],
"Segon PLMN a la cel·la": [
"Segundo PLMN en la celda",
"Second PLMN on the cell"
],
"MCC del segon PLMN": [
"MCC del segundo PLMN",
"MCC of the second PLMN"
],
"MNC del segon PLMN": [
"MNC del segundo PLMN",
"MNC of the second PLMN"
],
"Segon PLMN (MCC + MNC)": [
"Segundo PLMN (MCC + MNC)",
"Second PLMN (MCC + MNC)"
],
"Configuració incompleta: desa (activat o desactivat) per deixar-la coherent.": [
"Configuración incompleta: guarda (activado o desactivado) para dejarla coherente.",
"Incomplete configuration: save (enabled or disabled) to make it consistent."
],
"Només el PLMN {}.": [
"Solo el PLMN {}.",
"Only PLMN {}."
],
"Desat amb còpia de seguretat de cada fitxer. Recrea {} (Aplicar canvis) perquè tingui efecte.": [
"Guardado con copia de seguridad de cada fichero. Recrea {} (Aplicar cambios) para que tenga efecto.",
"Saved with a backup of each file. Recreate {} (Apply changes) for it to take effect."
],
"No hi havia res a canviar.": [
"No había nada que cambiar.",
"There was nothing to change."
],
"Fa que l'AMF i l'NRF acceptin un segon PLMN (MOCN): xarxa compartida amb dos identificadors d'operador.": [
"Hace que el AMF y el NRF acepten un segundo PLMN (MOCN): red compartida con dos identificadores de operador.",
"Makes the AMF and NRF accept a second PLMN (MOCN): a shared network with two operator identifiers."
],
"La cel·la anuncia també el segon PLMN, perquè s'hi puguin connectar SIM de tots dos operadors.": [
"La celda anuncia también el segundo PLMN, para que se puedan conectar SIM de ambos operadores.",
"The cell also broadcasts the second PLMN, so SIMs from both operators can connect."
],
"Símbols de baixada": [
"Símbolos de bajada",
"Downlink symbols"
],
"Símbols de pujada": [
"Símbolos de subida",
"Uplink symbols"
],
"Segon PLMN": [
"Segundo PLMN",
"Second PLMN"
],
"IP del core": [
"IP del core",
"Core IP"
],
"ARFCN de baixada": [
"ARFCN de bajada",
"Downlink ARFCN"
],
"Espaiat de subportadora": [
"Espaciado de subportadora",
"Subcarrier spacing"
],
"Taxa de mostreig": [
"Tasa de muestreo",
"Sample rate"
],
"Desat (còpia de seguretat {}).": [
"Guardado (copia de seguridad {}).",
"Saved (backup {})."
],
"No hi ha canvis.": [
"No hay cambios.",
"No changes."
],
"Valors vàlids.": [
"Valores válidos.",
"Valid values."
],
"No has canviat res.": [
"No has cambiado nada.",
"You haven't changed anything."
],
"Aplicar canvis (recrear serveis)": [
"Aplicar cambios (recrear servicios)",
"Apply changes (recreate services)"
],
"Cap servei pendent de recrear. Si cal, tria'ls a mà.": [
"Ningún servicio pendiente de recrear. Si hace falta, elígelos a mano.",
"No service pending recreation. If needed, pick them by hand."
],
"fitxer {}": [
"fichero {}",
"file {}"
],
"Ràdio (gNB ocudu + USRP B210)": [
"Radio (gNB ocudu + USRP B210)",
"Radio (ocudu gNB + USRP B210)"
],
"IP del core (AMF)": [
"IP del core (AMF)",
"Core IP (AMF)"
],
"IP del gNB": [
"IP del gNB",
"gNB IP"
],
"Banda NR": [
"Banda NR",
"NR band"
],
"Ample de banda (MHz)": [
"Ancho de banda (MHz)",
"Bandwidth (MHz)"
],
"Espaiat de subportadora (kHz)": [
"Espaciado de subportadora (kHz)",
"Subcarrier spacing (kHz)"
],
"Taxa de mostreig (MHz)": [
"Tasa de muestreo (MHz)",
"Sample rate (MHz)"
],
"Guany TX (dB)": [
"Ganancia TX (dB)",
"TX gain (dB)"
],
"Guany RX (dB)": [
"Ganancia RX (dB)",
"RX gain (dB)"
],
"Identificador físic de cel·la (PCI)": [
"Identificador físico de celda (PCI)",
"Physical cell identifier (PCI)"
],
"Antenes de baixada (DL)": [
"Antenas de bajada (DL)",
"Downlink antennas (DL)"
],
"Antenes de pujada (UL)": [
"Antenas de subida (UL)",
"Uplink antennas (UL)"
],
"PLMN (MCC + MNC)": [
"PLMN (MCC + MNC)",
"PLMN (MCC + MNC)"
],
"Codi d'àrea (TAC)": [
"Código de área (TAC)",
"Area code (TAC)"
],
"Core 5G (Open5GS)": [
"Core 5G (Open5GS)",
"5G core (Open5GS)"
],
"Codi de país (MCC)": [
"Código de país (MCC)",
"Country code (MCC)"
],
"Codi de xarxa (MNC)": [
"Código de red (MNC)",
"Network code (MNC)"
],
"IP del core (host)": [
"IP del core (host)",
"Core IP (host)"
],
"Es canvia per terminal al core: sudo agent5g > Canviar la IP del core (regenera els certificats i reinicia el core amb la IP nova)": [
"Se cambia por terminal en el core: sudo agent5g > Cambiar la IP del core (regenera los certificados y reinicia el core con la IP nueva)",
"Changed from the terminal on the core: sudo agent5g > Change the core IP (regenerates the certificates and restarts the core with the new IP)"
],
"IP anunciada per l'UPF (N3)": [
"IP anunciada por el UPF (N3)",
"IP advertised by the UPF (N3)"
],
"Va amb la IP del core: es canvia per terminal al core amb sudo agent5g": [
"Va con la IP del core: se cambia por terminal en el core con sudo agent5g",
"Follows the core IP: changed from the terminal on the core with sudo agent5g"
],
"Nom de la xarxa (el que mostra el mòbil)": [
"Nombre de la red (el que muestra el móvil)",
"Network name (shown on the phone)"
],
"1-32 caràcters: lletres sense accents, xifres, espai, punt o guió (sense espai al principi ni al final)": [
"1-32 caracteres: letras sin acentos, cifras, espacio, punto o guion (sin espacio al principio ni al final)",
"1-32 characters: unaccented letters, digits, space, dot or hyphen (no leading or trailing space)"
],
"Codis d'àrea acceptats (TAC, separats per comes)": [
"Códigos de área aceptados (TAC, separados por comas)",
"Accepted area codes (TAC, comma-separated)"
],
"gNB connectats a l'AMF": [
"gNB conectados al AMF",
"gNBs connected to the AMF"
],
"UE registrats (AMF)": [
"UE registrados (AMF)",
"Registered UEs (AMF)"
],
"Sessions PDU (SMF)": [
"Sesiones PDU (SMF)",
"PDU sessions (SMF)"
],
"Sessions UPF": [
"Sesiones UPF",
"UPF sessions"
],
"PFCP amb l'SMF": [
"PFCP con el SMF",
"PFCP with the SMF"
],
"N2 amb l'AMF": [
"N2 con el AMF",
"N2 with the AMF"
],
"Té context radio actiu amb el gNB ara mateix": [
"Tiene contexto radio activo con el gNB ahora mismo",
"Has an active radio context with the gNB right now"
],
"Connectat (en repòs)": [
"Conectado (en reposo)",
"Connected (idle)"
],
"Registrat al core; sense trànsit ara mateix (CM-IDLE). Es reactiva sol quan cal.": [
"Registrado en el core; sin tráfico ahora mismo (CM-IDLE). Se reactiva solo cuando hace falta.",
"Registered with the core; no traffic right now (CM-IDLE). Reactivates on its own when needed."
],
"S'ha desregistrat o el core l'ha donat de baixa": [
"Se ha desregistrado o el core lo ha dado de baja",
"It deregistered or the core removed it"
],
"UE desconegut": [
"UE desconocido",
"Unknown UE"
],
"{}····{} (emmascarat)": [
"{}····{} (enmascarado)",
"{}····{} (masked)"
],
"Masked IMEISV de l'NGAP: els dígits 11-14 no s'envien, però el TAC (8 primers) sí": [
"Masked IMEISV del NGAP: los dígitos 11-14 no se envían, pero el TAC (8 primeros) sí",
"NGAP masked IMEISV: digits 11-14 are not sent, but the TAC (first 8) is"
],
"TAC {} (afegeix-lo a tac.csv)": [
"TAC {} (añádelo a tac.csv)",
"TAC {} (add it to tac.csv)"
],
"Tret del User-Agent HTTP o SIP (REGISTER d'IMS) del mòbil; el nom comercial ve de config/models.csv": [
"Sacado del User-Agent HTTP o SIP (REGISTER de IMS) del móvil; el nombre comercial viene de config/models.csv",
"Taken from the phone's HTTP or SIP User-Agent (IMS REGISTER); the commercial name comes from config/models.csv"
],
"Del TAC {} de l'IMEI{}{}": [
"Del TAC {} del IMEI{}{}",
"From TAC {} of the IMEI{}{}"
],
"no en té": [
"no tiene",
"none"
],
"Un mòbil 5G no fa servir Ethernet/Wi-Fi cap al core: la sessió PDU és IP pura i no hi viatja cap MAC. Les MAC de les captures són del gNB i del core. L'identificador de maquinari equivalent és l'IMEI.": [
"Un móvil 5G no usa Ethernet/Wi-Fi hacia el core: la sesión PDU es IP pura y no viaja ninguna MAC. Las MAC de las capturas son del gNB y del core. El identificador de hardware equivalente es el IMEI.",
"A 5G phone doesn't use Ethernet/Wi-Fi towards the core: the PDU session is pure IP and no MAC travels in it. The MACs in the captures belong to the gNB and the core. The equivalent hardware identifier is the IMEI."
],
"Anteriors: {}": [
"Anteriores: {}",
"Previous: {}"
],
"Xifrat NAS": [
"Cifrado NAS",
"NAS ciphering"
],
"sí ({})": [
"sí ({})",
"yes ({})"
],
"no ({})": [
"no ({})",
"no ({})"
],
"Estat a l'AMF": [
"Estado en el AMF",
"State in the AMF"
],
"Últim registre": [
"Último registro",
"Last registration"
],
"Vist per últim cop": [
"Visto por última vez",
"Last seen"
],
"Sessions PDU": [
"Sesiones PDU",
"PDU sessions"
],
"activa (en repòs)": [
"activa (en reposo)",
"active (idle)"
],
"Cap sessió vista.": [
"Ninguna sesión vista.",
"No sessions seen."
],
"Paging fallit": [
"Paging fallido",
"Failed paging"
],
"Auth fallides": [
"Auth fallidas",
"Failed auth"
],
"IPs anteriors:": [
"IPs anteriores:",
"Previous IPs:"
],
"User-Agents HTTP vistos ({})": [
"User-Agents HTTP vistos ({})",
"HTTP User-Agents seen ({})"
],
"Activitat recent ({})": [
"Actividad reciente ({})",
"Recent activity ({})"
],
"×{} (fins {})": [
"×{} (hasta {})",
"×{} (until {})"
],
"Font: estat en viu de l'AMF i l'SMF ({}); historial dels logs ({}). Actualitzat {}.": [
"Fuente: estado en vivo del AMF y el SMF ({}); historial de los logs ({}). Actualizado {}.",
"Source: live state of the AMF and SMF ({}); log history ({}). Updated {}."
],
"L'AMF no té cap dispositiu ara mateix.": [
"El AMF no tiene ningún dispositivo ahora mismo.",
"The AMF has no devices right now."
],
"{} dispositius ·": [
"{} dispositivos ·",
"{} devices ·"
],
"{} connectats": [
"{} conectados",
"{} connected"
],
"({} en repòs)": [
"({} en reposo)",
"({} idle)"
],
"{} desregistrats": [
"{} desregistrados",
"{} deregistered"
],
"· carregant l'historial…": [
"· cargando el historial…",
"· loading history…"
],
"{} de {} ({} %)": [
"{} de {} ({} %)",
"{} of {} ({} %)"
],
"cap bloc": [
"ningún bloque",
"no blocks"
],
"Qualitat del canal que informa el mòbil (0–15). Com més alt, millor canal i més velocitat possible. Per sota de 6 el canal és dolent.": [
"Calidad del canal que informa el móvil (0–15). Cuanto más alto, mejor canal y más velocidad posible. Por debajo de 6 el canal es malo.",
"Channel quality reported by the phone (0–15). Higher means a better channel and more possible speed. Below 6 the channel is poor."
],
"Velocitat de baixada (gNB → mòbil) lliurada correctament en l'últim segon": [
"Velocidad de bajada (gNB → móvil) entregada correctamente en el último segundo",
"Downlink speed (gNB → phone) delivered correctly in the last second"
],
"Velocitat de pujada (mòbil → gNB) rebuda correctament en l'últim segon": [
"Velocidad de subida (móvil → gNB) recibida correctamente en el último segundo",
"Uplink speed (phone → gNB) received correctly in the last second"
],
"Relació senyal/soroll del que rep el gNB del mòbil. Per sobre de 20 dB és molt bona; per sota de 5 dB, dolenta.": [
"Relación señal/ruido de lo que recibe el gNB del móvil. Por encima de 20 dB es muy buena; por debajo de 5 dB, mala.",
"Signal-to-noise ratio of what the gNB receives from the phone. Above 20 dB is very good; below 5 dB, poor."
],
"Modulació de baixada / pujada (0–28). Més alt = més bits per símbol.": [
"Modulación de bajada / subida (0–28). Más alto = más bits por símbolo.",
"Downlink / uplink modulation (0–28). Higher = more bits per symbol."
],
"Blocs de baixada que s'han hagut de repetir en l'últim segon. Per sobre del 10 % el canal va just.": [
"Bloques de bajada que se han tenido que repetir en el último segundo. Por encima del 10 % el canal va justo.",
"Downlink blocks that had to be repeated in the last second. Above 10 % the channel is marginal."
],
"Capes MIMO (RI)": [
"Capas MIMO (RI)",
"MIMO layers (RI)"
],
"baixada {} · pujada {}": [
"bajada {} · subida {}",
"downlink {} · uplink {}"
],
"Rank Indicator: quants fluxos de dades en paral·lel admet el canal. 1 = sense MIMO; 2 = MIMO 2x2 (cal TX_ANTENA/RX_ANTENA a 2). Si surt amb decimals és la mitjana de l'últim segon.": [
"Rank Indicator: cuántos flujos de datos en paralelo admite el canal. 1 = sin MIMO; 2 = MIMO 2x2 (hace falta TX_ANTENA/RX_ANTENA a 2). Si sale con decimales es la media del último segundo.",
"Rank Indicator: how many parallel data streams the channel supports. 1 = no MIMO; 2 = 2x2 MIMO (needs TX_ANTENA/RX_ANTENA set to 2). Decimals mean the average over the last second."
],
"Modulació (MCS)": [
"Modulación (MCS)",
"Modulation (MCS)"
],
"Esquema de modulació i codificació (0–27 o 28). Més alt = més bits per símbol; el gNB l'adapta segons el CQI i els errors.": [
"Esquema de modulación y codificación (0–27 o 28). Más alto = más bits por símbolo; el gNB lo adapta según el CQI y los errores.",
"Modulation and coding scheme (0–27 or 28). Higher = more bits per symbol; the gNB adapts it to the CQI and the errors."
],
"Blocs repetits ↓": [
"Bloques repetidos ↓",
"Repeated blocks ↓"
],
"Blocs de baixada que el mòbil no ha pogut descodificar a la primera (HARQ KO) en l'últim segon. Per sobre del 10 % el canal va just.": [
"Bloques de bajada que el móvil no ha podido descodificar a la primera (HARQ KO) en el último segundo. Por encima del 10 % el canal va justo.",
"Downlink blocks the phone could not decode on the first try (HARQ KO) in the last second. Above 10 % the channel is marginal."
],
"Blocs repetits ↑": [
"Bloques repetidos ↑",
"Repeated blocks ↑"
],
"Blocs de pujada que el gNB no ha pogut descodificar (CRC KO) en l'últim segon.": [
"Bloques de subida que el gNB no ha podido descodificar (CRC KO) en el último segundo.",
"Uplink blocks the gNB could not decode (CRC KO) in the last second."
],
"SNR de pujada": [
"SNR de subida",
"Uplink SNR"
],
"Relació senyal/soroll del que rep el gNB del mòbil (canal de dades PUSCH). Per sobre de 20 dB és molt bona; per sota de 5 dB, dolenta.": [
"Relación señal/ruido de lo que recibe el gNB del móvil (canal de datos PUSCH). Por encima de 20 dB es muy buena; por debajo de 5 dB, mala.",
"Signal-to-noise ratio of what the gNB receives from the phone (PUSCH data channel). Above 20 dB is very good; below 5 dB, poor."
],
"RSRP de pujada": [
"RSRP de subida",
"Uplink RSRP"
],
"Potència dels senyals de referència del mòbil tal com arriben al gNB. És relativa (escala digital de l'SDR, no calibrada en dBm): serveix per comparar, no com a valor absolut.": [
"Potencia de las señales de referencia del móvil tal como llegan al gNB. Es relativa (escala digital del SDR, no calibrada en dBm): sirve para comparar, no como valor absoluto.",
"Power of the phone's reference signals as they reach the gNB. It is relative (SDR digital scale, not calibrated in dBm): useful for comparing, not as an absolute value."
],
"Avançament (TA)": [
"Avance (TA)",
"Timing advance (TA)"
],
"{} ns (≈ {} m)": [
"{} ns (≈ {} m)",
"{} ns (≈ {} m)"
],
"Timing Advance: quant s'ha d'avançar el mòbil perquè el senyal arribi a temps. La distància és aproximada (llum: 0,15 m per ns d'anada i tornada) i a pocs metres no és fiable.": [
"Timing Advance: cuánto se tiene que adelantar el móvil para que la señal llegue a tiempo. La distancia es aproximada (luz: 0,15 m por ns de ida y vuelta) y a pocos metros no es fiable.",
"Timing Advance: how much the phone must transmit early for the signal to arrive on time. The distance is approximate (light: 0.15 m per round-trip ns) and unreliable at a few metres."
],
"Marge de potència": [
"Margen de potencia",
"Power headroom"
],
"Power Headroom: quanta potència li queda al mòbil abans d'arribar al màxim. Negatiu = ja transmet al màxim.": [
"Power Headroom: cuánta potencia le queda al móvil antes de llegar al máximo. Negativo = ya transmite al máximo.",
"Power Headroom: how much power the phone has left before reaching its maximum. Negative = already transmitting at maximum."
],
"deduït (és l'únic mòbil connectat a aquest gNB)": [
"deducido (es el único móvil conectado a este gNB)",
"inferred (it is the only phone connected to this gNB)"
],
"pel log del gNB": [
"por el log del gNB",
"from the gNB log"
],
"RNTI {} · {} · associat {} · fa {} s": [
"RNTI {} · {} · asociado {} · hace {} s",
"RNTI {} · {} · associated {} · {} s ago"
],
"Del planificador del gNB (ocudu), cada segon. No hi ha RSRP/RSSI de baixada per mòbil: el gNB no el mesura.": [
"Del planificador del gNB (ocudu), cada segundo. No hay RSRP/RSSI de bajada por móvil: el gNB no lo mide.",
"From the gNB scheduler (ocudu), every second. There is no per-phone downlink RSRP/RSSI: the gNB does not measure it."
],
"Gràfics dels últims 5 minuts": [
"Gráficos de los últimos 5 minutos",
"Charts for the last 5 minutes"
],
"Encara no hi ha cap mostra de ràdio d'aquest mòbil": [
"Todavía no hay ninguna muestra de radio de este móvil",
"No radio samples from this phone yet"
],
"Qualitat del canal (CQI)": [
"Calidad del canal (CQI)",
"Channel quality (CQI)"
],
"Blocs repetits": [
"Bloques repetidos",
"Repeated blocks"
],
"RSRP de pujada (relatiu)": [
"RSRP de subida (relativo)",
"Uplink RSRP (relative)"
],
"{}, últims 5 minuts": [
"{}, últimos 5 minutos",
"{}, last 5 minutes"
],
"Últims 5 minuts · {} mostres (una per segon) · els forats són estones sense connexió de ràdio (repòs).": [
"Últimos 5 minutos · {} muestras (una por segundo) · los huecos son ratos sin conexión de radio (reposo).",
"Last 5 minutes · {} samples (one per second) · gaps are periods without a radio connection (idle)."
],
"Ara mateix no té connexió de ràdio (en repòs o desconnectat): es mostra el que s'ha vist abans.": [
"Ahora mismo no tiene conexión de radio (en reposo o desconectado): se muestra lo que se ha visto antes.",
"No radio connection right now (idle or disconnected): showing what was seen before."
],
"Encara no hi ha mostres.": [
"Todavía no hay muestras.",
"No samples yet."
],
"Ràdio · {}": [
"Radio · {}",
"Radio · {}"
],
"En repòs: el gNB no el té connectat ara mateix, no hi ha mètriques.": [
"En reposo: el gNB no lo tiene conectado ahora mismo, no hay métricas.",
"Idle: the gNB doesn't have it connected right now, no metrics."
],
"Sense connexió de ràdio.": [
"Sin conexión de radio.",
"No radio connection."
],
"Carregant les mètriques de ràdio…": [
"Cargando las métricas de radio…",
"Loading radio metrics…"
],
"El gNB té {} connexió(ns) de ràdio sense mòbil associat:": [
"El gNB tiene {} conexión(es) de radio sin móvil asociado:",
"The gNB has {} radio connection(s) with no associated phone:"
],
"Cap equip amb AMF accessible.": [
"Ningún equipo con AMF accesible.",
"No device with a reachable AMF."
],
"Llegint l'estat de l'AMF i l'SMF…": [
"Leyendo el estado del AMF y el SMF…",
"Reading the AMF and SMF state…"
],
"No s'ha pogut carregar l'historial: {}": [
"No se ha podido cargar el historial: {}",
"Could not load the history: {}"
],
"Associació SCTP (N2) oberta amb l'AMF": [
"Asociación SCTP (N2) abierta con el AMF",
"SCTP association (N2) open with the AMF"
],
"Connectat (probable)": [
"Conectado (probable)",
"Connected (probably)"
],
"L'últim NG Setup va anar bé; el log de l'AMF no arriba tan enrere": [
"El último NG Setup fue bien; el log del AMF no llega tan atrás",
"The last NG Setup went fine; the AMF log doesn't go back that far"
],
"gNB local ({})": [
"gNB local ({})",
"Local gNB ({})"
],
"Connectat des de": [
"Conectado desde",
"Connected since"
],
"Últim canvi": [
"Último cambio",
"Last change"
],
"Últim NG Setup": [
"Último NG Setup",
"Last NG Setup"
],
"Connexions / talls": [
"Conexiones / cortes",
"Connections / drops"
],
"UEs connectats": [
"UEs conectados",
"Connected UEs"
],
"Identitat (NG Setup)": [
"Identidad (NG Setup)",
"Identity (NG Setup)"
],
"Estat N2": [
"Estado N2",
"N2 state"
],
"Configuració del gNB": [
"Configuración del gNB",
"gNB configuration"
],
"{} MHz (ARFCN {})": [
"{} MHz (ARFCN {})",
"{} MHz (ARFCN {})"
],
"Banda / ample": [
"Banda / ancho",
"Band / width"
],
"Guanys TX / RX": [
"Ganancias TX / RX",
"TX / RX gains"
],
"Antenes DL / UL": [
"Antenas DL / UL",
"DL / UL antennas"
],
"cel·la {}": [
"celda {}",
"cell {}"
],
"Activitat ({})": [
"Actividad ({})",
"Activity ({})"
],
"Font: estat en viu de l'AMF ({}); historial del log ({}).": [
"Fuente: estado en vivo del AMF ({}); historial del log ({}).",
"Source: live AMF state ({}); log history ({})."
],
"L'AMF diu que té {} gNB.": [
"El AMF dice que tiene {} gNB.",
"The AMF says it has {} gNB."
],
"Actualitzat {}.": [
"Actualizado {}.",
"Updated {}."
],
"L'AMF no té cap gNB connectat ara mateix.": [
"El AMF no tiene ningún gNB conectado ahora mismo.",
"The AMF has no gNB connected right now."
],
"{} regles PCC (es conserven)": [
"{} reglas PCC (se conservan)",
"{} PCC rules (kept)"
],
"Treu el slice": [
"Quitar el slice",
"Remove the slice"
],
"Nou abonat": [
"Nuevo abonado",
"New subscriber"
],
"Edita {}": [
"Editar {}",
"Edit {}"
],
"Número de telèfon (MSISDN)": [
"Número de teléfono (MSISDN)",
"Phone number (MSISDN)"
],
"opcional; amb VoIP actiu, permet trucar": [
"opcional; con VoIP activo, permite llamar",
"optional; with VoIP enabled, allows calls"
],
"Mostra K i OPc (queda registrat a l'auditoria)": [
"Mostrar K y OPc (queda registrado en la auditoría)",
"Show K and OPc (recorded in the audit log)"
],
"Aquest abonat té OP (no OPc): {}": [
"Este abonado tiene OP (no OPc): {}",
"This subscriber has OP (not OPc): {}"
],
"Claus carregades": [
"Claves cargadas",
"Keys loaded"
],
"Mostra claus": [
"Mostrar claves",
"Show keys"
],
"(sense canvis)": [
"(sin cambios)",
"(unchanged)"
],
"falta!": [
"¡falta!",
"missing!"
],
"ara té OP": [
"ahora tiene OP",
"now has OP"
],
"AMBR de l'UE:": [
"AMBR del UE:",
"UE AMBR:"
],
"Dona d'alta": [
"Dar de alta",
"Add"
],
"{} desat.{}": [
"{} guardado.{}",
"{} saved.{}"
],
"Esborrar l'abonat {}?": [
"¿Borrar el abonado {}?",
"Delete subscriber {}?"
],
"També se li treurà el número VoIP {}.": [
"También se le quitará el número VoIP {}.",
"Their VoIP number {} will also be removed."
],
"No es pot desfer (les K/OPc no es poden recuperar).": [
"No se puede deshacer (las K/OPc no se pueden recuperar).",
"This cannot be undone (K/OPc cannot be recovered)."
],
"Cap coincidència.": [
"Ninguna coincidencia.",
"No matches."
],
"No hi ha cap abonat.": [
"No hay ningún abonado.",
"There are no subscribers."
],
"{} de {} abonats": [
"{} de {} abonados",
"{} of {} subscribers"
],
"Slices i DNN": [
"Slices y DNN",
"Slices and DNN"
],
"— tria l'abonat —": [
"— elige el abonado —",
"— choose the subscriber —"
],
"p. ex. 1003": [
"p. ej. 1003",
"e.g. 1003"
],
"Configurant {} ↔ {} a Open5GS i PyHSS…": [
"Configurando {} ↔ {} en Open5GS y PyHSS…",
"Configuring {} ↔ {} in Open5GS and PyHSS…"
],
"Fet: {} té el número {}. El mòbil l'agafa al proper registre IMS (mode avió i tornar).": [
"Hecho: {} tiene el número {}. El móvil lo coge en el próximo registro IMS (modo avión y volver).",
"Done: {} has number {}. The phone picks it up at the next IMS registration (airplane mode on and off)."
],
"Assigna número": [
"Asignar número",
"Assign number"
],
"Desa el número i torna a sincronitzar claus, APN i DNN ims": [
"Guarda el número y vuelve a sincronizar claves, APN y DNN ims",
"Saves the number and re-syncs keys, APN and the ims DNN"
],
"Treure el número {} a {}? L'abonat 5G es manté.": [
"¿Quitar el número {} a {}? El abonado 5G se mantiene.",
"Remove number {} from {}? The 5G subscriber is kept."
],
"Treu VoIP": [
"Quitar VoIP",
"Remove VoIP"
],
"Números de telèfon": [
"Números de teléfono",
"Phone numbers"
],
"Domini IMS {}. Un abonat amb número de telèfon queda donat d'alta per trucar:": [
"Dominio IMS {}. Un abonado con número de teléfono queda dado de alta para llamar:",
"IMS domain {}. A subscriber with a phone number is set up to make calls:"
],
"en desar-lo a la llista d'abonats es configura sol. També pots assignar-ne un aquí.": [
"al guardarlo en la lista de abonados se configura solo. También puedes asignar uno aquí.",
"saving it in the subscriber list configures it automatically. You can also assign one here."
],
"Últim registre IMS": [
"Último registro IMS",
"Last IMS registration"
],
"Cap abonat amb número VoIP encara.": [
"Ningún abonado con número VoIP todavía.",
"No subscriber with a VoIP number yet."
],
"Servei VoIP: {}": [
"Servicio VoIP: {}",
"VoIP service: {}"
],
"Aturar el servei VoIP? Les trucades deixaran de funcionar; els abonats i els números es conserven.": [
"¿Detener el servicio VoIP? Las llamadas dejarán de funcionar; los abonados y los números se conservan.",
"Stop the VoIP service? Calls will stop working; subscribers and numbers are kept."
],
"Activar el servei VoIP? Es desplegaran els contenidors IMS (pot trigar uns minuts si cal baixar imatges). El core 5G no s'atura.": [
"¿Activar el servicio VoIP? Se desplegarán los contenedores IMS (puede tardar unos minutos si hay que bajar imágenes). El core 5G no se detiene.",
"Enable the VoIP service? The IMS containers will be deployed (may take a few minutes if images need downloading). The 5G core keeps running."
],
"Aquesta instal·lació del core no inclou la definició IMS ({}): cal la versió del core amb VoIP.": [
"Esta instalación del core no incluye la definición IMS ({}): hace falta la versión del core con VoIP.",
"This core installation doesn't include the IMS definition ({}): the core version with VoIP is needed."
],
"Falten carpetes de configuració IMS: {}.": [
"Faltan carpetas de configuración IMS: {}.",
"IMS configuration folders are missing: {}."
],
"Servei de telefonia (VoIP / IMS)": [
"Servicio de telefonía (VoIP / IMS)",
"Telephony service (VoIP / IMS)"
],
"Desplega Kamailio (P/I/S-CSCF), PyHSS, MySQL, DNS i RTPengine al costat del core 5G, sense aturar-lo.": [
"Despliega Kamailio (P/I/S-CSCF), PyHSS, MySQL, DNS y RTPengine junto al core 5G, sin detenerlo.",
"Deploys Kamailio (P/I/S-CSCF), PyHSS, MySQL, DNS and RTPengine next to the 5G core, without stopping it."
],
"En activar-lo, tots els abonats que tenen número de telèfon queden donats d'alta per trucar.": [
"Al activarlo, todos los abonados que tienen número de teléfono quedan dados de alta para llamar.",
"When enabled, every subscriber with a phone number is set up to make calls."
],
"En curs des de {}": [
"En curso desde {}",
"In progress since {}"
],
"Darrera operació ({}): {} · {}": [
"Última operación ({}): {} · {}",
"Last operation ({}): {} · {}"
],
"Registre de l'operació": [
"Registro de la operación",
"Operation log"
],
"Cap core accessible.": [
"Ningún core accesible.",
"No reachable core."
],
"Carregant abonats…": [
"Cargando abonados…",
"Loading subscribers…"
],
"internet (SST 1, sense SD)": [
"internet (SST 1, sin SD)",
"internet (SST 1, no SD)"
],
"com {}": [
"como {}",
"like {}"
],
"Importa abonats": [
"Importar abonados",
"Import subscribers"
],
"Una línia per SIM: imsi,k,opc i, opcionalment, el número. Les claus només es guarden a la base de dades del core.": [
"Una línea por SIM: imsi,k,opc y, opcionalmente, el número. Las claves solo se guardan en la base de datos del core.",
"One line per SIM: imsi,k,opc and, optionally, the number. The keys are only stored in the core database."
],
"Nou abonat: {} {}": [
"Nuevo abonado: {} {}",
"New subscriber: {} {}"
],
"Restaurar {}? Es farà una còpia de l'actual i quedarà pendent d'aplicar.": [
"¿Restaurar {}? Se hará una copia de la actual y quedará pendiente de aplicar.",
"Restore {}? A copy of the current one will be made and it will be pending to apply."
],
"Encara no hi ha còpies.": [
"Todavía no hay copias.",
"No backups yet."
],
"Sessions al UPF": [
"Sesiones en el UPF",
"Sessions on the UPF"
],
"Paquets GTP rebuts de la gNB (N3)": [
"Paquetes GTP recibidos de la gNB (N3)",
"GTP packets received from the gNB (N3)"
],
"Paquets GTP enviats a la gNB (N3)": [
"Paquetes GTP enviados a la gNB (N3)",
"GTP packets sent to the gNB (N3)"
],
"Dades de pujada (N3)": [
"Datos de subida (N3)",
"Uplink data (N3)"
],
"Dades de baixada (N3)": [
"Datos de bajada (N3)",
"Downlink data (N3)"
],
"Peticions de sessió de l'SMF (N4)": [
"Peticiones de sesión del SMF (N4)",
"Session requests from the SMF (N4)"
],
"Informes de sessió a l'SMF (N4)": [
"Informes de sesión al SMF (N4)",
"Session reports to the SMF (N4)"
],
"Informes acceptats (N4)": [
"Informes aceptados (N4)",
"Accepted reports (N4)"
],
"Sense mètriques.": [
"Sin métricas.",
"No metrics."
],
"No puc llegir les mètriques ({}): {}": [
"No puedo leer las métricas ({}): {}",
"Cannot read the metrics ({}): {}"
],
"Interfícies del contenidor": [
"Interfaces del contenedor",
"Container interfaces"
],
"Túnel dels mòbils: el que hi entra i en surt és el seu trànsit": [
"Túnel de los móviles: lo que entra y sale es su tráfico",
"Phones' tunnel: what goes in and out is their traffic"
],
"{} · {} paq.": [
"{} · {} paq.",
"{} · {} pkts"
],
"Totes les mètriques ({} més)": [
"Todas las métricas ({} más)",
"All metrics ({} more)"
],
"Llegit per HTTP del servidor de mètriques del UPF a les {}.": [
"Leído por HTTP del servidor de métricas del UPF a las {}.",
"Read over HTTP from the UPF metrics server at {}."
],
"el log no en diu res": [
"el log no dice nada",
"the log says nothing"
],
"{} amb {}{}": [
"{} con {}{}",
"{} with {}{}"
],
"Aplicant… (recrea l'SMF; pot trigar uns segons)": [
"Aplicando… (recrea el SMF; puede tardar unos segundos)",
"Applying… (recreates the SMF; may take a few seconds)"
],
"Fet.{}": [
"Hecho.{}",
"Done.{}"
],
"No hi ha cap core.": [
"No hay ningún core.",
"There is no core."
],
"On és el UPF": [
"Dónde está el UPF",
"Where the UPF is"
],
"separat, en un altre PC ({}){}": [
"separado, en otro PC ({}){}",
"separate, on another PC ({}){}"
],
"dins del core": [
"dentro del core",
"inside the core"
],
"PFCP de l'SMF (N4)": [
"PFCP del SMF (N4)",
"SMF PFCP (N4)"
],
"L'SMF s'anuncia com a": [
"El SMF se anuncia como",
"The SMF advertises itself as"
],
"Quan un PC amb UPF truca al core, el core el fa servir sol (si el core té el seu UPF o el UPF triat no hi és).": [
"Cuando un PC con UPF llama al core, el core lo usa solo (si el core tiene su UPF o el UPF elegido no está).",
"When a PC with a UPF calls the core, the core uses it automatically (if the core has its own UPF or the chosen UPF is missing)."
],
"Fer servir sol el UPF que truqui al core": [
"Usar automáticamente el UPF que llame al core",
"Automatically use the UPF that calls the core"
],
"Tornar a posar el UPF dins del core? L'SMF es recrea i el UPF remot s'atura (les sessions dels mòbils es tornen a fer).": [
"¿Volver a poner el UPF dentro del core? El SMF se recrea y el UPF remoto se detiene (las sesiones de los móviles se vuelven a hacer).",
"Put the UPF back inside the core? The SMF is recreated and the remote UPF stops (the phones' sessions are re-established)."
],
"Torna a ajuntar el UPF al core": [
"Volver a juntar el UPF con el core",
"Rejoin the UPF to the core"
],
"Per a un UPF muntat a mà, sense agent: el core no el pot configurar ni en veurà les mètriques.": [
"Para un UPF montado a mano, sin agente: el core no lo puede configurar ni verá sus métricas.",
"For a hand-built UPF without an agent: the core cannot configure it or see its metrics."
],
"UPF sense agent a la IP": [
"UPF sin agente en la IP",
"UPF without agent at IP"
],
"Separar el UPF cap a {}? Aquell PC ha de tenir un UPF que accepti aquest SMF.": [
"¿Separar el UPF hacia {}? Ese PC tiene que tener un UPF que acepte este SMF.",
"Move the UPF to {}? That PC must have a UPF that accepts this SMF."
],
"El mode automàtic és aturat (s'ha ajuntat a mà): tria un UPF de la llista o torna'l a activar.": [
"El modo automático está parado (se ha juntado a mano): elige un UPF de la lista o vuelve a activarlo.",
"Automatic mode is off (it was rejoined by hand): pick a UPF from the list or turn it back on."
],
"L'agent del core no rep equips (enllaç desactivat): actualitza l'agent.": [
"El agente del core no recibe equipos (enlace desactivado): actualiza el agente.",
"The core agent doesn't accept devices (link disabled): update the agent."
],
"UPF del core": [
"UPF del core",
"Core UPF"
],
"PCs amb UPF connectats al core": [
"PCs con UPF conectados al core",
"PCs with a UPF connected to the core"
],
"Cap. Per afegir-ne un: al core, sudo emparella-upf <nom>, i al PC del UPF, l'ordre que surt (install_upf.sh amb el codi). La resta es fa sol.": [
"Ninguno. Para añadir uno: en el core, sudo emparella-upf <nombre>, y en el PC del UPF, la orden que sale (install_upf.sh con el código). El resto se hace solo.",
"None. To add one: on the core, sudo emparella-upf <name>, and on the UPF PC, the command it prints (install_upf.sh with the code). The rest is automatic."
],
"en ús pel core": [
"en uso por el core",
"in use by the core"
],
"connectat, no en ús": [
"conectado, no en uso",
"connected, not in use"
],
"IP (la que veu el core)": [
"IP (la que ve el core)",
"IP (as seen by the core)"
],
"Contenidor upf": [
"Contenedor upf",
"upf container"
],
"PFCP del UPF": [
"PFCP del UPF",
"UPF PFCP"
],
"Mòbils (internet / IMS)": [
"Móviles (internet / IMS)",
"Phones (internet / IMS)"
],
"GTP-U (on envia la gNB)": [
"GTP-U (donde envía la gNB)",
"GTP-U (where the gNB sends)"
],
"Fer servir el UPF {} ({})? L'SMF es recrea i {}.": [
"¿Usar el UPF {} ({})? El SMF se recrea y {}.",
"Use UPF {} ({})? The SMF is recreated and {}."
],
"Fes servir aquest UPF": [
"Usar este UPF",
"Use this UPF"
],
"destí desconegut": [
"destino desconocido",
"unknown target"
],
"destí desconegut: {}": [
"destino desconocido: {}",
"unknown target: {}"
],
"agent {} no accessible: {}": [
"agente {} no accesible: {}",
"agent {} not reachable: {}"
],
"Ràdio {}": [
"Radio {}",
"Radio {}"
],
"cal iniciar sessió": [
"hay que iniciar sesión",
"login required"
],
"cal rol admin": [
"hace falta rol admin",
"admin role required"
],
"token CSRF invàlid": [
"token CSRF inválido",
"invalid CSRF token"
],
"format invàlid": [
"formato inválido",
"invalid format"
],
"freqüència fora de FR1": [
"frecuencia fuera de FR1",
"frequency outside FR1"
],
"ARFCN invàlid": [
"ARFCN inválido",
"invalid ARFCN"
],
"{} MHz és fora del rang de la {}.": [
"{} MHz está fuera del rango de la {}.",
"{} MHz is outside the range of {}."
],
"valors TDD invàlids": [
"valores TDD inválidos",
"invalid TDD values"
],
"petició invàlida": [
"petición inválida",
"invalid request"
],
"acció invàlida": [
"acción inválida",
"invalid action"
],
"llista de serveis invàlida": [
"lista de servicios inválida",
"invalid service list"
],
"nom invàlid": [
"nombre inválido",
"invalid name"
],
"cal un core": [
"hace falta un core",
"a core is required"
],
"UPF invàlid": [
"UPF inválido",
"invalid UPF"
],
"IP del UPF invàlida": [
"IP del UPF inválida",
"invalid UPF IP"
],
"aquest equip no té AMF": [
"este equipo no tiene AMF",
"this device has no AMF"
],
"cap equip de ràdio al panell": [
"ningún equipo de radio en el panel",
"no radio device in the panel"
],
"ha de ser un enter": [
"tiene que ser un entero",
"must be an integer"
],
"ha de ser un número": [
"tiene que ser un número",
"must be a number"
],
"valor invàlid": [
"valor inválido",
"invalid value"
],
"mínim {}": [
"mínimo {}",
"minimum {}"
],
"màxim {}": [
"máximo {}",
"maximum {}"
],
"SRATE {} és massa baixa per {} MHz (mínim {}).": [
"SRATE {} es demasiado baja para {} MHz (mínimo {}).",
"SRATE {} is too low for {} MHz (minimum {})."
],
"Amb MIMO 2x2 l'ample màxim és {} MHz.": [
"Con MIMO 2x2 el ancho máximo es {} MHz.",
"With 2x2 MIMO the maximum width is {} MHz."
],
"n{} no admet SCS {} kHz (permeses: {}).": [
"n{} no admite SCS {} kHz (permitidas: {}).",
"n{} doesn't support SCS {} kHz (allowed: {})."
],
"n{} necessita com a mínim {} MHz d'ample.": [
"n{} necesita como mínimo {} MHz de ancho.",
"n{} needs at least {} MHz of width."
],
"5 MHz només és possible amb SCS 15 kHz.": [
"5 MHz solo es posible con SCS 15 kHz.",
"5 MHz is only possible with SCS 15 kHz."
],
"n{} és FDD: el normal és SCS 15 kHz.": [
"n{} es FDD: lo normal es SCS 15 kHz.",
"n{} is FDD: SCS 15 kHz is the usual choice."
],
"Un codi d'àrea és de 24 bits: com a màxim 16777215.": [
"Un código de área es de 24 bits: como máximo 16777215.",
"An area code is 24 bits: at most 16777215."
],
"Hi ha codis d'àrea repetits a la llista del core.": [
"Hay códigos de área repetidos en la lista del core.",
"There are repeated area codes in the core list."
],
"clau no permesa pel panell": [
"clave no permitida por el panel",
"key not allowed by the panel"
],
"Tots els valors TDD han de ser enters.": [
"Todos los valores TDD tienen que ser enteros.",
"All TDD values must be integers."
],
"PERIOD_TDD ha d'estar entre 2 i 80 slots.": [
"PERIOD_TDD tiene que estar entre 2 y 80 slots.",
"PERIOD_TDD must be between 2 and 80 slots."
],
"Valors vàlids: {} slots.": [
"Valores válidos: {} slots.",
"Valid values: {} slots."
],
"{} ha d'estar entre 0 i 13.": [
"{} tiene que estar entre 0 y 13.",
"{} must be between 0 and 13."
],
"Cal com a mínim 1 slot de baixada (SSB, PDCCH, SIB1).": [
"Hace falta como mínimo 1 slot de bajada (SSB, PDCCH, SIB1).",
"At least 1 downlink slot is needed (SSB, PDCCH, SIB1)."
],
"Cal com a mínim 1 slot de pujada (PRACH, PUCCH).": [
"Hace falta como mínimo 1 slot de subida (PRACH, PUCCH).",
"At least 1 uplink slot is needed (PRACH, PUCCH)."
],
"DL_SLOTS + UL_SLOTS ({}) supera el període ({}).": [
"DL_SLOTS + UL_SLOTS ({}) supera el periodo ({}).",
"DL_SLOTS + UL_SLOTS ({}) exceeds the period ({})."
],
"Slot especial: {} + {} símbols no deixen cap símbol de guarda (màxim 13).": [
"Slot especial: {} + {} símbolos no dejan ningún símbolo de guarda (máximo 13).",
"Special slot: {} + {} symbols leave no guard symbol (maximum 13)."
],
"El core continuarà acceptant dos PLMN; aquest gNB només n'anunciarà un.": [
"El core seguirá aceptando dos PLMN; este gNB solo anunciará uno.",
"The core will keep accepting two PLMNs; this gNB will only broadcast one."
],
"MCC_2 ha de tenir 3 xifres.": [
"MCC_2 tiene que tener 3 cifras.",
"MCC_2 must have 3 digits."
],
"MNC_2 ha de tenir 2 o 3 xifres.": [
"MNC_2 tiene que tener 2 o 3 cifras.",
"MNC_2 must have 2 or 3 digits."
],
"El PLMN 2 ({}) és el mateix que el principal (MCC+MNC).": [
"El PLMN 2 ({}) es el mismo que el principal (MCC+MNC).",
"PLMN 2 ({}) is the same as the main one (MCC+MNC)."
],
"PLMN_2 ha de tenir 5 o 6 xifres (MCC+MNC).": [
"PLMN_2 tiene que tener 5 o 6 cifras (MCC+MNC).",
"PLMN_2 must have 5 or 6 digits (MCC+MNC)."
],
"PLMN_2 ({}) és igual que PLMN_1.": [
"PLMN_2 ({}) es igual que PLMN_1.",
"PLMN_2 ({}) is the same as PLMN_1."
],
"Falta la freqüència.": [
"Falta la frecuencia.",
"The frequency is missing."
],
"{} MHz no és dins de cap banda NR coneguda pel panell.": [
"{} MHz no está dentro de ninguna banda NR conocida por el panel.",
"{} MHz is not inside any NR band known to the panel."
],
"n{} no conté {} MHz: canviada a n{}.": [
"n{} no contiene {} MHz: cambiada a n{}.",
"n{} doesn't contain {} MHz: changed to n{}."
],
"A n{} no hi cap un canal de {} MHz centrat aquí: proposada n{}.": [
"En n{} no cabe un canal de {} MHz centrado aquí: propuesta n{}.",
"A {1} MHz channel centred here doesn't fit in n{0}: proposed n{2}."
],
"n{} no admet SCS {} kHz: proposada {} kHz.": [
"n{} no admite SCS {} kHz: propuesta {} kHz.",
"n{} doesn't support SCS {} kHz: proposed {} kHz."
],
"n{} necessita com a mínim {} MHz.": [
"n{} necesita como mínimo {} MHz.",
"n{} needs at least {} MHz."
],
"carregant…": [
"cargando…",
"loading…"
],
"Font: estat en viu de l'AMF ({}); historial del log ({}). Actualitzat {}.": [
"Fuente: estado en vivo del AMF ({}); historial del log ({}). Actualizado {}.",
"Source: live AMF state ({}); log history ({}). Updated {}."
],
"Font: estat en viu de l'AMF ({}); historial del log ({}). L'AMF diu que té {} gNB. Actualitzat {}.": [
"Fuente: estado en vivo del AMF ({}); historial del log ({}). El AMF dice que tiene {} gNB. Actualizado {}.",
"Source: live AMF state ({}); log history ({}). The AMF says it has {} gNB. Updated {}."
],
"Streaming": [
"Streaming",
"Streaming"
],
"Streaming de vídeo": [
"Streaming de vídeo",
"Video streaming"
],
"Càmeres en directe a través del 5G: el servidor (MediaMTX) és al costat del UPF i aquí se'n veu el vídeo i la qualitat.": [
"Cámaras en directo a través del 5G: el servidor (MediaMTX) está junto al UPF y aquí se ve su vídeo y su calidad.",
"Live cameras over 5G: the server (MediaMTX) sits next to the UPF and here you see the video and its quality."
],
"UPF en aquest PC": [
"UPF en este PC",
"UPF on this PC"
],
"sí ({}, xarxa {})": [
"sí ({}, red {})",
"yes ({}, network {})"
],
"no: els mòbils hi arriben per la IP del PC": [
"no: los móviles llegan por la IP del PC",
"no: phones reach it through the PC's IP"
],
"Servidor dins la xarxa del UPF": [
"Servidor dentro de la red del UPF",
"Server inside the UPF network"
],
"IP del PC": [
"IP del PC",
"PC IP"
],
"Atura el streaming": [
"Parar el streaming",
"Stop streaming"
],
"Activa el streaming": [
"Activar el streaming",
"Start streaming"
],
"Càmeres": [
"Cámaras",
"Cameras"
],
"Cap càmera emetent. Publica amb una de les adreces de sota (el nom del final, p. ex. cam1, és el de la càmera).": [
"Ninguna cámara emitiendo. Publica con una de las direcciones de abajo (el nombre del final, p. ej. cam1, es el de la cámara).",
"No camera streaming. Publish to one of the addresses below (the name at the end, e.g. cam1, is the camera's name)."
],
"Càmera": [
"Cámara",
"Camera"
],
"Vídeo": [
"Vídeo",
"Video"
],
"Protocol": [
"Protocolo",
"Protocol"
],
"Origen": [
"Origen",
"Source"
],
"Taxa": [
"Tasa",
"Bitrate"
],
"Paquets perduts": [
"Paquetes perdidos",
"Lost packets"
],
"Temps": [
"Tiempos",
"Timing"
],
"Mirant": [
"Viendo",
"Viewers"
],
"Mira": [
"Ver",
"Watch"
],
" (sense senyal)": [
" (sin señal)",
" (no signal)"
],
"jitter {} ms": [
"jitter {} ms",
"jitter {} ms"
],
"RTT {} ms · buffer {} ms": [
"RTT {} ms · buffer {} ms",
"RTT {} ms · buffer {} ms"
],
"Com publicar una càmera": [
"Cómo publicar una cámara",
"How to publish a camera"
],
"Des d'un mòbil connectat al 5G: {} (dins la xarxa del UPF, el camí més curt) o {} (la IP del PC, també des de la LAN).": [
"Desde un móvil conectado al 5G: {} (dentro de la red del UPF, el camino más corto) o {} (la IP del PC, también desde la LAN).",
"From a phone on 5G: {} (inside the UPF network, the shortest path) or {} (the PC's IP, also from the LAN)."
],
"Des d'un mòbil connectat al 5G: {} (la IP del PC, també des de la LAN).": [
"Desde un móvil conectado al 5G: {} (la IP del PC, también desde la LAN).",
"From a phone on 5G: {} (the PC's IP, also from the LAN)."
],
"Mòbil Android: una app que emeti (p. ex. Larix Broadcaster) amb l'adreça SRT o RTSP. SRT aguanta millor les pèrdues de la ràdio.": [
"Móvil Android: una app que emita (p. ej. Larix Broadcaster) con la dirección SRT o RTSP. SRT aguanta mejor las pérdidas de la radio.",
"Android phone: a broadcasting app (e.g. Larix Broadcaster) with the SRT or RTSP address. SRT copes better with radio losses."
],
"Càmera simulada (un PC darrere d'un router 5G, o un UE d'UERANSIM): imatge de prova amb l'hora sobreimpresa, per mesurar el retard:": [
"Cámara simulada (un PC detrás de un router 5G, o un UE de UERANSIM): imagen de prueba con la hora sobreimpresa, para medir el retardo:",
"Simulated camera (a PC behind a 5G router, or a UERANSIM UE): test pattern with the time overlaid, to measure the delay:"
],
"Clica per copiar": [
"Pulsa para copiar",
"Click to copy"
],
"No hi ha cap core ni PC amb UPF.": [
"No hay ningún core ni PC con UPF.",
"There is no core or PC with a UPF."
],
"L'agent d'aquest equip no té streaming: actualitza l'agent.": [
"El agente de este equipo no tiene streaming: actualiza el agente.",
"This machine's agent has no streaming: update the agent."
],
"Aturar el servidor de streaming? Les càmeres connectades es desconnecten.": [
"¿Parar el servidor de streaming? Las cámaras conectadas se desconectan.",
"Stop the streaming server? Connected cameras will be disconnected."
],
"Activant… (la primera vegada baixa la imatge de MediaMTX)": [
"Activando… (la primera vez descarga la imagen de MediaMTX)",
"Starting… (the first time it downloads the MediaMTX image)"
],
"Fet.": [
"Hecho.",
"Done."
],
"D'on ve el vídeo. Amb el UPF al mateix PC, és la IP del UPF (fa NAT).": [
"De dónde viene el vídeo. Con el UPF en el mismo PC, es la IP del UPF (hace NAT).",
"Where the video comes from. With the UPF on the same PC, it is the UPF's IP (it does NAT)."
],
"RTSP: variació del temps d'arribada (jitter). SRT: temps d'anada i tornada (RTT) i memòria intermèdia.": [
"RTSP: variación del tiempo de llegada (jitter). SRT: tiempo de ida y vuelta (RTT) y memoria intermedia.",
"RTSP: arrival time variation (jitter). SRT: round-trip time (RTT) and buffer."
],
"Càmera {}": [
"Cámara {}",
"Camera {}"
],
"Rellotge d'aquest ordinador": [
"Reloj de este ordenador",
"This computer's clock"
],
"Connectant…": [
"Conectando…",
"Connecting…"
],
"Retard de punta a punta: apunta la càmera del mòbil a aquest rellotge (o fes servir la càmera simulada, que porta l'hora sobreimpresa) i fes una captura de pantalla: la diferència entre el rellotge i l'hora que surt al vídeo és el retard total (càmera, codificació, ràdio, core i visor). Cal que els rellotges dels dos equips estiguin sincronitzats (NTP).": [
"Retardo de extremo a extremo: apunta la cámara del móvil a este reloj (o usa la cámara simulada, que lleva la hora sobreimpresa) y haz una captura de pantalla: la diferencia entre el reloj y la hora que sale en el vídeo es el retardo total (cámara, codificación, radio, core y visor). Los relojes de los dos equipos deben estar sincronizados (NTP).",
"End-to-end delay: point the phone camera at this clock (or use the simulated camera, which has the time overlaid) and take a screenshot: the difference between the clock and the time shown in the video is the total delay (camera, encoding, radio, core and viewer). Both machines' clocks must be synchronised (NTP)."
],
"No s'ha pogut obrir: {}": [
"No se ha podido abrir: {}",
"Could not open: {}"
],
"Connexió: {}": [
"Conexión: {}",
"Connection: {}"
],
"Connexió": [
"Conexión",
"Connection"
],
"Resolució": [
"Resolución",
"Resolution"
],
"Imatges/s": [
"Imágenes/s",
"Frames/s"
],
"Jitter (xarxa)": [
"Jitter (red)",
"Jitter (network)"
],
"Memòria del visor": [
"Memoria del visor",
"Viewer buffer"
],
"Congelacions": [
"Congelaciones",
"Freezes"
],
"aquesta càmera no emet ara": [
"esta cámara no emite ahora",
"this camera is not streaming now"
],
"el streaming no és en marxa": [
"el streaming no está en marcha",
"streaming is not running"
],
"{} · {} sense recuperar": [
"{} · {} sin recuperar",
"{} · {} not recovered"
],
"{} · {} imatges amb error": [
"{} · {} imágenes con error",
"{} · {} frames with errors"
],
"Monitoratge": [
"Monitorización",
"Monitoring"
],
"Gestió": [
"Gestión",
"Management"
],
"Edge computing": [
"Edge computing",
"Edge computing"
],
"Proves": [
"Pruebas",
"Testing"
],
"Informació": [
"Información",
"Information"
],
"Simulador UERANSIM": [
"Simulador UERANSIM",
"UERANSIM simulator"
],
"Una gNodeB i mòbils simulats dins la màquina del core, amb terminal per provar-los.": [
"Una gNodeB y móviles simulados dentro de la máquina del core, con terminal para probarlos.",
"A simulated gNodeB and phones inside the core machine, with a terminal to test them."
],
"Configuració de cada equip. En desar, els serveis afectats es recreen sols.": [
"Configuración de cada equipo. Al guardar, los servicios afectados se recrean solos.",
"Settings of each machine. On save, the affected services are recreated automatically."
],
"Càmeres en directe a través del 5G: el servidor (MediaMTX) és al costat del UPF.": [
"Cámaras en directo a través del 5G: el servidor (MediaMTX) está junto al UPF.",
"Live cameras over 5G: the server (MediaMTX) sits next to the UPF."
],
"Core": [
"Core",
"Core"
],
"truca al core": [
"llama al core",
"calls the core"
],
"truca al core (UPF)": [
"llama al core (UPF)",
"calls the core (UPF)"
],
"trobat a la xarxa": [
"encontrado en la red",
"found on the network"
],
"configuració del panell": [
"configuración del panel",
"panel configuration"
],
"{} · {} de {} contenidors en marxa": [
"{} · {} de {} contenedores en marcha",
"{} · {} of {} containers running"
],
"Registre": [
"Registro",
"Log"
],
"Terminal": [
"Terminal",
"Terminal"
],
"Registre de {}": [
"Registro de {}",
"Log of {}"
],
"Obre un terminal dins de {}": [
"Abre un terminal dentro de {}",
"Open a terminal inside {}"
],
"El contenidor no està en marxa": [
"El contenedor no está en marcha",
"The container is not running"
],
"Darrera dada: {}": [
"Último dato: {}",
"Last value: {}"
],
"(contenidor aturat)": [
"(contenedor parado)",
"(container stopped)"
],
"Canvis desats que no s'han pogut aplicar: {}. Prova «Arrenca tot».": [
"Cambios guardados que no se han podido aplicar: {}. Prueba «Arrancar todo».",
"Saved changes that could not be applied: {}. Try «Start all»."
],
"Els indicadors surten dels registres dels contenidors (darrera línia que coincideix). Passa el ratolí per sobre d'un número per veure'n l'hora.": [
"Los indicadores salen de los registros de los contenedores (última línea que coincide). Pasa el ratón por encima de un número para ver su hora.",
"The indicators come from the container logs (last matching line). Hover a number to see its time."
],
"Desa i aplica": [
"Guardar y aplicar",
"Save and apply"
],
"En desar, els serveis afectats es recreen sols (tall breu del servei). Continuar?": [
"Al guardar, los servicios afectados se recrean solos (corte breve del servicio). ¿Continuar?",
"On save, the affected services are recreated (brief service interruption). Continue?"
],
"Desant i recreant els serveis afectats…": [
"Guardando y recreando los servicios afectados…",
"Saving and recreating the affected services…"
],
"Desant i recreant el gNB…": [
"Guardando y recreando el gNB…",
"Saving and recreating the gNB…"
],
"Desant i recreant els serveis…": [
"Guardando y recreando los servicios…",
"Saving and recreating the services…"
],
"Aplicat: s'ha recreat {}.": [
"Aplicado: se ha recreado {}.",
"Applied: {} recreated."
],
"Sortida de docker compose": [
"Salida de docker compose",
"docker compose output"
],
"No calia recrear cap servei.": [
"No hacía falta recrear ningún servicio.",
"No service needed to be recreated."
],
"Desat, però no s'ha pogut recrear {}: {}. Prova «Arrenca tot» a Estat.": [
"Guardado, pero no se ha podido recrear {}: {}. Prueba «Arrancar todo» en Estado.",
"Saved, but {} could not be recreated: {}. Try «Start all» in Status."
],
"Desat amb còpia de seguretat.": [
"Guardado con copia de seguridad.",
"Saved with a backup."
],
"Desat amb còpia de seguretat de cada fitxer.": [
"Guardado con copia de seguridad de cada fichero.",
"Saved with a backup of each file."
],
"Restaurar {}? Es farà una còpia de l'actual i es recrearan els serveis afectats.": [
"¿Restaurar {}? Se hará una copia de la actual y se recrearán los servicios afectados.",
"Restore {}? The current one will be backed up and the affected services recreated."
],
"Restaurat i aplicat ({}).": [
"Restaurado y aplicado ({}).",
"Restored and applied ({})."
],
"Terminal · {}": [
"Terminal · {}",
"Terminal · {}"
],
"Sessió tancada": [
"Sesión cerrada",
"Session closed"
],
"Activar el servei VoIP?": [
"¿Activar el servicio VoIP?",
"Enable the VoIP service?"
],
"Es baixarà la darrera versió dels fitxers IMS del repositori de Supreeth (docker_open5gs) i se sobreescriuran els del core (amb còpia de seguretat). El core 5G no s'atura.": [
"Se descargará la última versión de los ficheros IMS del repositorio de Supreeth (docker_open5gs) y se sobrescribirán los del core (con copia de seguridad). El core 5G no se para.",
"The latest IMS files will be downloaded from Supreeth's repository (docker_open5gs) and will overwrite the core's (with a backup). The 5G core keeps running."
],
"És la primera vegada: cal baixar i compilar imatges. Pot trigar una bona estona (10-40 minuts): espera i no tanquis el panell.": [
"Es la primera vez: hay que descargar y compilar imágenes. Puede tardar un buen rato (10-40 minutos): espera y no cierres el panel.",
"First time: images must be downloaded and built. It can take a while (10-40 minutes): wait and keep the panel open."
],
"Desplegant la VoIP ({} min)…": [
"Desplegando la VoIP ({} min)…",
"Deploying VoIP ({} min)…"
],
"Primera vegada: s'estan baixant i compilant imatges. Pot trigar 10-40 minuts. Espera un moment, el registre de sota mostra el progrés.": [
"Primera vez: se están descargando y compilando imágenes. Puede tardar 10-40 minutos. Espera un momento, el registro de abajo muestra el progreso.",
"First time: images are being downloaded and built. It can take 10-40 minutes. Please wait, the log below shows the progress."
],
"Baixant els fitxers de Supreeth i arrencant els contenidors. Uns minuts.": [
"Descargando los ficheros de Supreeth y arrancando los contenedores. Unos minutos.",
"Downloading Supreeth's files and starting the containers. A few minutes."
],
"La primera activació baixa i compila imatges (Kamailio, PyHSS, MySQL, DNS, RTPengine): pot trigar 10-40 minuts.": [
"La primera activación descarga y compila imágenes (Kamailio, PyHSS, MySQL, DNS, RTPengine): puede tardar 10-40 minutos.",
"The first activation downloads and builds images (Kamailio, PyHSS, MySQL, DNS, RTPengine): it can take 10-40 minutes."
],
"Torna a baixar de Supreeth i aplica": [
"Volver a descargar de Supreeth y aplicar",
"Download again from Supreeth and apply"
],
"Torna a baixar la darrera versió de Supreeth, sobreescriu els fitxers IMS i recrea els contenidors": [
"Vuelve a descargar la última versión de Supreeth, sobrescribe los ficheros IMS y recrea los contenedores",
"Downloads Supreeth's latest version again, overwrites the IMS files and recreates the containers"
],
"Servei de telefonia: desplega Kamailio (P/I/S-CSCF), PyHSS, MySQL, DNS i RTPengine al costat del core 5G, sense aturar-lo.": [
"Servicio de telefonía: despliega Kamailio (P/I/S-CSCF), PyHSS, MySQL, DNS y RTPengine junto al core 5G, sin pararlo.",
"Telephony service: deploys Kamailio (P/I/S-CSCF), PyHSS, MySQL, DNS and RTPengine next to the 5G core, without stopping it."
],
"En activar-lo es baixen sempre els fitxers IMS de {} i se sobreescriuen els del core (la còpia queda a /var/lib/agent5g/backups).": [
"Al activarlo se descargan siempre los ficheros IMS de {} y se sobrescriben los del core (la copia queda en /var/lib/agent5g/backups).",
"On enabling it, the IMS files are always downloaded from {} and overwrite the core's (the backup stays in /var/lib/agent5g/backups)."
],
"Tots els abonats que tenen número de telèfon queden donats d'alta per trucar.": [
"Todos los abonados que tienen número de teléfono quedan dados de alta para llamar.",
"All subscribers with a phone number are enabled to call."
],
"Números de telèfon: domini IMS {}. Un abonat amb número de telèfon queda donat d'alta per trucar:": [
"Números de teléfono: dominio IMS {}. Un abonado con número de teléfono queda dado de alta para llamar:",
"Phone numbers: IMS domain {}. A subscriber with a phone number is enabled to call:"
],
"en desar-lo a la llista d'abonats es configura sol. També pots assignar-ne un a «Números de telèfon».": [
"al guardarlo en la lista de abonados se configura solo. También puedes asignar uno en «Números de teléfono».",
"saving it in the subscriber list configures it. You can also assign one in «Phone numbers»."
],
"Com publicar una càmera a {}": [
"Cómo publicar una cámara en {}",
"How to publish a camera to {}"
],
"Cap càmera emetent. Les adreces per publicar-ne són al final de la pàgina (el nom del final, p. ex. cam1, és el de la càmera).": [
"Ninguna cámara emitiendo. Las direcciones para publicar están al final de la página (el nombre del final, p. ej. cam1, es el de la cámara).",
"No camera streaming. The publishing addresses are at the bottom of the page (the final name, e.g. cam1, is the camera's)."
],
"On es connecten": [
"Dónde se conectan",
"Where they connect"
],
"xarxa Docker del core": [
"red Docker del core",
"core's Docker network"
],
"xarxa del PC (host)": [
"red del PC (host)",
"PC network (host)"
],
"IP de l'AMF": [
"IP del AMF",
"AMF IP"
],
"Port de l'AMF (SCTP)": [
"Puerto del AMF (SCTP)",
"AMF port (SCTP)"
],
"IP de la gNB": [
"IP de la gNB",
"gNB IP"
],
"IP del contenidor dels mòbils": [
"IP del contenedor de los móviles",
"Phones' container IP"
],
"NCI (identitat de cel·la)": [
"NCI (identidad de celda)",
"NCI (cell identity)"
],
"Bits del gNB-ID": [
"Bits del gNB-ID",
"gNB-ID bits"
],
"Slice (SST)": [
"Slice (SST)",
"Slice (SST)"
],
"SD (opcional)": [
"SD (opcional)",
"SD (optional)"
],
"DNN / APN": [
"DNN / APN",
"DNN / APN"
],
"Mòbils": [
"Móviles",
"Phones"
],
"IMSI del primer mòbil": [
"IMSI del primer móvil",
"First phone's IMSI"
],
"Nombre de mòbils": [
"Número de móviles",
"Number of phones"
],
"AMF (autenticació)": [
"AMF (autenticación)",
"AMF (authentication)"
],
"Dona d'alta els abonats que falten": [
"Dar de alta los abonados que falten",
"Create missing subscribers"
],
"Desa i arrenca": [
"Guardar y arrancar",
"Save and start"
],
"Desa i reinicia": [
"Guardar y reiniciar",
"Save and restart"
],
"Només desa": [
"Solo guardar",
"Save only"
],
"Valors per defecte": [
"Valores por defecto",
"Default values"
],
"Desat. S'aplica en tornar-lo a arrencar.": [
"Guardado. Se aplica al volver a arrancarlo.",
"Saved. It applies on the next start."
],
"En marxa: segueix el progrés a dalt.": [
"En marcha: sigue el progreso arriba.",
"Running: follow the progress above."
],
"Començant…": [
"Empezando…",
"Starting…"
],
"La primera vegada cal baixar la imatge de UERANSIM (uns 150 MB) o, si no es pot, compilar-la (5-20 minuts). Continuar?": [
"La primera vez hay que descargar la imagen de UERANSIM (unos 150 MB) o, si no se puede, compilarla (5-20 minutos). ¿Continuar?",
"The first time the UERANSIM image must be downloaded (about 150 MB) or, if that fails, built (5-20 minutes). Continue?"
],
"gNB simulada": [
"gNB simulada",
"Simulated gNB"
],
"Mòbils ({})": [
"Móviles ({})",
"Phones ({})"
],
"xarxa del PC": [
"red del PC",
"PC network"
],
"Atura": [
"Parar",
"Stop"
],
"Aturar la gNB i els mòbils simulats?": [
"¿Parar la gNB y los móviles simulados?",
"Stop the simulated gNB and phones?"
],
"Arrencant UERANSIM…": [
"Arrancando UERANSIM…",
"Starting UERANSIM…"
],
"Uns segons.": [
"Unos segundos.",
"A few seconds."
],
"Primera vegada: baixant (o compilant) la imatge. Pot trigar uns minuts, espera un moment.": [
"Primera vez: descargando (o compilando) la imagen. Puede tardar unos minutos, espera un momento.",
"First time: downloading (or building) the image. It can take a few minutes, please wait."
],
"{} · IP del mòbil al 5G": [
"{} · IP del móvil en el 5G",
"{} · phone's IP on 5G"
],
"La imatge de UERANSIM encara no és en aquest PC: la primera arrencada la baixa (~150 MB) o la compila (5-20 minuts).": [
"La imagen de UERANSIM todavía no está en este PC: el primer arranque la descarga (~150 MB) o la compila (5-20 minutos).",
"The UERANSIM image is not on this PC yet: the first start downloads it (~150 MB) or builds it (5-20 minutes)."
],
"Darrera operació: {} · {}": [
"Última operación: {} · {}",
"Last operation: {} · {}"
],
"Com funciona": [
"Cómo funciona",
"How it works"
],
"Ordres útils al terminal": [
"Órdenes útiles en el terminal",
"Useful terminal commands"
],
"Darreres línies del registre": [
"Últimas líneas del registro",
"Last log lines"
],
"La gNB i els mòbils són contenidors de la imatge docker_ueransim de Supreeth (UERANSIM v3.2.6). Amb «xarxa Docker del core» s'enganxen a la mateixa xarxa que l'AMF i el UPF, amb IP fixa.": [
"La gNB y los móviles son contenedores de la imagen docker_ueransim de Supreeth (UERANSIM v3.2.6). Con «red Docker del core» se enganchan a la misma red que el AMF y el UPF, con IP fija.",
"The gNB and phones are containers of Supreeth's docker_ueransim image (UERANSIM v3.2.6). With «core's Docker network» they join the same network as the AMF and UPF, with a fixed IP."
],
"Amb «xarxa del PC» fan servir la xarxa de l'ordinador: llavors pots posar 127.0.0.1 o la IP d'un altre core, però la gNB ocupa el port 2152/udp del PC (xoca si el UPF el publica).": [
"Con «red del PC» usan la red del ordenador: entonces puedes poner 127.0.0.1 o la IP de otro core, pero la gNB ocupa el puerto 2152/udp del PC (choca si el UPF lo publica).",
"With «PC network» they use the computer's network: you can then set 127.0.0.1 or another core's IP, but the gNB takes port 2152/udp on the PC (clashes if the UPF publishes it)."
],
"Els mòbils fan servir IMSI consecutius a partir de {} ({}). Si «Dona d'alta els abonats» està activat, es creen al core amb aquestes K/OPc si no hi són (els que ja hi són no es toquen).": [
"Los móviles usan IMSI consecutivos a partir de {} ({}). Si «Dar de alta los abonados» está activado, se crean en el core con estas K/OPc si no están (los que ya están no se tocan).",
"Phones use consecutive IMSIs starting at {} ({}). If «Create missing subscribers» is on, they are created in the core with these K/OPc if missing (existing ones are not touched)."
],
"Llegint l'estat…": [
"Leyendo el estado…",
"Reading the status…"
],
"Telefonia": [
"Telefonía",
"Telephony"
],
"SMS i trucades des del core, números reals i descàrrega de l'aplicació mòbil.": [
"SMS y llamadas desde el core, números reales y descarga de la aplicación móvil.",
"SMS and calls from the core, real numbers and mobile app download."
],
"Enviant…": [
"Enviando…",
"Sending…"
],
"Encara no està instal·lat. Al core:": [
"Todavía no está instalado. En el core:",
"Not installed yet. On the core:"
],
"> Core > Instalar extras >": [
"> Core > Instalar extras >",
"> Core > Instalar extras >"
],
"centralita": [
"centralita",
"centralita"
],
"troncal SIP": [
"troncal SIP",
"troncal SIP"
],
"Destinataris": [
"Destinatarios",
"Recipients"
],
"Número que es mostra": [
"Número que se muestra",
"Number shown"
],
"Enviar un SMS": [
"Enviar un SMS",
"Send an SMS"
],
"Text (fins a 160 caràcters, sense accents)": [
"Texto (hasta 160 caracteres, sin acentos)",
"Text (up to 160 characters, no accents)"
],
"Envia el SMS": [
"Enviar el SMS",
"Send the SMS"
],
"{} SMS a la cua": [
"{} SMS en cola",
"{} SMS queued"
],
"El servei de SMS està aturat. Activa la telefonia a «Abonats i VoIP».": [
"El servicio de SMS está parado. Activa la telefonía en «Abonados y VoIP».",
"The SMS service is stopped. Enable telephony in «Subscribers and VoIP»."
],
"Trucar des del core": [
"Llamar desde el core",
"Call from the core"
],
"La centralita està aturada.": [
"La centralita está parada.",
"The PBX is stopped."
],
"Nom que es mostra": [
"Nombre que se muestra",
"Name shown"
],
"Número des del qual es truca": [
"Número desde el que se llama",
"Calling number"
],
"Número real": [
"Número real",
"Real number"
],
"Text llegit per una veu": [
"Texto leído por una voz",
"Text read by a voice"
],
"Missatge gravat: {}": [
"Mensaje grabado: {}",
"Recorded message: {}"
],
"Unir amb un número real": [
"Unir con un número real",
"Connect to a real number"
],
"Castellà": [
"Castellano",
"Spanish"
],
"Català": [
"Catalán",
"Catalan"
],
"Anglès": [
"Inglés",
"English"
],
"Veu": [
"Voz",
"Voice"
],
"Missatge (se sent dues vegades)": [
"Mensaje (se oye dos veces)",
"Message (played twice)"
],
"Truca": [
"Llamar",
"Call"
],
"La trucada al número real la cobra el teu proveïdor. Continuar?": [
"La llamada al número real la cobra tu proveedor. ¿Continuar?",
"Your provider charges for the call to the real number. Continue?"
],
"Nom del missatge": [
"Nombre del mensaje",
"Message name"
],
"Desa el missatge": [
"Guardar el mensaje",
"Save the message"
],
"Tria un fitxer d'àudio": [
"Elige un archivo de audio",
"Choose an audio file"
],
"L'àudio ha de durar com a màxim 60 segons": [
"El audio debe durar como máximo 60 segundos",
"The audio must be 60 seconds at most"
],
"El navegador no entén aquest àudio": [
"El navegador no entiende este audio",
"The browser cannot read this audio"
],
"Què sentirà": [
"Qué oirá",
"What they will hear"
],
"{} trucades en curs": [
"{} llamadas en curso",
"{} calls in progress"
],
"Missatges gravats": [
"Mensajes grabados",
"Recorded messages"
],
"Esborrar aquest missatge gravat?": [
"¿Borrar este mensaje grabado?",
"Delete this recorded message?"
],
"Fitxer d'àudio (fins a 60 s)": [
"Archivo de audio (hasta 60 s)",
"Audio file (up to 60 s)"
],
"Números reals (troncal SIP)": [
"Números reales (troncal SIP)",
"Real numbers (SIP trunk)"
],
"Servidor SIP": [
"Servidor SIP",
"SIP server"
],
"desada; buida = la mateixa": [
"guardada; vacía = la misma",
"saved; empty = keep it"
],
"Proxy (opcional)": [
"Proxy (opcional)",
"Proxy (optional)"
],
"Prefixos permesos": [
"Prefijos permitidos",
"Allowed prefixes"
],
"Durada màxima (minuts)": [
"Duración máxima (minutos)",
"Maximum length (minutes)"
],
"Registrada al proveïdor": [
"Registrada en el proveedor",
"Registered with the provider"
],
"Sense registrar al proveïdor": [
"Sin registrar en el proveedor",
"Not registered with the provider"
],
"Permetre trucades a números reals": [
"Permitir llamadas a números reales",
"Allow calls to real numbers"
],
"Desa la troncal": [
"Guardar la troncal",
"Save the trunk"
],
"Les trucades a números reals tenen cost i la centralita es reinicia (talla les trucades en curs). Continuar?": [
"Las llamadas a números reales tienen coste y la centralita se reinicia (corta las llamadas en curso). ¿Continuar?",
"Calls to real numbers cost money and the PBX restarts (ongoing calls drop). Continue?"
],
"Oblida les credencials": [
"Olvidar las credenciales",
"Forget the credentials"
],
"Esborrar les credencials i els desviaments?": [
"¿Borrar las credenciales y los desvíos?",
"Delete the credentials and the call forwards?"
],
"Desvia a": [
"Desviar a",
"Forward to"
],
"Si no contesta": [
"Si no contesta",
"If no answer"
],
"Sempre": [
"Siempre",
"Always"
],
"Quan": [
"Cuándo",
"When"
],
"Desviaments": [
"Desvíos",
"Call forwarding"
],
"Afegeix un desviament": [
"Añadir un desvío",
"Add a forward"
],
"Desa els desviaments": [
"Guardar los desvíos",
"Save the forwards"
],
"La centralita es reinicia i talla les trucades en curs. Continuar?": [
"La centralita se reinicia y corta las llamadas en curso. ¿Continuar?",
"The PBX restarts and ongoing calls drop. Continue?"
],
"Aplicació mòbil SOM5G": [
"Aplicación móvil SOM5G",
"SOM5G mobile app"
],
"Escaneja el codi amb un mòbil connectat a aquesta xarxa:": [
"Escanea el código con un móvil conectado a esta red:",
"Scan the code with a phone connected to this network:"
],
"APK del {} · {} MB": [
"APK del {} · {} MB",
"APK from {} · {} MB"
],
"Atura el servidor": [
"Parar el servidor",
"Stop the server"
],
"Activa el servidor i el QR": [
"Activar el servidor y el QR",
"Start the server and the QR"
],
"Baixa l'última versió": [
"Descargar la última versión",
"Download the latest version"
],
"L'agent d'aquest equip no té telefonia: actualitza l'agent.": [
"El agente de este equipo no tiene telefonía: actualiza el agente.",
"This machine's agent has no telephony: update the agent."
],
"El nom i el número que es mostren només valen dins la teva xarxa. Cap a números reals surt sempre el número del teu proveïdor.": [
"El nombre y el número que se muestran solo valen dentro de tu red. Hacia números reales sale siempre el número de tu proveedor.",
"The name and number shown only work inside your network. Real numbers always see your provider's number."
],
"Els desviaments s'apliquen a les trucades que fa la centralita (panell i telèfon del PC). Les trucades de mòbil a mòbil encara no es desvien.": [
"Los desvíos se aplican a las llamadas que hace la centralita (panel y teléfono del PC). Las llamadas de móvil a móvil todavía no se desvían.",
"Forwards apply to calls made by the PBX (panel and PC phone). Phone-to-phone calls are not forwarded yet."
],
"La troncal no serveix per trucar al 112 ni a cap número d'emergències. Els 80x i 90x estan bloquejats i només hi pot haver una trucada real alhora.": [
"La troncal no sirve para llamar al 112 ni a ningún número de emergencias. Los 80x y 90x están bloqueados y solo puede haber una llamada real a la vez.",
"The trunk cannot call 112 or any emergency number. 80x and 90x are blocked and only one real call at a time is allowed."
],
"Posa també un límit de despesa al compte del proveïdor: si algú obté les credencials, les trucades les pagues tu.": [
"Pon también un límite de gasto en la cuenta del proveedor: si alguien obtiene las credenciales, las llamadas las pagas tú.",
"Also set a spending limit on your provider account: if someone gets the credentials, you pay for the calls."
],
"La contrasenya es desa només al core i no es torna a mostrar.": [
"La contraseña se guarda solo en el core y no se vuelve a mostrar.",
"The password is stored only on the core and never shown again."
],
"SMS a la cua: surt en menys de 30 segons": [
"SMS en cola: sale en menos de 30 segundos",
"SMS queued: it goes out within 30 seconds"
],
"Trucant a {}": [
"Llamando a {}",
"Calling {}"
],
"Missatge desat": [
"Mensaje guardado",
"Message saved"
],
"Missatge esborrat": [
"Mensaje borrado",
"Message deleted"
],
"Troncal desactivada": [
"Troncal desactivada",
"Trunk disabled"
],
"Troncal desada: mira si surt com a registrada": [
"Troncal guardada: mira si sale como registrada",
"Trunk saved: check that it shows as registered"
],
"Desviaments desats": [
"Desvíos guardados",
"Forwards saved"
],
"Servidor de descàrrega en marxa": [
"Servidor de descarga en marcha",
"Download server running"
],
"Servidor de descàrrega aturat": [
"Servidor de descarga parado",
"Download server stopped"
],
"APK actualitzat": [
"APK actualizado",
"APK updated"
],
"destinataris invàlids: d'1 a 10 números, només xifres": [
"destinatarios no válidos: de 1 a 10 números, solo cifras",
"invalid recipients: 1 to 10 numbers, digits only"
],
"remitent invàlid: només xifres": [
"remitente no válido: solo cifras",
"invalid sender: digits only"
],
"el text ha de tenir d'1 a 160 caràcters, sense accents, ñ ni emojis": [
"el texto debe tener de 1 a 160 caracteres, sin acentos, ñ ni emojis",
"the text must have 1 to 160 characters, without accents, ñ or emojis"
],
"la troncal SIP no està activada": [
"la troncal SIP no está activada",
"the SIP trunk is not enabled"
],
"número real invàlid: de 9 a 15 xifres (amb + si cal)": [
"número real no válido: de 9 a 15 cifras (con + si hace falta)",
"invalid real number: 9 to 15 digits (with + if needed)"
],
"aquest número no és dins dels prefixos permesos": [
"este número no está entre los prefijos permitidos",
"this number is not in the allowed prefixes"
],
"la centralita està aturada o no està instal·lada": [
"la centralita está parada o no está instalada",
"the PBX is stopped or not installed"
],
"nom invàlid: lletres sense accents, xifres i espais, fins a 30": [
"nombre no válido: letras sin acentos, cifras y espacios, hasta 30",
"invalid name: letters without accents, digits and spaces, up to 30"
],
"número d'origen invàlid: només xifres": [
"número de origen no válido: solo cifras",
"invalid calling number: digits only"
],
"el missatge ha de tenir d'1 a 600 caràcters": [
"el mensaje debe tener de 1 a 600 caracteres",
"the message must have 1 to 600 characters"
],
"nom del missatge invàlid: lletres sense accents, xifres, - i _": [
"nombre del mensaje no válido: letras sin acentos, cifras, - y _",
"invalid message name: letters without accents, digits, - and _"
],
"domini o proxy invàlid": [
"dominio o proxy no válido",
"invalid domain or proxy"
],
"usuari SIP invàlid": [
"usuario SIP no válido",
"invalid SIP user"
],
"contrasenya buida o invàlida": [
"contraseña vacía o no válida",
"empty or invalid password"
],
"prefixos invàlids: d'1 a 10, per exemple +346 o +349 (sense 80x ni 90x)": [
"prefijos no válidos: de 1 a 10, por ejemplo +346 o +349 (sin 80x ni 90x)",
"invalid prefixes: 1 to 10, for example +346 or +349 (no 80x or 90x)"
],
"la durada màxima ha de ser d'1 a 120 minuts": [
"la duración máxima debe ser de 1 a 120 minutos",
"the maximum length must be 1 to 120 minutes"
],
"cada número només pot tenir un desviament": [
"cada número solo puede tener un desvío",
"each number can only have one forward"
],
"no s'ha pogut baixar l'APK de GitHub (hi ha internet?)": [
"no se ha podido descargar el APK de GitHub (¿hay internet?)",
"the APK could not be downloaded from GitHub (is there internet?)"
],
"Desactivada": [
"Desactivada",
"Disabled"
],
"Mòbil": [
"Móvil",
"Phone"
],
"Treu": [
"Quitar",
"Remove"
],
"Portadora Pluto": [
"Portadora Pluto",
"Pluto carrier"
],
"Portadora estreta per al Pluto": [
"Portadora estrecha para el Pluto",
"Narrow carrier for the Pluto"
],
"Missatges de text entre la gNB i un receptor senzill (ADALM-Pluto) dins una franja reservada de la cel·la, en els dos sentits i en temps real.": [
"Mensajes de texto entre la gNB y un receptor sencillo (ADALM-Pluto) dentro de una franja reservada de la celda, en los dos sentidos y en tiempo real.",
"Text messages between the gNB and a simple receiver (ADALM-Pluto) inside a reserved strip of the cell, both ways and in real time."
],
"Temps real": [
"Tiempo real",
"Real time"
],
"Envia al Pluto (baixada)": [
"Enviar al Pluto (bajada)",
"Send to the Pluto (downlink)"
],
"Missatge": [
"Mensaje",
"Message"
],
"Envia al Pluto": [
"Enviar al Pluto",
"Send to the Pluto"
],
"Rebut del Pluto (pujada)": [
"Recibido del Pluto (subida)",
"Received from the Pluto (uplink)"
],
"Neteja": [
"Limpiar",
"Clear"
],
"Estat de la gNB": [
"Estado de la gNB",
"gNB status"
],
"Torna al mode normal": [
"Volver al modo normal",
"Back to normal mode"
],
"Activa el mode portadora": [
"Activar el modo portadora",
"Enable carrier mode"
],
"Reiniciar la gNB en mode portadora? Els mòbils es desconnecten uns segons i el PDSCH/PUSCH dels usuaris queda limitat als PRB 0-46.": [
"¿Reiniciar la gNB en modo portadora? Los móviles se desconectan unos segundos y el PDSCH/PUSCH de los usuarios queda limitado a los PRB 0-46.",
"Restart the gNB in carrier mode? Phones disconnect for a few seconds and user PDSCH/PUSCH is limited to PRBs 0-46."
],
"Tornar la gNB al mode normal? Els mòbils es desconnecten uns segons.": [
"¿Volver la gNB al modo normal? Los móviles se desconectan unos segundos.",
"Return the gNB to normal mode? Phones disconnect for a few seconds."
],
"Reiniciant la gNB en mode portadora…": [
"Reiniciando la gNB en modo portadora…",
"Restarting the gNB in carrier mode…"
],
"Tornant la gNB al mode normal…": [
"Volviendo la gNB al modo normal…",
"Returning the gNB to normal mode…"
],
"Error en reiniciar la gNB: {}": [
"Error al reiniciar la gNB: {}",
"Error restarting the gNB: {}"
],
"Aquesta ràdio no té la gNB amb portadora (imatge ocudu/gnb:portadora i portadora/docker-compose.portadora.yml).": [
"Esta radio no tiene la gNB con portadora (imagen ocudu/gnb:portadora y portadora/docker-compose.portadora.yml).",
"This radio does not have the carrier gNB (image ocudu/gnb:portadora and portadora/docker-compose.portadora.yml)."
],
"Mode portadora actiu: la gNB emet el missatge i escolta el Pluto.": [
"Modo portadora activo: la gNB emite el mensaje y escucha al Pluto.",
"Carrier mode on: the gNB sends the message and listens to the Pluto."
],
"Mode portadora activat, però la gNB encara no dona senyals (arrencant?).": [
"Modo portadora activado, pero la gNB aún no da señales (¿arrancando?).",
"Carrier mode enabled, but the gNB shows no signs yet (starting?)."
],
"Mode normal: la gNB no emet cap portadora. Activa el mode portadora per provar-ho.": [
"Modo normal: la gNB no emite ninguna portadora. Activa el modo portadora para probarlo.",
"Normal mode: the gNB sends no carrier. Enable carrier mode to try it."
],
"missatge que s'envia al Pluto": [
"mensaje que se envía al Pluto",
"message sent to the Pluto"
],
"trames enviades": [
"tramas enviadas",
"frames sent"
],
"missatges rebuts del Pluto": [
"mensajes recibidos del Pluto",
"messages received from the Pluto"
],
"senyal del Pluto ara": [
"señal del Pluto ahora",
"Pluto signal now"
],
"no emet": [
"no emite",
"not transmitting"
],
"{} · {} trama": [
"{} · {} trama",
"{} · {} frame"
],
"{} · {} trames": [
"{} · {} tramas",
"{} · {} frames"
],
"Encara res. Envia un missatge des del programa del Pluto.": [
"Todavía nada. Envía un mensaje desde el programa del Pluto.",
"Nothing yet. Send a message from the Pluto program."
],
"Activa el mode portadora per rebre.": [
"Activa el modo portadora para recibir.",
"Enable carrier mode to receive."
],
"La gNB reserva els PRB 47-50 (els usuaris no hi van) i hi posa un pilot i un to de dades entre 16 (4 bits per símbol OFDM). El Pluto només ha de fer una FFT de 128 punts: no necessita la sincronització 5G.": [
"La gNB reserva los PRB 47-50 (los usuarios no van ahí) y pone un piloto y un tono de datos entre 16 (4 bits por símbolo OFDM). El Pluto solo tiene que hacer una FFT de 128 puntos: no necesita la sincronización 5G.",
"The gNB reserves PRBs 47-50 (users are kept out) and puts a pilot and one data tone out of 16 there (4 bits per OFDM symbol). The Pluto only needs a 128-point FFT: no 5G synchronisation."
],
"En sentit contrari, el Pluto emet en la mateixa franja amb molt poca potència: pilot i un to entre 17 amb símbols de 10 ms, i la gNB el descodifica en els seus slots de pujada. Cada caràcter triga 20 ms.": [
"En sentido contrario, el Pluto emite en la misma franja con muy poca potencia: piloto y un tono entre 17 con símbolos de 10 ms, y la gNB lo decodifica en sus slots de subida. Cada carácter tarda 20 ms.",
"The other way, the Pluto transmits in the same strip at very low power: pilot and one tone out of 17 with 10 ms symbols, and the gNB decodes it in its uplink slots. Each character takes 20 ms."
],
"El programa del Pluto és a ~/Escritorio/5g/portadora_pluto: ./pluto_gui.sh i obre http://localhost:8091.": [
"El programa del Pluto está en ~/Escritorio/5g/portadora_pluto: ./pluto_gui.sh y abre http://localhost:8091.",
"The Pluto program is in ~/Escritorio/5g/portadora_pluto: ./pluto_gui.sh and open http://localhost:8091."
],
"La gNB ja emet «{}» (canvia en menys d'un segon).": [
"La gNB ya emite «{}» (cambia en menos de un segundo).",
"The gNB now sends «{}» (it changes in under a second)."
],
"Cap ràdio accessible.": [
"Ninguna radio accesible.",
"No radio reachable."
],
"cal una ràdio": [
"hace falta una radio",
"a radio is needed"
],
"missatge buit, amb salts de línia o de més de 200 bytes": [
"mensaje vacío, con saltos de línea o de más de 200 bytes",
"message empty, with line breaks or over 200 bytes"
],
"Capacitats del mòbil": [
"Capacidades del móvil",
"Phone capabilities"
],
"El que el mòbil declara al gNB quan es connecta (UE Capability Information, TS 38.331). És el que diu que sap fer, no el que fa servir ara.": [
"Lo que el móvil declara a la gNB cuando se conecta (UE Capability Information, TS 38.331). Es lo que dice que sabe hacer, no lo que usa ahora.",
"What the phone declares to the gNB when it connects (UE Capability Information, TS 38.331). It is what it says it can do, not what it is using now."
],
"El mòbil ja estava registrat: el core ha passat al gNB les capacitats que guardava i el log no les porta descodificades. Sortiran quan es vegi aquest mateix contingut descodificat en una connexió nova (mode avió i tornar).": [
"El móvil ya estaba registrado: el core ha pasado a la gNB las capacidades que guardaba y el log no las trae decodificadas. Saldrán cuando se vea este mismo contenido decodificado en una conexión nueva (modo avión y volver).",
"The phone was already registered: the core passed the stored capabilities to the gNB and the log does not show them decoded. They will appear once this same content is seen decoded in a new connection (airplane mode on and off)."
],
"Release": [
"Release",
"Release"
],
"Versió de la norma 3GPP que declara el mòbil": [
"Versión de la norma 3GPP que declara el móvil",
"3GPP release the phone declares"
],
"Modulació màxima de baixada. 1024QAM: {} (capacitat de la Release 17, per banda)": [
"Modulación máxima de bajada. 1024QAM: {} (capacidad de la Release 17, por banda)",
"Highest downlink modulation. 1024QAM: {} (Release 17 capability, per band)"
],
"Modulació màxima de pujada": [
"Modulación máxima de subida",
"Highest uplink modulation"
],
"Capes MIMO màximes que declara (baixada · pujada)": [
"Capas MIMO máximas que declara (bajada · subida)",
"Highest MIMO layers it declares (downlink · uplink)"
],
"cel·la": [
"celda",
"cell"
],
"Si el mòbil declara la banda que fa servir el gNB": [
"Si el móvil declara la banda que usa la gNB",
"Whether the phone declares the band the gNB uses"
],
"Veu sobre 5G (voiceOverNR)": [
"Voz sobre 5G (voiceOverNR)",
"Voice over 5G (voiceOverNR)"
],
"n{} sí": [
"n{} sí",
"n{} yes"
],
"n{} no": [
"n{} no",
"n{} no"
],
"no": [
"no",
"no"
],
"Encara no. Surten quan el mòbil es connecta al gNB amb el log RRC en debug.": [
"Todavía no. Salen cuando el móvil se conecta a la gNB con el log RRC en debug.",
"Not yet. They appear when the phone connects to the gNB with the RRC log at debug."
],
"Sortiran la propera vegada que es connecti al gNB.": [
"Saldrán la próxima vez que se conecte a la gNB.",
"They will appear the next time it connects to the gNB."
],
"Capacitats · {}": [
"Capacidades · {}",
"Capabilities · {}"
],
"Hora (log del gNB)": [
"Hora (log de la gNB)",
"Time (gNB log)"
],
"Modulació màxima": [
"Modulación máxima",
"Highest modulation"
],
"256QAM de baixada": [
"256QAM de bajada",
"Downlink 256QAM"
],
"1024QAM de baixada": [
"1024QAM de bajada",
"Downlink 1024QAM"
],
"Capes MIMO màximes": [
"Capas MIMO máximas",
"Highest MIMO layers"
],
"Ample màxim per portadora": [
"Ancho máximo por portadora",
"Widest bandwidth per carrier"
],
"Separació de subportadores": [
"Separación de subportadoras",
"Subcarrier spacing"
],
"Agregació de portadores": [
"Agregación de portadoras",
"Carrier aggregation"
],
"VoNR (veu sobre 5G)": [
"VoNR (voz sobre 5G)",
"VoNR (voice over 5G)"
],
"Estat RRC inactiu": [
"Estado RRC inactivo",
"RRC inactive state"
],
"RedCap (dispositiu reduït)": [
"RedCap (dispositivo reducido)",
"RedCap (reduced capability)"
],
"Bandes LTE": [
"Bandas LTE",
"LTE bands"
],
"guardades al core (el mòbil ja estava registrat)": [
"guardadas en el core (el móvil ya estaba registrado)",
"stored in the core (the phone was already registered)"
],
"enviades pel mòbil en connectar-se": [
"enviadas por el móvil al conectarse",
"sent by the phone when connecting"
],
"{} MHz ↓ · {} MHz ↑": [
"{} MHz ↓ · {} MHz ↑",
"{} MHz ↓ · {} MHz ↑"
],
"fins a {} portadores ↓ · {}": [
"hasta {} portadoras ↓ · {}",
"up to {} carriers ↓ · {}"
],
"no declara combinacions": [
"no declara combinaciones",
"declares no combinations"
],
" (cel·la)": [
" (celda)",
" (cell)"
],
"Potència": [
"Potencia",
"Power"
],
"MIMO": [
"MIMO",
"MIMO"
],
"Modulació": [
"Modulación",
"Modulation"
],
"Ample ↓": [
"Ancho ↓",
"Bandwidth ↓"
],
"Per banda": [
"Por banda",
"Per band"
],
"MIMO, modulació i ample per banda surten de les combinacions d'una sola banda que declara el mòbil; on no n'hi ha, «—».": [
"MIMO, modulación y ancho por banda salen de las combinaciones de una sola banda que declara el móvil; donde no hay, «—».",
"Per-band MIMO, modulation and bandwidth come from the single-band combinations the phone declares; where there are none, «—»."
],
"Descarrega .json": [
"Descargar .json",
"Download .json"
],
"JSON complet (tal com el descodifica el gNB)": [
"JSON completo (tal como lo decodifica la gNB)",
"Full JSON (as decoded by the gNB)"
],
"Capacitats rebudes pels gNB ({} connexions, {} continguts diferents)": [
"Capacidades recibidas por las gNB ({} conexiones, {} contenidos distintos)",
"Capabilities received by the gNBs ({} connections, {} distinct contents)"
],
"Hora (gNB)": [
"Hora (gNB)",
"Time (gNB)"
],
"Empremta": [
"Huella",
"Fingerprint"
],
"core": [
"core",
"core"
],
"mòbil": [
"móvil",
"phone"
],
"sense descodificar": [
"sin decodificar",
"not decoded"
],
"Empremta del contingut: mateix valor = mateixes capacitats (pot ser el mateix mòbil o un altre d'idèntic)": [
"Huella del contenido: mismo valor = mismas capacidades (puede ser el mismo móvil u otro idéntico)",
"Content fingerprint: same value = same capabilities (the same phone or an identical one)"
],
"Cap encara.": [
"Ninguna todavía.",
"None yet."
],
"agent sense /ue_caps (actualitza l'agent de la ràdio)": [
"agente sin /ue_caps (actualiza el agente de la radio)",
"agent without /ue_caps (update the radio agent)"
],
"Capacitats del mòbil: el que el mòbil declara al gNB quan es connecta (release, bandes, modulació màxima, capes MIMO, VoNR...). L'agent de la ràdio ho llegeix del log del gNB, que ha de tenir rrc_level: debug. Si el mòbil ja estava registrat, el core passa al gNB les capacitats guardades i el log només porta el contingut en hexadecimal: el panell el reconeix si abans l'ha vist descodificat. L'empremta identifica el contingut, no el mòbil: dos mòbils iguals donen la mateixa.": [
"Capacidades del móvil: lo que el móvil declara a la gNB cuando se conecta (release, bandas, modulación máxima, capas MIMO, VoNR...). El agente de la radio lo lee del log de la gNB, que debe tener rrc_level: debug. Si el móvil ya estaba registrado, el core pasa a la gNB las capacidades guardadas y el log solo trae el contenido en hexadecimal: el panel lo reconoce si antes lo ha visto decodificado. La huella identifica el contenido, no el móvil: dos móviles iguales dan la misma.",
"Phone capabilities: what the phone declares to the gNB when it connects (release, bands, highest modulation, MIMO layers, VoNR...). The radio agent reads it from the gNB log, which must have rrc_level: debug. If the phone was already registered, the core passes the stored capabilities to the gNB and the log only carries the content in hexadecimal: the panel recognises it if it has seen it decoded before. The fingerprint identifies the content, not the phone: two identical phones give the same one."
],
"Carregant…": [
"Cargando…",
"Loading…"
],
"Activat (amb contenidors aturats)": [
"Activado (con contenedores parados)",
"Enabled (with stopped containers)"
],
"Arrenca": [
"Arrancar",
"Start"
],
"{} (aturat a mà)": [
"{} (parado a mano)",
"{} (stopped by hand)"
],
"Atura només aquest contenidor (no es tornarà a engegar sol fins que l'arrenquis)": [
"Para solo este contenedor (no volverá a arrancar solo hasta que lo arranques)",
"Stop only this container (it will not start again by itself until you start it)"
],
"Arrenca aquest contenidor": [
"Arranca este contenedor",
"Start this container"
],
"Mentre estigui activat, l'agent l'arrenca sol cada vegada que el core està en marxa (també si el core s'ha arrencat des de la terminal o després de reiniciar); els contenidors que aturis un per un no es tornen a engegar fins que els arrenquis.": [
"Mientras esté activado, el agente lo arranca solo cada vez que el core está en marcha (también si el core se ha arrancado desde la terminal o tras reiniciar); los contenedores que pares uno a uno no vuelven a arrancar hasta que los arranques.",
"While enabled, the agent starts it by itself whenever the core is running (also if the core was started from the terminal or after a reboot); containers you stop one by one do not start again until you start them."
],
"No respon": [
"No responde",
"Not responding"
],
"El gNB encara té aquest mòbil connectat però no n'arriba res: tots els blocs de baixada fallen i no envia res de pujada. Sol ser un mòbil que ja se n'ha anat i el gNB encara no l'ha alliberat (no és mala cobertura).": [
"La gNB aún tiene este móvil conectado pero no llega nada de él: todos los bloques de bajada fallan y no envía nada de subida. Suele ser un móvil que ya se ha ido y la gNB aún no ha liberado (no es mala cobertura).",
"The gNB still has this phone connected but nothing arrives from it: every downlink block fails and it sends nothing uplink. Usually a phone that has already left and the gNB has not released yet (not bad coverage)."
],
"Es cau en arrencar ({} intents). Proper intent automàtic: {}.": [
"Se cae al arrancar ({} intentos). Próximo intento automático: {}.",
"Crashes on start ({} attempts). Next automatic attempt: {}."
],
"La base de dades de {} és d'una versió anterior de Kamailio: la taula {} és la versió {} i la imatge actual espera la {}.": [
"La base de datos de {} es de una versión anterior de Kamailio: la tabla {} es la versión {} y la imagen actual espera la {}.",
"The {} database comes from an older Kamailio: table {} is version {} and the current image expects {}."
],
"Passa quan es reconstrueix la imatge de Kamailio amb una base creada abans: el contenidor només crea les taules si la base no existeix. Cal actualitzar aquesta taula o tornar a crear la base (fes-ne una còpia abans).": [
"Pasa cuando se reconstruye la imagen de Kamailio con una base creada antes: el contenedor solo crea las tablas si la base no existe. Hay que actualizar esa tabla o volver a crear la base (haz una copia antes).",
"This happens when the Kamailio image is rebuilt over a database created earlier: the container only creates the tables if the database does not exist. Update that table or recreate the database (back it up first)."
],
"Sessions": [
"Sesiones",
"Sessions"
],
"Sessions de dades": [
"Sesiones de datos",
"Data sessions"
],
"Sessions PDU obertes a l'SMF: tancar-les, canviar-ne la IP o la QoS, i afegir fluxos amb QoS pròpia sense tallar.": [
"Sesiones PDU abiertas en el SMF: cerrarlas, cambiar su IP o su QoS, y añadir flujos con QoS propia sin cortar.",
"PDU sessions open in the SMF: close them, change their IP or QoS, and add flows with their own QoS without cutting."
],
"Canvia": [
"Cambiar",
"Change"
],
"Tancar la sessió": [
"Cerrar la sesión",
"Close the session"
],
"Reconnecta": [
"Reconectar",
"Reconnect"
],
"Desactiva": [
"Desactivar",
"Deactivate"
],
"Causa 39, «reactivation requested»: el mòbil torna a obrir la sessió de seguida": [
"Causa 39, «reactivation requested»: el móvil vuelve a abrir la sesión enseguida",
"Cause 39, «reactivation requested»: the phone opens the session again right away"
],
"Causa 36, desactivació normal": [
"Causa 36, desactivación normal",
"Cause 36, regular deactivation"
],
"Tancar la sessió {} de {} perquè en torni a obrir una?": [
"¿Cerrar la sesión {} de {} para que abra otra?",
"Close session {} of {} so that it opens a new one?"
],
"Desactivar la sessió {} de {}?": [
"¿Desactivar la sesión {} de {}?",
"Deactivate session {} of {}?"
],
"Molts mòbils la tornen a obrir sols al cap d'uns segons: perquè no torni, treu-li el DNN o barra l'abonat a Abonats.": [
"Muchos móviles la vuelven a abrir solos al cabo de unos segundos: para que no vuelva, quítale el DNN o bloquea el abonado en Abonados.",
"Many phones open it again by themselves after a few seconds: to keep it closed, remove the DNN or bar the subscriber in Subscribers."
],
"La sessió es tancarà i el mòbil n'obrirà una de nova (tall d'un o dos segons).": [
"La sesión se cerrará y el móvil abrirá una nueva (corte de uno o dos segundos).",
"The session will close and the phone will open a new one (a one or two second cut)."
],
"IP": [
"IP",
"IP"
],
"IP fixa": [
"IP fija",
"Static IP"
],
"buit = automàtica": [
"vacío = automática",
"empty = automatic"
],
"Desa (valdrà a la propera sessió)": [
"Guardar (valdrá en la próxima sesión)",
"Save (applies to the next session)"
],
"Desa i reconnecta": [
"Guardar y reconectar",
"Save and reconnect"
],
"Posar la IP fixa {} a {} ({})?": [
"¿Poner la IP fija {} a {} ({})?",
"Set static IP {} for {} ({})?"
],
"Treure la IP fixa a {} ({})?": [
"¿Quitar la IP fija a {} ({})?",
"Remove the static IP of {} ({})?"
],
"QoS per defecte (tota la sessió)": [
"QoS por defecto (toda la sesión)",
"Default QoS (whole session)"
],
"Prioritat ARP": [
"Prioridad ARP",
"ARP priority"
],
"Prioritat ARP: 1 la més alta, 15 la més baixa": [
"Prioridad ARP: 1 la más alta, 15 la más baja",
"ARP priority: 1 highest, 15 lowest"
],
"Màxim baixada": [
"Máximo bajada",
"Max downlink"
],
"Màxim pujada": [
"Máximo subida",
"Max uplink"
],
"AMBR de la sessió: màxim de tota la sessió. Buit = no el canvia": [
"AMBR de la sesión: máximo de toda la sesión. Vacío = no lo cambia",
"Session AMBR: maximum for the whole session. Empty = unchanged"
],
"Canviar la QoS per defecte de {} ({}) a 5QI {}?": [
"¿Cambiar la QoS por defecto de {} ({}) a 5QI {}?",
"Change the default QoS of {} ({}) to 5QI {}?"
],
"Flux dedicat, sense tallar": [
"Flujo dedicado, sin cortar",
"Dedicated flow, no cut"
],
"1 (veu)": [
"1 (voz)",
"1 (voice)"
],
"2 (vídeo)": [
"2 (vídeo)",
"2 (video)"
],
"Màxima baixada (Mbps)": [
"Máxima bajada (Mbps)",
"Max downlink (Mbps)"
],
"Màxima pujada (Mbps)": [
"Máxima subida (Mbps)",
"Max uplink (Mbps)"
],
"Garantida baixada": [
"Garantizada bajada",
"Guaranteed downlink"
],
"Garantida pujada": [
"Garantizada subida",
"Guaranteed uplink"
],
"= màxima": [
"= máxima",
"= maximum"
],
"tots": [
"todos",
"all"
],
"IP remota": [
"IP remota",
"Remote IP"
],
"qualsevol": [
"cualquiera",
"any"
],
"Port remot": [
"Puerto remoto",
"Remote port"
],
"IP o xarxa de l'altre extrem (servidor). Buit = qualsevol": [
"IP o red del otro extremo (servidor). Vacío = cualquiera",
"IP or network of the other end (server). Empty = any"
],
"Port de l'altre extrem (només UDP o TCP)": [
"Puerto del otro extremo (solo UDP o TCP)",
"Port of the other end (UDP or TCP only)"
],
"Afegeix el flux": [
"Añadir el flujo",
"Add the flow"
],
"{}/{} Mbps màx.": [
"{}/{} Mbps máx.",
"{}/{} Mbps max."
],
"{}/{} Mbps màx. · {}/{} garantits": [
"{}/{} Mbps máx. · {}/{} garantizados",
"{}/{} Mbps max. · {}/{} guaranteed"
],
"Esborrar aquest flux dedicat? El trànsit torna al flux per defecte.": [
"¿Borrar este flujo dedicado? El tráfico vuelve al flujo por defecto.",
"Delete this dedicated flow? Traffic goes back to the default flow."
],
"Slice: no es pot canviar dins d'una sessió. Canvia'l a Abonats i torna a registrar el mòbil (mode avió): el mòbil només demana slices que admet.": [
"Slice: no se puede cambiar dentro de una sesión. Cámbialo en Abonados y vuelve a registrar el móvil (modo avión): el móvil solo pide slices que admite.",
"Slice: it cannot change within a session. Change it in Subscribers and register the phone again (airplane mode): the phone only asks for slices it supports."
],
"Sessió (PSI)": [
"Sesión (PSI)",
"Session (PSI)"
],
"Fluxos QoS (5QI)": [
"Flujos QoS (5QI)",
"QoS flows (5QI)"
],
"oberta (activa)": [
"abierta (activa)",
"open (active)"
],
"oberta (en repòs)": [
"abierta (en reposo)",
"open (idle)"
],
"Cap sessió oberta.": [
"Ninguna sesión abierta.",
"No open sessions."
],
"L'SMF no té el pegat per tancar sessions: tancar-les no es pot, i la IP i la QoS per defecte es desen a l'abonat però no valen fins a la propera sessió (mode avió al mòbil). Els fluxos dedicats sí que funcionen.": [
"El SMF no tiene el parche para cerrar sesiones: no se pueden cerrar, y la IP y la QoS por defecto se guardan en el abonado pero no valen hasta la próxima sesión (modo avión en el móvil). Los flujos dedicados sí funcionan.",
"The SMF lacks the patch to close sessions: they cannot be closed, and the IP and default QoS are saved in the subscriber but only apply to the next session (airplane mode on the phone). Dedicated flows do work."
],
"Sessió tancada: el mòbil n'obrirà una de nova de seguida.": [
"Sesión cerrada: el móvil abrirá una nueva enseguida.",
"Session closed: the phone will open a new one right away."
],
"Sessió tancada (desactivació normal).": [
"Sesión cerrada (desactivación normal).",
"Session closed (regular deactivation)."
],
"IP fixa {} desada a l'abonat.": [
"IP fija {} guardada en el abonado.",
"Static IP {} saved in the subscriber."
],
"IP fixa treta: tornarà a rebre una IP automàtica.": [
"IP fija quitada: volverá a recibir una IP automática.",
"Static IP removed: it will get an automatic IP again."
],
"QoS per defecte desada a l'abonat.": [
"QoS por defecto guardada en el abonado.",
"Default QoS saved in the subscriber."
],
"Flux dedicat creat al PCF ({}): el mòbil el rep sense tallar la sessió.": [
"Flujo dedicado creado en el PCF ({}): el móvil lo recibe sin cortar la sesión.",
"Dedicated flow created in the PCF ({}): the phone gets it without cutting the session."
],
"El PCF ja no tenia aquest flux.": [
"El PCF ya no tenía este flujo.",
"The PCF no longer had this flow."
],
"Flux dedicat esborrat.": [
"Flujo dedicado borrado.",
"Dedicated flow deleted."
],
"La sessió s'ha tancat perquè el mòbil n'obri una amb el canvi.": [
"La sesión se ha cerrado para que el móvil abra una con el cambio.",
"The session was closed so the phone opens one with the change."
],
"Reconnecta tanca la sessió amb la causa 39 («reactivation requested»): el mòbil n'obre una de nova al moment. Desactiva fa servir la causa 36 (desactivació normal). Tots dos necessiten el pegat /pdu-release de l'SMF.": [
"Reconectar cierra la sesión con la causa 39 («reactivation requested»): el móvil abre una nueva al momento. Desactivar usa la causa 36 (desactivación normal). Los dos necesitan el parche /pdu-release del SMF.",
"Reconnect closes the session with cause 39 («reactivation requested»): the phone opens a new one at once. Deactivate uses cause 36 (regular deactivation). Both need the SMF /pdu-release patch."
],
"La IP i el slice no poden canviar dins d'una sessió (norma 3GPP): es desa el valor a l'abonat i es reconnecta. Open5GS no aparta les IP fixes del repartiment automàtic: fes servir la part alta de la xarxa dels mòbils{}.": [
"La IP y el slice no pueden cambiar dentro de una sesión (norma 3GPP): se guarda el valor en el abonado y se reconecta. Open5GS no aparta las IP fijas del reparto automático: usa la parte alta de la red de los móviles{}.",
"The IP and slice cannot change within a session (3GPP rule): the value is saved in the subscriber and the session reconnects. Open5GS does not keep static IPs out of automatic allocation: use the upper part of the phones' network{}."
],
"Els fluxos dedicats es demanen al PCF per la interfície N5, com fa l'IMS amb les trucades: el mòbil rep una modificació de la sessió amb un flux nou (5QI, velocitat garantida i màxima) per al trànsit indicat, i la resta segueix pel flux per defecte. El PCF només accepta el 5QI 1 i 2, i els que tingui a qos_profiles de pcf.yaml. Es perden quan la sessió es tanca.": [
"Los flujos dedicados se piden al PCF por la interfaz N5, como hace el IMS con las llamadas: el móvil recibe una modificación de la sesión con un flujo nuevo (5QI, velocidad garantizada y máxima) para el tráfico indicado, y el resto sigue por el flujo por defecto. El PCF solo acepta el 5QI 1 y 2, y los que tenga en qos_profiles de pcf.yaml. Se pierden cuando la sesión se cierra.",
"Dedicated flows are requested from the PCF over the N5 interface, as IMS does for calls: the phone gets a session modification with a new flow (5QI, guaranteed and maximum rate) for the given traffic, and the rest stays on the default flow. The PCF only accepts 5QI 1 and 2, plus those in qos_profiles of pcf.yaml. They are lost when the session closes."
],
"La taula {} de {} té la versió {} i Kamailio espera la {}.": [
"La tabla {} de {} tiene la versión {} y Kamailio espera la {}.",
"Table {} in {} is at version {} and Kamailio expects {}."
],
"Comprova la versió de la imatge i fes una còpia de la base de dades abans de migrar la taula.": [
"Comprueba la versión de la imagen y haz una copia de la base de datos antes de migrar la tabla.",
"Check the image version and back up the database before migrating the table."
],
"PLMN · Comprova la xarxa seleccionada i el PLMN de la SIM.": [
"PLMN · Comprueba la red seleccionada y el PLMN de la SIM.",
"PLMN · Check the selected network and SIM PLMN."
],
"TA · Comprova el TAC del gNB i les àrees admeses per l’AMF.": [
"TA · Comprueba el TAC del gNB y las áreas admitidas por el AMF.",
"TA · Check the gNB TAC and the areas served by the AMF."
],
"Roaming · Revisa els permisos de la SIM en aquesta àrea.": [
"Roaming · Revisa los permisos de la SIM en esta área.",
"Roaming · Check SIM permissions in this area."
],
"MAC · Compara K i OP/OPc de la SIM i de l’abonat.": [
"MAC · Compara K y OP/OPc de la SIM y del abonado.",
"MAC · Compare SIM and subscriber K and OP/OPc."
],
"SQN · Comprova si la resincronització ha acabat amb un registre.": [
"SQN · Comprueba si la resincronización terminó con un registro.",
"SQN · Check for registration after resynchronization."
],
"Congestió · Revisa la càrrega de l’AMF.": [
"Congestión · Revisa la carga del AMF.",
"Congestion · Check AMF load."
],
"NSSAI · Compara SST i SD del gNB, l’AMF i l’abonat.": [
"NSSAI · Compara SST y SD del gNB, el AMF y el abonado.",
"NSSAI · Compare SST and SD across the gNB, AMF and subscriber."
],
"Últimes incidències de registre · AMF": [
"Últimas incidencias de registro · AMF",
"Recent registration issues · AMF"
],
"Registre posterior completat.": [
"Registro posterior completado.",
"Subsequent registration completed."
],
"Consulta els registres de l’AMF i de l’AUSF a aquesta hora.": [
"Consulta los registros del AMF y del AUSF a esa hora.",
"Check AMF and AUSF logs at that time."
],
"Sense dades": [
"Sin datos",
"No data"
],
"Interfícies 5G": [
"Interfaces 5G",
"5G interfaces"
],
"Últim esdeveniment per interfície i paquets acumulats de l’UPF. No és una prova de connectivitat.": [
"Último evento por interfaz y paquetes acumulados del UPF. No confirma la conectividad actual.",
"Last event per interface and cumulative UPF packets. Current connectivity is unverified."
],
"Obre cada enllaç per veure’n els detalls. Els colors de senyalització indiquen l’últim esdeveniment.": [
"Abre cada enlace para ver los detalles. Los colores de señalización indican el último evento.",
"Open each link for details. Signalling colours reflect the last event."
],
"Trànsit IP dels túnels, separat dels comptadors N3.": [
"Tráfico IP de los túneles, separado de los contadores N3.",
"IP tunnel traffic, separate from N3 counters."
],
"Interfícies 5G · Sense dades": [
"Interfaces 5G · Sin datos",
"5G interfaces · No data"
],
"Associated": [
"Asociado",
"Associated"
],
"De-associated": [
"Desasociado",
"De-associated"
]
};
  // entrades amb parts variables ({} o {0}{1}...) -> expressions regulars
  const esc = (s) => s.replace(/[.*+?^$()|[\]\\]/g, '\\$&');
  const TPL = [];
  for (const [k, v] of Object.entries(D)) {
    if (!k.includes('{}')) continue;
    const re = new RegExp('^' + k.split('{}').map(esc).join('([\\s\\S]*?)') + '$');
    TPL.push([re, v]);
  }
  TPL.sort((a, b) => b[0].source.length - a[0].source.length);   // les més concretes primer

  let lang = 'es';
  try {
    const d = localStorage.getItem('panel5g-idioma');
    if (d && IDIOMES[d]) lang = d;
    else {
      const n = (navigator.language || 'es').slice(0, 2);
      lang = n === 'ca' ? 'ca' : n === 'en' ? 'en' : 'es';
    }
  } catch (e) { /* sense localStorage: castellà */ }

  function omple(out, vals) {
    let i = 0;
    return out.replace(/\{(\d*)\}/g, (_, n) => (n === '' ? vals[i++] : vals[+n]) ?? '');
  }
  function una(s) {
    const v = D[s];
    if (v) return v[COL[lang]];
    for (const [re, o] of TPL) {
      const m = s.match(re);
      if (m) return omple(o[COL[lang]], m.slice(1).map(una));
    }
    return s;
  }
  function tr(s) {
    if (lang === 'ca' || typeof s !== 'string' || !s.trim()) return s;
    if (s.includes('\n')) return s.split('\n').map(tr).join('\n');
    const m = s.match(/^(\s*)([\s\S]*?)(\s*)$/);
    const t = una(m[2]);
    return t === m[2] ? s : m[1] + t + m[3];
  }

  const SALTA = new Set(['SCRIPT', 'STYLE', 'PRE', 'CODE', 'TEXTAREA', 'INPUT']);
  const salta = (el) => !el || SALTA.has(el.tagName) || (el.closest && el.closest('[data-sense-traduir], pre, code, .log, #idioma'));
  const ATTR = ['title', 'placeholder', 'aria-label'];

  function text(n) {
    if (salta(n.parentElement)) return;
    // si l'aplicació ha canviat el text (no és la nostra traducció), és un original nou
    if (n.__orig === undefined || n.nodeValue !== n.__tr) n.__orig = n.nodeValue;
    const t = tr(n.__orig);
    n.__tr = t;
    if (n.nodeValue !== t) n.nodeValue = t;
  }
  function atributs(el) {
    el.__oa = el.__oa || {}; el.__ta = el.__ta || {};
    for (const a of ATTR) {
      const v = el.getAttribute(a);
      if (v == null) continue;
      if (el.__oa[a] === undefined || v !== el.__ta[a]) el.__oa[a] = v;
      const t = tr(el.__oa[a]);
      el.__ta[a] = t;
      if (v !== t) el.setAttribute(a, t);
    }
  }
  function arbre(root) {
    if (root.nodeType === 3) { text(root); return; }
    if (root.nodeType !== 1 || salta(root)) return;
    atributs(root);
    const w = document.createTreeWalker(root, NodeFilter.SHOW_TEXT | NodeFilter.SHOW_ELEMENT);
    let n;
    while ((n = w.nextNode())) {
      if (n.nodeType === 3) text(n);
      else if (!salta(n)) atributs(n);
    }
  }

  const obs = new MutationObserver((ms) => {
    for (const m of ms) {
      if (m.type === 'characterData') text(m.target);
      else if (m.type === 'attributes') { if (!salta(m.target)) atributs(m.target); }
      else m.addedNodes.forEach(arbre);
    }
  });

  // confirm/alert/prompt de l'aplicació
  for (const f of ['confirm', 'alert', 'prompt']) {
    const o = window[f].bind(window);
    window[f] = (msg, ...r) => o(tr(String(msg ?? '')), ...r);
  }

  function selector() {
    const box = document.createElement('div');
    box.id = 'idioma';
    box.setAttribute('role', 'group');
    box.setAttribute('aria-label', 'Idioma / Language');
    for (const [k, nom] of Object.entries(IDIOMES)) {
      const b = document.createElement('button');
      b.type = 'button'; b.textContent = nom; b.dataset.lang = k;
      b.title = { es: 'Español', en: 'English', ca: 'Català' }[k];
      b.addEventListener('click', () => posa(k));
      box.append(b);
    }
    document.body.append(box);
  }
  function marca() {
    document.documentElement.lang = lang;
    document.querySelectorAll('#idioma button').forEach((b) => b.classList.toggle('actiu', b.dataset.lang === lang));
  }
  function posa(k) {
    lang = k;
    try { localStorage.setItem('panel5g-idioma', k); } catch (e) { /* res */ }
    marca();
    arbre(document.body);
    if (document.__titol === undefined) document.__titol = document.title;
    document.title = tr(document.__titol);
  }

  window.I18N = { tr: (s) => tr(s), idioma: () => lang, posa };
  document.addEventListener('DOMContentLoaded', () => {
    selector();
    posa(lang);
    obs.observe(document.body, { childList: true, subtree: true, characterData: true, attributes: true, attributeFilter: ATTR });
  });
})();
