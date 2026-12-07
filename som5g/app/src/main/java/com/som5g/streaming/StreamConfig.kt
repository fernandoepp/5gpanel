package com.som5g.streaming

/**
 * Paràmetres d'una emissió de vídeo cap al servidor de vídeo del core (MediaMTX, contenidor
 * streaming5g al costat de l'UPF: 172.22.0.60, o 172.23.0.60 amb l'UPF separat).
 *
 * Kotlin pur (sense Android) perquè es pugui provar amb tests unitaris.
 */
data class StreamConfig(
  val server: String = DEFAULT_SERVER,
  val protocol: Protocol = Protocol.SRT,
  /** 0 = port per defecte del protocol (SRT 8890, RTSP 8554). */
  val port: Int = 0,
  /** Nom del camí a MediaMTX (es veurà així a la pestanya Streaming del panell). */
  val path: String = "cam1",
  val resolution: Resolution = Resolution.HD720,
  val fps: Int = 30,
  /** Taxa de vídeo objectiu, en kbit/s. */
  val videoKbps: Int = 2500,
  /** Interval entre imatges clau (I-frames), en segons. */
  val keyframeSec: Int = 1,
  val codec: Codec = Codec.H264,
  val audio: Boolean = true,
  /** Latència SRT (memòria per recuperar pèrdues), en ms. */
  val srtLatencyMs: Int = 200,
) {

  enum class Protocol(val defaultPort: Int) {
    /** SRT sobre UDP: recupera pèrdues i travessa el NAT de l'UPF. Recomanat. */
    SRT(8890),
    /** RTSP amb el vídeo intercalat a la connexió TCP: travessa el NAT de l'UPF. */
    RTSP_TCP(8554),
    /** RTSP amb RTP per UDP: darrere del NAT de l'UPF MediaMTX talla la sessió als 10 s. */
    RTSP_UDP(8554),
  }

  enum class Codec { H264, H265 }

  enum class Resolution(val width: Int, val height: Int, val label: String) {
    SD240(426, 240, "240p"),
    SD360(640, 360, "360p"),
    SD480(854, 480, "480p"),
    HD720(1280, 720, "720p"),
    HD1080(1920, 1080, "1080p");

    override fun toString() = "$label ($width×$height)"
  }

  val effectivePort: Int get() = if (port in 1..65535) port else protocol.defaultPort

  /** URL completa que s'envia a l'emissor. */
  fun url(): String {
    val host = hostForUrl(server.trim())
    val name = path.trim().trim('/')
    return when (protocol) {
      Protocol.SRT -> "srt://$host:$effectivePort?streamid=publish:$name&latency=$srtLatencyMs"
      Protocol.RTSP_TCP, Protocol.RTSP_UDP -> "rtsp://$host:$effectivePort/$name"
    }
  }

  /** URL per mirar el vídeo (HLS de MediaMTX) des d'un navegador. */
  fun viewerUrl(): String = "http://${hostForUrl(server.trim())}:8888/${path.trim().trim('/')}/"

  /** Llista d'errors (claus de text); buida si la configuració és vàlida. */
  fun validate(): List<Problem> {
    val p = mutableListOf<Problem>()
    if (!isValidHost(server.trim())) p += Problem.SERVER
    if (!PATH_RE.matches(path.trim().trim('/'))) p += Problem.PATH
    if (port != 0 && port !in 1..65535) p += Problem.PORT
    if (fps !in FPS_RANGE) p += Problem.FPS
    if (videoKbps !in KBPS_RANGE) p += Problem.BITRATE
    if (keyframeSec !in 1..10) p += Problem.KEYFRAME
    if (srtLatencyMs !in 20..8000) p += Problem.SRT_LATENCY
    return p
  }

  enum class Problem { SERVER, PATH, PORT, FPS, BITRATE, KEYFRAME, SRT_LATENCY }

  /** Cal reiniciar el codificador (i, si s'emet, l'emissió) per passar de `this` a `other`? */
  fun needsRestart(other: StreamConfig): Boolean =
    resolution != other.resolution || fps != other.fps || keyframeSec != other.keyframeSec ||
      codec != other.codec || audio != other.audio

  /** Cal tornar a connectar amb el servidor? */
  fun needsReconnect(other: StreamConfig): Boolean = url() != other.url() || protocol != other.protocol

  companion object {
    const val DEFAULT_SERVER = "172.22.0.60"
    val FPS_RANGE = 1..60
    val KBPS_RANGE = 100..50_000
    val FPS_CHOICES = listOf(5, 10, 15, 20, 24, 25, 30, 60)
    private val PATH_RE = Regex("^[A-Za-z0-9_\\-.~]{1,64}(/[A-Za-z0-9_\\-.~]{1,64}){0,3}$")
    private val HOSTNAME_RE = Regex("^(?=.{1,253}$)([A-Za-z0-9]([A-Za-z0-9-]{0,61}[A-Za-z0-9])?)(\\.[A-Za-z0-9]([A-Za-z0-9-]{0,61}[A-Za-z0-9])?)*$")

    fun isValidHost(h: String): Boolean {
      if (h.isEmpty()) return false
      if (h.contains(':')) return IPV6_RE.matches(h)
      val parts = h.split('.')
      if (parts.size == 4 && parts.all { it.isNotEmpty() && it.all(Char::isDigit) }) {
        return parts.all { it.length <= 3 && it.toInt() in 0..255 }
      }
      return HOSTNAME_RE.matches(h) && !h.all { it.isDigit() || it == '.' }
    }

    private val IPV6_RE = Regex("^[0-9A-Fa-f:]{2,39}$")

    private fun hostForUrl(h: String) = if (h.contains(':')) "[$h]" else h
  }
}
