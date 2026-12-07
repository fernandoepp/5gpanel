# SOM5G: app Android de herramientas 5G

App en Kotlin para Android Studio (**Android Studio Rabbit 2**, estable). Menú principal con:
- **Emitir vídeo**: cámara del móvil → servidor de vídeo del core (MediaMTX, contenedor `streaming5g`
  junto al UPF). Sigue emitiendo en segundo plano (notificación con estado, fps, tasa y botón *Parar*).
- **Ver cámaras**: lista de las cámaras que emiten al core (como la pestaña Streaming del panel) y
  reproductor RTSP por TCP con poco retardo.

## Abrir y compilar
1. Android Studio → *Open* → carpeta `som5g/` (no la raíz del repositorio).
2. Deja que sincronice Gradle (usa el *wrapper*: Gradle 9.7.1, plugin Android 9.3.2, JDK 17 o superior).
3. Conecta el móvil con *depuración USB* y pulsa ▶.

Sin Android Studio: cada cambio de `som5g/` en `main` compila el APK y lo publica en un enlace fijo.
Ábrelo desde el navegador del móvil (no hace falta cuenta de GitHub):
**https://github.com/fernandoepp/5gpanel/releases/download/som5g-latest/som5g.apk**
Android pedirá permitir *instalar apps de origen desconocido* para el navegador; es un APK de depuración.

