package com.som5g.tools

import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.concurrent.thread

/**
 * Client iperf3 (TCP) escrit en Kotlin: parla el protocol de control d'iperf3 3.x, així que
 * funciona contra un `iperf3 -s` normal. Kotlin pur (només sockets de Java) per poder-lo provar.
 *
 * Protocol (iperf_api.h): galeta de 37 bytes; el servidor envia estats d'1 byte; els JSON van
 * precedits de la longitud (4 bytes, big-endian).
 */
class Iperf3Client(
  private val host: String,
  private val port: Int = 5201,
  private val seconds: Int = 10,
  /** true = el servidor envia (baixada, com `iperf3 -R`); false = el mòbil envia (pujada). */
  private val reverse: Boolean = false,
  private val parallel: Int = 1,
  private val blockSize: Int = 128 * 1024,
) {
  /** Una mostra per segon: interval (s) i bits/s. */
  fun interface Progress {
    fun onInterval(second: Int, bitsPerSecond: Double)
  }

  data class Result(val bytes: Long, val seconds: Double, val serverBytes: Long?) {
    /** Pujada: compta el que diu el servidor que ha rebut; baixada: el que ha rebut el mòbil. */
    val bitsPerSecond: Double get() = 8.0 * (serverBytes ?: bytes) / seconds
  }

  class IperfException(msg: String) : IOException(msg)

  private val cancelled = AtomicBoolean(false)

  fun cancel() = cancelled.set(true)

  fun run(progress: Progress? = null): Result {
    val cookie = UUID.randomUUID().toString().replace("-", "").padEnd(36, 'x').take(36)
    val control = Socket()
    control.connect(InetSocketAddress(host, port), 5000)
    control.soTimeout = (seconds + 15) * 1000
    control.tcpNoDelay = true
    val cin = DataInputStream(control.getInputStream())
    val cout = DataOutputStream(control.getOutputStream())
    val streams = mutableListOf<Socket>()
    val bytes = AtomicLong(0)
    val running = AtomicBoolean(false)
    val workers = mutableListOf<Thread>()
    var startNs = 0L
    var endNs = 0L
    var serverBytes: Long? = null

    try {
      cout.write(cookieBytes(cookie)); cout.flush()
      loop@ while (true) {
        val state = cin.readByte().toInt()
        when (state) {
          PARAM_EXCHANGE -> writeJson(cout, params())
          CREATE_STREAMS -> repeat(parallel) {
            val s = Socket()
            s.connect(InetSocketAddress(host, port), 5000)
            s.tcpNoDelay = true
            s.getOutputStream().apply { write(cookieBytes(cookie)); flush() }
            streams += s
          }
          TEST_START -> {}
          TEST_RUNNING -> {
            running.set(true)
            startNs = System.nanoTime()
            for (s in streams) workers += thread(name = "iperf3-data") { dataLoop(s, running, bytes) }
            // Temporitzador: el client és qui acaba la prova
            var last = 0L
            for (sec in 1..seconds) {
              val until = startNs + sec * 1_000_000_000L
              while (System.nanoTime() < until) {
                if (cancelled.get()) break
                Thread.sleep(20)
              }
              val now = bytes.get()
              progress?.onInterval(sec, 8.0 * (now - last))
              last = now
              if (cancelled.get()) break
            }
            running.set(false)
            endNs = System.nanoTime()
            cout.writeByte(TEST_END); cout.flush()
          }
          EXCHANGE_RESULTS -> {
            val dur = (endNs - startNs) / 1e9
            writeJson(cout, results(bytes.get(), dur))
            val serverJson = readJson(cin)
            serverBytes = sumStreamBytes(serverJson)
          }
          DISPLAY_RESULTS -> {
            cout.writeByte(IPERF_DONE); cout.flush()
            break@loop
          }
          IPERF_DONE -> break@loop
          SERVER_TERMINATE -> throw IperfException("el servidor ha acabat la prova")
          ACCESS_DENIED -> throw IperfException("servidor ocupat (ja hi ha una altra prova)")
          SERVER_ERROR -> {
            val ierr = runCatching { cin.readInt() }.getOrDefault(0)
            throw IperfException("error del servidor (i_errno=$ierr)")
          }
          else -> {} // IPERF_START i altres: res a fer
        }
      }
    } finally {
      running.set(false)
      streams.forEach { runCatching { it.close() } }
      workers.forEach { runCatching { it.join(2000) } }
      runCatching { control.close() }
    }
    val dur = if (endNs > startNs) (endNs - startNs) / 1e9 else seconds.toDouble()
    return Result(bytes.get(), dur, if (reverse) null else serverBytes)
  }

  private fun dataLoop(s: Socket, running: AtomicBoolean, bytes: AtomicLong) {
    try {
      if (reverse) {
        val inp = s.getInputStream()
        val buf = ByteArray(blockSize)
        while (true) {
          val n = inp.read(buf)
          if (n < 0) break
          if (running.get()) bytes.addAndGet(n.toLong())
        }
      } else {
        val out = s.getOutputStream()
        val buf = ByteArray(blockSize)
        while (running.get()) {
          out.write(buf)
          bytes.addAndGet(buf.size.toLong())
        }
      }
    } catch (_: IOException) {
      // socket tancat en acabar
    }
  }

  private fun params(): String = buildString {
    append("{\"tcp\":true,\"omit\":0,\"time\":").append(seconds)
    append(",\"num\":0,\"blockcount\":0,\"parallel\":").append(parallel)
    if (reverse) append(",\"reverse\":true")
    append(",\"len\":").append(blockSize)
    append(",\"pacing_timer\":1000,\"client_version\":\"3.17\"}")
  }

  private fun results(total: Long, dur: Double): String {
    val per = total / parallel.coerceAtLeast(1)
    // Identificadors com els d'iperf3: el primer flux és l'1 i els següents 3, 4, 5... (iperf_add_stream)
    val ids = (0 until parallel.coerceAtLeast(1)).map { if (it == 0) 1 else it + 2 }
    val streams = ids.joinToString(",") { id ->
      "{\"id\":$id,\"bytes\":$per,\"retransmits\":-1,\"jitter\":0,\"errors\":0,\"omitted_errors\":0," +
        "\"packets\":0,\"omitted_packets\":0,\"start_time\":0,\"end_time\":$dur}"
    }
    return "{\"cpu_util_total\":0,\"cpu_util_user\":0,\"cpu_util_system\":0," +
      "\"sender_has_retransmits\":${if (reverse) 0 else -1},\"streams\":[$streams]}"
  }

  companion object {
    const val TEST_START = 1
    const val TEST_RUNNING = 2
    const val TEST_END = 4
    const val PARAM_EXCHANGE = 9
    const val CREATE_STREAMS = 10
    const val SERVER_TERMINATE = 11
    const val EXCHANGE_RESULTS = 13
    const val DISPLAY_RESULTS = 14
    const val IPERF_DONE = 16
    const val ACCESS_DENIED = -1
    const val SERVER_ERROR = -2

    private fun cookieBytes(c: String) = (c + "\u0000").toByteArray(Charsets.US_ASCII)

    private fun writeJson(out: DataOutputStream, json: String) {
      val b = json.toByteArray(Charsets.UTF_8)
      out.writeInt(b.size); out.write(b); out.flush()
    }

    private fun readJson(inp: DataInputStream): String {
      val n = inp.readInt()
      if (n < 0 || n > 1_000_000) throw IperfException("JSON del servidor invàlid ($n bytes)")
      val b = ByteArray(n); inp.readFully(b)
      return String(b, Charsets.UTF_8)
    }

    private val STREAM_BYTES = Regex("\"streams\"\\s*:\\s*\\[(.*)\\]", RegexOption.DOT_MATCHES_ALL)
    private val BYTES = Regex("\"bytes\"\\s*:\\s*(\\d+)")

    /** Suma els "bytes" de cada flux dels resultats del servidor. */
    fun sumStreamBytes(json: String): Long? {
      val arr = STREAM_BYTES.find(json)?.groupValues?.get(1) ?: return null
      val all = BYTES.findAll(arr).map { it.groupValues[1].toLong() }.toList()
      return if (all.isEmpty()) null else all.sum()
    }
  }
}
