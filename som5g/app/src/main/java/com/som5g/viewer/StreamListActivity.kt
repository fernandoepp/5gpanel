package com.som5g.viewer

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.som5g.R
import com.som5g.padForSystemBars
import com.som5g.streaming.Format
import com.som5g.streaming.StreamConfig
import com.som5g.streaming.StreamConfigStore
import java.net.HttpURLConnection
import java.net.Proxy
import java.net.URL
import kotlin.concurrent.thread

/**
 * Llista les càmeres que publiquen al servidor de vídeo del core (com la pestanya Streaming del
 * panell) i en permet veure qualsevol.
 */
class StreamListActivity : AppCompatActivity() {

  private lateinit var etServer: EditText
  private lateinit var txtStatus: TextView
  private lateinit var list: ListView
  private lateinit var etManual: EditText
  private val main = Handler(Looper.getMainLooper())
  private var items: List<Row> = emptyList()
  private var prevBytes: Map<String, Pair<Long, Long>> = emptyMap() // nom -> (bytes, temps ms)
  private var polling = false

  private data class Row(val info: MetricsParser.PathInfo, val bps: Long?)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_stream_list)
    findViewById<View>(R.id.root).padForSystemBars()
    title = getString(R.string.tool_viewer)
    etServer = findViewById(R.id.et_list_server)
    txtStatus = findViewById(R.id.txt_list_status)
    list = findViewById(R.id.list_streams)
    etManual = findViewById(R.id.et_manual_path)

    etServer.setText(StreamConfigStore(this).load().server)
    list.adapter = adapter
    list.setOnItemClickListener { _, _, pos, _ -> open(items[pos].info.name) }
    findViewById<Button>(R.id.btn_list_refresh).setOnClickListener { prevBytes = emptyMap(); detectTried = false; poll() }
    val etDirect = findViewById<EditText>(R.id.et_direct_ip)
    val prefs = getSharedPreferences("viewer", MODE_PRIVATE)
    etDirect.setText(prefs.getString("direct_ip", ""))
    findViewById<Button>(R.id.btn_direct_open).setOnClickListener {
      val ip = etDirect.text.toString().trim()
      if (!StreamConfig.isValidHost(ip)) {
        txtStatus.setText(R.string.err_server); return@setOnClickListener
      }
      prefs.edit().putString("direct_ip", ip).apply()
      startActivity(
        Intent(this, PlayerActivity::class.java)
          .putExtra(PlayerActivity.EXTRA_HOST, ip)
          .putExtra(PlayerActivity.EXTRA_PATH, "som5g")
          .putExtra(PlayerActivity.EXTRA_DIRECT, true)
      )
    }
    findViewById<Button>(R.id.btn_manual_open).setOnClickListener {
      val p = etManual.text.toString().trim().trim('/')
      if (p.isNotEmpty()) open(p)
    }
  }

  override fun onResume() {
    super.onResume()
    polling = true
    poll()
  }

  override fun onPause() {
    polling = false
    main.removeCallbacksAndMessages(null)
    super.onPause()
  }

  private fun server() = etServer.text.toString().trim()

  private fun open(path: String) {
    val host = server()
    if (!StreamConfig.isValidHost(host)) {
      txtStatus.setText(R.string.err_server); return
    }
    startActivity(
      Intent(this, PlayerActivity::class.java)
        .putExtra(PlayerActivity.EXTRA_HOST, host)
        .putExtra(PlayerActivity.EXTRA_PATH, path)
    )
  }

  private fun poll() {
    main.removeCallbacksAndMessages(null)
    val host = server()
    if (!StreamConfig.isValidHost(host)) {
      txtStatus.setText(R.string.err_server); return
    }
    val url = metricsUrl(host)
    thread(name = "som5g-metrics") {
      var result = runCatching { fetch(url, 3000) }
      var detected: String? = null
      // Detector: si el servidor escrit no respon, es proven les adreces habituals del servidor
      // de vídeo (al costat de l'UPF local o del separat) i es queda la que contesti.
      if (result.isFailure && !detectTried) {
        detectTried = true
        for (cand in CANDIDATES.filter { it != host }) {
          val r = runCatching { fetch(metricsUrl(cand), 1500) }
          if (r.isSuccess) { result = r; detected = cand; break }
        }
      }
      main.post {
        if (!polling) return@post
        if (detected != null) {
          etServer.setText(detected)
          Toast.makeText(this, getString(R.string.viewer_detected_fmt, detected), Toast.LENGTH_LONG).show()
        }
        result.onSuccess { text -> show(MetricsParser.parse(text)) }
          .onFailure { e -> showError(url, e) }
        main.postDelayed({ if (polling) poll() }, POLL_MS)
      }
    }
  }

  private var detectTried = false

  private fun metricsUrl(host: String) = "http://${if (host.contains(':')) "[$host]" else host}:$METRICS_PORT/metrics"

  private fun fetch(url: String, timeoutMs: Int): String {
    // Sense proxy: el servidor és a la xarxa del core
    val c = URL(url).openConnection(Proxy.NO_PROXY) as HttpURLConnection
    c.connectTimeout = timeoutMs
    c.readTimeout = timeoutMs
    try {
      if (c.responseCode != 200) error("HTTP ${c.responseCode}")
      return c.inputStream.bufferedReader().readText()
    } finally {
      c.disconnect()
    }
  }

  private fun show(paths: List<MetricsParser.PathInfo>) {
    val now = SystemClock.elapsedRealtime()
    items = paths.map { p ->
      val prev = prevBytes[p.name]
      val bps = if (prev != null && p.bytesReceived >= prev.first && now > prev.second)
        8_000 * (p.bytesReceived - prev.first) / (now - prev.second) else null
      Row(p, bps)
    }
    prevBytes = paths.associate { it.name to (it.bytesReceived to now) }
    txtStatus.text = if (paths.isEmpty()) getString(R.string.viewer_empty)
    else getString(R.string.viewer_count_fmt, paths.count { it.ready })
    adapter.notifyDataSetChanged()
  }

  private fun showError(url: String, e: Throwable) {
    items = emptyList()
    adapter.notifyDataSetChanged()
    txtStatus.text = getString(R.string.viewer_error_fmt, url, e.message ?: e.javaClass.simpleName)
  }

  private val adapter = object : BaseAdapter() {
    override fun getCount() = items.size
    override fun getItem(position: Int) = items[position]
    override fun getItemId(position: Int) = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
      val v = convertView ?: layoutInflater.inflate(R.layout.item_stream, parent, false)
      val r = items[position]
      v.findViewById<TextView>(R.id.txt_item_name).text = r.info.name
      val st = v.findViewById<TextView>(R.id.txt_item_state)
      st.setText(if (r.info.ready) R.string.viewer_ready else R.string.viewer_waiting)
      st.setTextColor(ContextCompat.getColor(this@StreamListActivity,
        if (r.info.ready) R.color.state_live else R.color.state_idle))
      v.findViewById<TextView>(R.id.txt_item_detail).text = getString(
        R.string.viewer_detail_fmt, r.bps?.let { Format.bps(it) } ?: "—", r.info.readers,
      )
      return v
    }
  }

  companion object {
    const val METRICS_PORT = 9998
    private const val POLL_MS = 3000L
    /** Servidor de vídeo amb l'UPF al core (172.22.0.60) o amb l'UPF separat (172.23.0.60). */
    private val CANDIDATES = listOf("172.22.0.60", "172.23.0.60")
  }
}