Requisitos: Android 8.0 o superior. Librería de emisión: [RootEncoder](https://github.com/pedroSG94/RootEncoder) 2.8.2 (JitPack).

## Uso (pantalla *Vídeo en directo*)
1. En el panel: pestaña **Streaming → Activar**.
2. En el móvil (conectado al 5G): ⚙ → servidor `172.22.0.60` (o `172.23.0.60` con el UPF separado), protocolo y nombre del camino.
   *Comprobar servidor* abre una conexión TCP al 8554 para ver si llega.
3. **EMITIR**. El vídeo aparece en el panel (pestaña Streaming) o en `http://IP:8888/<camino>/`.

### Qué se ve en pantalla
| Dato | De dónde sale |
|---|---|
| **FPS enviados: real / configurado** | Imágenes que salen del codificador cada segundo (no las de la cámara). |
| **Calidad** | Resolución, códec y cada cuántos segundos va una imagen clave. |
| **Tasa: real / objetivo** | Real: bits/s que salen por la red (media suavizada). Objetivo: lo pedido al codificador. |
| **Cola / red / descartados** | Datos pendientes de enviar; *INSUFICIENTE* si la red no da para la tasa pedida. |

### Qué se puede cambiar y cuándo
| Parámetro | Dónde | En directo |
|---|---|---|
| Tasa de vídeo | Barra *Tasa* o ⚙ | Sí, **sin cortar** |
| FPS, resolución | Desplegables de abajo o ⚙ | Sí, reinicia el codificador (corte de 1–2 s, mismo camino) |
| Imagen clave, códec, audio | ⚙ | Igual que FPS |
| Servidor, protocolo, puerto, camino, latencia SRT | ⚙ | Vuelve a conectar |

## Protocolos y el NAT del UPF
| Protocolo | URL que genera | Nota |
|---|---|---|
| **RTSP por TCP** (por defecto, como Larix) | `rtsp://IP:8554/cam1` | Pasa por el NAT; TCP reenvía lo perdido. |
| SRT | `srt://IP:8890?streamid=publish:cam1&latency=2000` | Recupera pérdidas solo si la latencia es 3-4 veces el RTT de la radio (se han visto ~700 ms). |
| RTSP por UDP | `rtsp://IP:8554/cam1` | Detrás del NAT del UPF MediaMTX corta a los 10 s. Solo para comparar. |

H.265 ocupa menos, pero el visor WebRTC del panel puede no mostrarlo en todos los navegadores: para el panel, H.264.
El audio va en AAC: lo guarda MediaMTX, pero el visor WebRTC del panel no lo reproduce (WebRTC solo admite Opus).

## Calidad (v0.2, comparada con Larix)
- H.264 perfil **High** (si el móvil no lo admite, baja a Main y luego Baseline; en pantalla se ve el que se usa).
  Sin indicarlo, muchos móviles codifican en Baseline: a la misma tasa se ve peor.
- Imagen clave cada **2 s** (antes 1 s: se gastaban más bits en imágenes clave).
- **Tasa adaptativa** (activable en ⚙): si la cola de envío crece, baja la tasa y luego la vuelve a subir hasta la
  configurada. Evita que la cola de subida de la radio dispare el retardo (RTT de 700 ms en la primera prueba).
- El codificador va en tasa constante (CBR) cuando el móvil lo admite (lo fija la librería).

## Segundo plano y orientación
- La emisión la hace un *servicio en primer plano* (cámara + micrófono): sigue con la pantalla apagada o con
  otra app delante. Android 13+ pide permiso de notificaciones (si se niega, emite igual pero sin aviso visible).
- La pantalla gira libremente. La orientación del vídeo **enviado** se elige en ⚙ (horizontal o vertical);
  la imagen se mantiene derecha aunque se gire el móvil.

## Nombre del camino
Por defecto `som5g_<modelo>` (p. ej. `som5g_sm_a556b`). Si dos cámaras publican con el mismo nombre,
MediaMTX expulsa a la primera y las dos entran en un bucle de reconexión («broken pipe»).

## Si se queda «Conectando» (v0.4)
- Con RTSP, antes de emitir se prueba la conexión TCP al servidor (3 s): si no responde, sale el motivo al momento.
- Si en 25 s no se llega a «EN DIRECTO», se para y se muestra el último error (también en pantalla, «Último error»).
- Pantalla **Registro** (botón 📋 en la emisión o en el menú): conexiones, errores, reintentos, cambios del modo
  automático y, opcionalmente, el logcat de la app (incluye la librería de vídeo). Se puede copiar o compartir.

## Calidad automática por CQI (v0.4)
Casilla **AUTO** en la barra de abajo (o en ⚙). El CQI (1-15) es la calidad del canal que el móvil comunica a la
antena. Para cada valor hay una fila (resolución, fps, kbit/s) editable: mantener pulsado AUTO o ⚙ > *Editar tabla CQI*.
- Fuente del CQI: el informe CSI del módem si Android lo da (API 33+ y según fabricante); si no, se estima con la
  SINR (umbrales aproximados de la tabla CQI 1 de 3GPP 38.214) y, en último caso, con la RSRP (poco fiable).
- Se usa la mediana de 3 s. La tasa cambia al momento; resolución/fps solo si el nuevo valor aguanta 8 s y han pasado
  15 s desde el último cambio (cada cambio corta 1-2 s). Si el CQI cae 3 escalones o más, baja en 2 s.
- Sin lectura de CQI (p. ej. por Wi-Fi) se usan los valores manuales.

## Información de red y herramientas (v0.4)
- **Información de red**: operador y PLMN, 5G SA / NSA, celda servidora (NCI, PCI, TAC, NR-ARFCN con frecuencia,
  bandas), vecinas, señal (SS-RSRP/RSRQ/SINR, CSI, CQI) y datos IP (IP del core, pasarela, DNS, MTU). Pide permisos de
  ubicación (Android lo exige para ver la celda) y de estado del teléfono (para saber si es SA o NSA).
- **Herramientas de red**: IP asignada, ping, traceroute (ping con TTL creciente), escaneo de una red /22-/32 (ping +
  puertos habituales del core) e iperf3 propio (TCP, subida/bajada, varios flujos) contra un `iperf3 -s` normal:
  `docker run --rm -p 5201:5201 networkstatic/iperf3 -s`.

## Modo directo móvil a móvil (v0.5)
⚙ > *Modo directo*: el móvil que emite hace de servidor RTSP (librería RTSP-Server, puerto 8554) y el otro lo abre en
*Ver cámaras > Ver un móvil directamente* con su IP (la que da el core, p. ej. 192.168.100.2). En 5G no hay enlace
directo por radio entre móviles (el *sidelink* PC5 no lo tienen ni el móvil ni ocudu): el tráfico va radio → UPF →
radio, igual que con MediaMTX, pero sin pasar por el servidor. El UPF tiene que dejar pasar tráfico entre móviles.

Para comparar rutas, el reproductor muestra la ruta y el RTT de ping al origen. **Retardo de vidre a vidre**: botón ⏱
en el reproductor = reloj en milisegundos; enfoca ese reloj con la cámara del móvil que emite y haz una captura: la
diferencia entre el reloj real y el que sale dentro del vídeo es el retardo total (con un solo reloj, sin sincronizar).

## Ver cámaras
La lista sale de `http://IP:9998/metrics` (métricas de MediaMTX, solo lectura, sin clave), así que el core dice qué
canales hay y se eligen tocándolos. Hace falta el core v21 o posterior: al arrancar, el agente pone al día la
configuración de MediaMTX él solo. Si el servidor escrito no contesta, la app prueba 172.22.0.60 y 172.23.0.60.
También se puede ver una cámara escribiendo su nombre. Reproducción: `rtsp://IP:8554/<camino>` por TCP (Media3).

## Estructura
```
som5g/app/src/main/java/com/som5g/
  MainActivity.kt                 menú principal
  log/                            registro de la app (AppLog) y su pantalla
  radio/                          CQI: tabla, estimador, control automático, lectura de señal, cálculos ARFCN
  netinfo/                        información de red
  tools/                          ping/traceroute/escaneo, cliente iperf3 (con pruebas)
  streaming/StreamConfig.kt       parámetros, URL y validación (Kotlin puro, con pruebas)
  streaming/StreamConfigStore.kt  guarda la última configuración y la tabla CQI
  streaming/StreamService.kt      motor de emisión + notificación (segundo plano) + modo automático
  streaming/StreamingActivity.kt  previsualización, datos en pantalla y diálogo de parámetros
  streaming/CqiTableActivity.kt   tabla del modo automático
  viewer/                         lista de cámaras (métricas) y reproductor
```
Textos en castellano (por defecto), catalán (`values-ca`) e inglés (`values-en`).
