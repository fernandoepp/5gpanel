package com.som5g.tools

/** Ports TCP que es proven a l'escaneig (els habituals d'un core 5G de laboratori). */
object PortNames {
  val PORTS: Map<Int, String> = linkedMapOf(
    22 to "SSH", 80 to "HTTP", 443 to "HTTPS", 3000 to "WebUI Open5GS", 3868 to "Diameter",
    5201 to "iperf3", 7777 to "SBI", 8080 to "HTTP", 8443 to "panel5g", 8554 to "RTSP",
    8888 to "HLS", 9091 to "mètriques Open5GS", 9544 to "agent5g", 9998 to "mètriques vídeo",
    27017 to "MongoDB",
  )

  /** Ports que es proven als equips que no responen al ping (tallafocs que bloqueja ICMP). */
  val QUICK = listOf(22, 80, 443, 8554)

  fun describe(open: List<Int>) = open.joinToString(" ") { p -> PORTS[p]?.let { "$p($it)" } ?: "$p" }
}
