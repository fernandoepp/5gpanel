package com.som5g.tools

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.som5g.R
import com.som5g.log.AppLog
import com.som5g.netinfo.NetData
import com.som5g.padForSystemBars
import com.som5g.streaming.Format
import com.som5g.streaming.StreamConfig
import com.som5g.streaming.StreamConfigStore
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

/**
 * Eines de xarxa: IP assignada, ping, traceroute, escaneig de la xarxa i iperf3 (contra un
 * `iperf3 -s` del core o de qualsevol PC).
 */
class NetToolsActivity : AppCompatActivity() {

  enum class Tool { PING, TRACE, SCAN, IPERF }

  private lateinit var txtIp: TextView
  private lateinit var spTool: Spinner
  private lateinit var etTarget: EditText
  private lateinit var rowPing: View
  private lateinit var etCount: EditText
  private lateinit var rowIperf: View
  private lateinit var etSeconds: EditText
  private lateinit var spDir: Spinner
  private lateinit var etParallel: EditText
  private lateinit var etPort: EditText
  private lateinit var txtHelp: TextView
  private lateinit var btnRun: Button
  private lateinit var txtOut: TextView
  private lateinit var scroll: ScrollView
  private val main = Handler(Looper.getMainLooper())
  private val prefs by lazy { getSharedPreferences("nettools", Context.MODE_PRIVATE) }

