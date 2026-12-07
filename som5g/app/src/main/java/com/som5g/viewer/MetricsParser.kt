package com.som5g.viewer

/**
 * Llegeix la llista de càmeres de les mètriques de MediaMTX (format Prometheus, port 9998):
 *   paths{name="cam1",state="ready"} 1
 *   paths_bytes_received{name="cam1",state="ready"} 987726
 *   paths_readers{name="cam1",readerType="",state="ready"} 0
 * No cal la clau de l'API: el kit del core dona permís "metrics" a tothom (només lectura).
 */
object MetricsParser {

  data class PathInfo(val name: String, val ready: Boolean, val bytesReceived: Long, val readers: Int)

  private val LINE = Regex("""^(\w+)\{([^}]*)\}\s+([0-9.eE+\-]+)\s*$""")
  private val LABEL = Regex("""(\w+)="((?:[^"\\]|\\.)*)"""")

  fun parse(text: String): List<PathInfo> {
    val ready = LinkedHashMap<String, Boolean>()
    val bytes = HashMap<String, Long>()
    val readers = HashMap<String, Int>()
    for (raw in text.lineSequence()) {
      val line = raw.trim()
      if (line.isEmpty() || line.startsWith("#")) continue
      val m = LINE.matchEntire(line) ?: continue
      val metric = m.groupValues[1]
      if (!metric.startsWith("paths")) continue
      val labels = LABEL.findAll(m.groupValues[2]).associate { it.groupValues[1] to it.groupValues[2] }
      val name = labels["name"] ?: continue
      val value = m.groupValues[3].toDoubleOrNull() ?: continue
      when (metric) {
        "paths" -> ready[name] = (labels["state"] == "ready") && value > 0
        "paths_bytes_received" -> bytes[name] = value.toLong()
        "paths_readers" -> readers[name] = (readers[name] ?: 0) + value.toInt()
      }
    }
    return ready.map { (n, r) -> PathInfo(n, r, bytes[n] ?: 0L, readers[n] ?: 0) }.sortedBy { it.name }
  }
}
