package com.som5g.tools

/** Interpreta la sortida de /system/bin/ping (toybox/iputils) i utilitats d'adreces. Kotlin pur. */
object PingParser {

  private val REPLY = Regex("""bytes from ([^\s:]+):?.*?time[=<]([0-9.]+)\s*ms""")
  private val FROM = Regex("""^From ([^\s:]+)""", RegexOption.IGNORE_CASE)
  private val EXCEEDED = Regex("""(time to live exceeded|ttl exceeded)""", RegexOption.IGNORE_CASE)

  data class Reply(val from: String, val rttMs: Double)

  fun reply(line: String): Reply? =
    REPLY.find(line)?.let { Reply(it.groupValues[1], it.groupValues[2].toDouble()) }

  /** Resultat d'un ping amb TTL limitat (un salt del traceroute). */
  sealed class Hop {
    data class Router(val ip: String) : Hop()
    data class Reached(val ip: String, val rttMs: Double) : Hop()
    data object Timeout : Hop()
  }

  fun hop(output: String): Hop {
    for (line in output.lineSequence()) {
      reply(line)?.let { return Hop.Reached(it.from, it.rttMs) }
      if (EXCEEDED.containsMatchIn(line)) FROM.find(line.trim())?.let { return Hop.Router(it.groupValues[1]) }
    }
    return Hop.Timeout
  }

  /** Adreces d'una xarxa IPv4 "a.b.c.d/n" (n >= 22 per no escanejar milers d'equips). */
  fun hosts(cidr: String): List<String> {
    val (ip, bitsS) = cidr.trim().split('/').let { if (it.size == 2) it[0] to it[1] else it[0] to "24" }
    val bits = bitsS.toIntOrNull()?.takeIf { it in 22..32 } ?: throw IllegalArgumentException("màscara /22-/32")
    val parts = ip.split('.').map { it.toIntOrNull() ?: throw IllegalArgumentException("IP") }
    require(parts.size == 4 && parts.all { it in 0..255 }) { "IP" }
    val addr = parts.fold(0L) { a, b -> (a shl 8) or b.toLong() }
    val mask = if (bits == 0) 0L else (0xFFFFFFFFL shl (32 - bits)) and 0xFFFFFFFFL
    val net = addr and mask
    val size = 1L shl (32 - bits)
    val range = if (size <= 2) (0 until size) else (1 until size - 1) // sense xarxa ni difusió
    return range.map { toIp(net + it) }
  }

  fun toIp(v: Long) = "${(v shr 24) and 255}.${(v shr 16) and 255}.${(v shr 8) and 255}.${v and 255}"
}