  private val stop = AtomicBoolean(false)
  @Volatile private var proc: Process? = null
  @Volatile private var iperf: Iperf3Client? = null
  private var worker: Thread? = null
  private var current = Tool.PING

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_net_tools)
    findViewById<View>(R.id.root).padForSystemBars()
    txtIp = findViewById(R.id.txt_nt_ip)
    spTool = findViewById(R.id.sp_nt_tool)
    etTarget = findViewById(R.id.et_nt_target)
    rowPing = findViewById(R.id.row_nt_ping)
    etCount = findViewById(R.id.et_nt_count)
    rowIperf = findViewById(R.id.row_nt_iperf)
    etSeconds = findViewById(R.id.et_nt_seconds)
    spDir = findViewById(R.id.sp_nt_dir)
    etParallel = findViewById(R.id.et_nt_parallel)
    etPort = findViewById(R.id.et_nt_port)
    txtHelp = findViewById(R.id.txt_nt_help)
    btnRun = findViewById(R.id.btn_nt_run)
    txtOut = findViewById(R.id.txt_nt_out)
    scroll = findViewById(R.id.scroll_nt)

    spTool.adapter = adapter(listOf(
      getString(R.string.nt_ping), getString(R.string.nt_trace), getString(R.string.nt_scan), getString(R.string.nt_iperf),
    ))
    spDir.adapter = adapter(listOf(getString(R.string.nt_upload), getString(R.string.nt_download)))
    spTool.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
      override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
        saveTarget()
        current = Tool.entries[position]
        showTool()
      }

      override fun onNothingSelected(parent: AdapterView<*>?) {}
    }
    btnRun.setOnClickListener { if (worker?.isAlive == true) cancel() else start() }
    findViewById<Button>(R.id.btn_nt_ip).setOnClickListener { refreshIp() }
    refreshIp()
    showTool()
  }

  override fun onResume() {
    super.onResume()
    refreshIp()
  }

  override fun onDestroy() {
    cancel()
    super.onDestroy()
  }

  private fun adapter(items: List<String>) =
    ArrayAdapter(this, android.R.layout.simple_spinner_item, items).apply {
      setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
    }

  // ---------------------------------------------------------------- IP assignada

  private fun refreshIp() {
    val m = NetData.mainIp(this)
    txtIp.text = if (m == null) getString(R.string.nt_no_ip) else {
      val (ip, n) = m
      val kind = if (n.transport == "mobile") getString(R.string.ni_mobile) else n.transport
      getString(R.string.nt_ip_fmt, ip, kind, n.iface ?: "?",
        n.gateways.joinToString().ifEmpty { "—" }, n.dns.joinToString().ifEmpty { "—" })
    }
  }

  // ---------------------------------------------------------------- formulari

  private fun defaultTarget(t: Tool): String = when (t) {
    Tool.SCAN -> NetData.mainIp(this)?.first?.let { ip -> ip.substringBeforeLast('.') + ".0/24" } ?: "172.22.0.0/24"
    Tool.IPERF -> StreamConfigStore(this).load().server.substringBeforeLast('.') + ".1"
    else -> StreamConfigStore(this).load().server
  }

  private fun saveTarget() {
    prefs.edit().putString("target_${current.name}", etTarget.text.toString().trim()).apply()
  }

  private fun showTool() {
    etTarget.setText(prefs.getString("target_${current.name}", null) ?: defaultTarget(current))
    etTarget.setHint(if (current == Tool.SCAN) R.string.nt_hint_cidr else R.string.nt_hint_host)
    rowPing.visibility = if (current == Tool.PING) View.VISIBLE else View.GONE
    rowIperf.visibility = if (current == Tool.IPERF) View.VISIBLE else View.GONE
    txtHelp.setText(when (current) {
      Tool.PING -> R.string.nt_help_ping
      Tool.TRACE -> R.string.nt_help_trace
      Tool.SCAN -> R.string.nt_help_scan
      Tool.IPERF -> R.string.nt_help_iperf
    })
  }

  // ---------------------------------------------------------------- execució

  private fun start() {
    val target = etTarget.text.toString().trim()
    if (target.isEmpty()) return
    saveTarget()
    txtOut.text = ""
    stop.set(false)
    btnRun.setText(R.string.nt_stop)
    val tool = current
    AppLog.i("eines", "$tool $target")
    worker = thread(name = "som5g-tool") {
      try {
        when (tool) {
          Tool.PING -> ping(target, etCount.text.toString().toIntOrNull()?.coerceIn(1, 1000) ?: 10)
          Tool.TRACE -> trace(target)
          Tool.SCAN -> scan(target)
          Tool.IPERF -> iperf(
            target,
            etPort.text.toString().toIntOrNull()?.takeIf { it in 1..65535 } ?: 5201,
            etSeconds.text.toString().toIntOrNull()?.coerceIn(1, 120) ?: 10,
            spDir.selectedItemPosition == 1,
            etParallel.text.toString().toIntOrNull()?.coerceIn(1, 8) ?: 1,
          )
        }
      } catch (e: Exception) {
        if (!stop.get()) out(getString(R.string.nt_error_fmt, "${e.javaClass.simpleName}: ${e.message ?: ""}"))
        AppLog.w("eines", "$tool: ${e.javaClass.simpleName}: ${e.message}")
      } finally {
        main.post { btnRun.setText(R.string.nt_start) }
      }
    }
  }

  private fun cancel() {
    stop.set(true)
    proc?.destroy()
    iperf?.cancel()
  }

  private fun out(line: String) {
    main.post {
      txtOut.append(line + "\n")
      scroll.post { scroll.fullScroll(ScrollView.FOCUS_DOWN) }
    }
  }

  /** Executa /system/bin/ping i torna la sortida sencera; cada línia també a [onLine]. */
  private fun runPing(args: List<String>, onLine: ((String) -> Unit)? = null): String {
    val p = ProcessBuilder(listOf("ping") + args).redirectErrorStream(true).start()
    proc = p
    val sb = StringBuilder()
    try {
      p.inputStream.bufferedReader().useLines { lines ->
        for (l in lines) {
          sb.append(l).append('\n')
          onLine?.invoke(l)
          if (stop.get()) break
        }
      }
      p.waitFor(5, TimeUnit.SECONDS)
    } finally {
      p.destroy()
      proc = null
    }
    return sb.toString()
  }

  private fun ping(host: String, count: Int) {
    runPing(listOf("-c", count.toString(), "-W", "2", host)) { out(it) }
  }

  private fun trace(host: String) {
    out(getString(R.string.nt_trace_head, host))
    for (ttl in 1..30) {
      if (stop.get()) return
      val t0 = SystemClock.elapsedRealtime()
      when (val h = PingParser.hop(runPing(listOf("-c", "1", "-W", "2", "-t", ttl.toString(), host)))) {
        is PingParser.Hop.Reached -> {
          out("%2d  %-16s %.1f ms".format(ttl, h.ip, h.rttMs))
          out(getString(R.string.nt_trace_done, ttl))
          return
        }
        is PingParser.Hop.Router -> {
          // Temps fins al router: un ping directe (el missatge "TTL exceeded" no el porta)
          val rtt = PingParser.hop(runPing(listOf("-c", "1", "-W", "1", h.ip)))
            .let { if (it is PingParser.Hop.Reached) "%.1f ms".format(it.rttMs) else "~${SystemClock.elapsedRealtime() - t0} ms" }
          out("%2d  %-16s %s".format(ttl, h.ip, rtt))
        }
        PingParser.Hop.Timeout -> out("%2d  *".format(ttl))
      }
    }
  }

  private fun scan(cidr: String) {
    val hosts = try {
      PingParser.hosts(cidr)
    } catch (e: IllegalArgumentException) {
      out(getString(R.string.nt_scan_bad)); return
    }
    out(getString(R.string.nt_scan_head, cidr, hosts.size))
    val t0 = SystemClock.elapsedRealtime()
    val pool = Executors.newFixedThreadPool(32)
    val done = AtomicInteger()
    val found = java.util.concurrent.ConcurrentHashMap<String, String>()
    for (ip in hosts) pool.execute {
      if (stop.get()) return@execute
      val r = try {
        val p = ProcessBuilder("ping", "-c", "1", "-W", "1", ip).redirectErrorStream(true).start()
        val o = p.inputStream.bufferedReader().readText()
        p.waitFor(3, TimeUnit.SECONDS)
        PingParser.reply(o.lineSequence().firstOrNull { PingParser.reply(it) != null } ?: "")
      } catch (e: Exception) {
        null
      }
      val ports = (if (r != null) PortNames.PORTS.keys else PortNames.QUICK).filter { port ->
        !stop.get() && tcpOpen(ip, port, if (r != null) 400 else 250)
      }
      if (r != null || ports.isNotEmpty()) {
        val line = "%-15s %s  %s".format(ip, r?.let { "%.1f ms".format(it.rttMs) } ?: "(no ping)",
          PortNames.describe(ports))
        found[ip] = line
        out(line)
      }
      val n = done.incrementAndGet()
      if (n % 32 == 0) main.post { btnRun.text = getString(R.string.nt_stop_progress, n, hosts.size) }
    }
    pool.shutdown()
    while (!pool.awaitTermination(500, TimeUnit.MILLISECONDS)) {
      if (stop.get()) pool.shutdownNow()
    }
    out(getString(R.string.nt_scan_done, found.size, (SystemClock.elapsedRealtime() - t0) / 1000.0))
  }

  private fun tcpOpen(ip: String, port: Int, timeoutMs: Int) = try {
    Socket().use { it.connect(InetSocketAddress(ip, port), timeoutMs) }
    true
  } catch (e: Exception) {
    false
  }

  private fun iperf(host: String, port: Int, seconds: Int, reverse: Boolean, parallel: Int) {
    if (!StreamConfig.isValidHost(host)) { out(getString(R.string.err_server)); return }
    out(getString(R.string.nt_iperf_head, host, port, getString(if (reverse) R.string.nt_download else R.string.nt_upload),
      seconds, parallel))
    val c = Iperf3Client(host, port, seconds, reverse, parallel)
    iperf = c
    try {
      val r = c.run(Iperf3Client.Progress { sec, bps -> out("%3d s  %s".format(sec, Format.bps(bps.toLong()))) })
      out(getString(R.string.nt_iperf_result, Format.bps(r.bitsPerSecond.toLong()),
        r.bytes / 1_000_000.0, r.seconds))
      AppLog.i("eines", "iperf3 $host ${if (reverse) "baixada" else "pujada"}: ${Format.bps(r.bitsPerSecond.toLong())}")
    } finally {
      iperf = null
    }
  }
}
