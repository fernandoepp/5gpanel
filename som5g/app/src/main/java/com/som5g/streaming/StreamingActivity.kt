package com.som5g.streaming

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.SystemClock
import android.text.Editable
import android.text.TextWatcher
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.pedro.common.ConnectChecker
import com.pedro.common.StreamingStatsReport
import com.pedro.common.Throughput
import com.pedro.common.VideoCodec
import com.pedro.encoder.input.sources.video.Camera2Source
import com.pedro.library.generic.GenericStream
import com.pedro.library.util.QueueAwareBitrateAdapter
import com.pedro.rtsp.rtsp.Protocol as RtspProtocol
import com.som5g.R
import java.net.InetSocketAddress
import java.net.Socket
import java.util.Locale
import kotlin.concurrent.thread

/**
 * Envia la càmera del mòbil al servidor de vídeo del core (MediaMTX) per SRT o RTSP.
 *
 * A la pantalla es veu el que s'envia de veritat: imatges per segon codificades i enviades (no les
 * de la càmera), resolució, còdec i taxa real/objectiu. Els fps, la resolució i la taxa es poden
 * canviar en directe: la taxa sense tallar l'emissió; fps i resolució reiniciant el codificador
 * (tall d'1-2 s, MediaMTX manté el mateix camí).
 */
class StreamingActivity : AppCompatActivity(), ConnectChecker {

  private lateinit var store: StreamConfigStore
  private lateinit var cfg: StreamConfig
  private lateinit var stream: GenericStream

  private lateinit var preview: SurfaceView
  private lateinit var txtState: TextView
  private lateinit var txtFps: TextView
  private lateinit var txtQuality: TextView
  private lateinit var txtBitrate: TextView
  private lateinit var txtNet: TextView
  private lateinit var txtUrl: TextView
  private lateinit var txtBitrateTarget: TextView
  private lateinit var btnLive: Button
  private lateinit var spFps: Spinner
  private lateinit var spResolution: Spinner
  private lateinit var sbBitrate: SeekBar

  private enum class State { IDLE, CONNECTING, LIVE, RETRYING, RESTARTING }

  private var state = State.IDLE
  private var sentFps = 0
  private var realBps = 0L
  private var lastReport: StreamingStatsReport? = null
  private var surfaceReady = false
  /** Perfil H.264 que ha acceptat el codificador (pot ser més baix que el demanat). */
  private var activeProfile: StreamConfig.Profile? = null
  /** Taxa que ha posat la taxa adaptativa (kbit/s); null si no ha tocat res. */
  private var adaptedKbps: Int? = null
  private var bitrateAdapter: QueueAwareBitrateAdapter? = null
  /** Evita que els spinners disparin canvis quan els omplim des del codi. */
  private var updatingControls = false

  // ---------------------------------------------------------------- cicle de vida

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_streaming)
    store = StreamConfigStore(this)
    cfg = store.load()
    bindViews()

    if (hasPermissions()) initStream()
    else ActivityCompat.requestPermissions(this, PERMISSIONS, REQ_PERMISSIONS)
  }

  override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    if (requestCode != REQ_PERMISSIONS) return
    if (hasPermissions()) {
      initStream()
      if (surfaceReady) startPreviewSafe()
    } else {
      toast(getString(R.string.toast_permissions))
      finish()
    }
  }

  override fun onDestroy() {
    super.onDestroy()
    if (::stream.isInitialized) {
      if (stream.isStreaming) stream.stopStream()
      stream.release()
    }
  }

  private fun hasPermissions() = PERMISSIONS.all {
    ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
  }

  private fun initStream() {
    if (::stream.isInitialized) return
    stream = GenericStream(this, this)
    stream.getStreamClient().setReTries(RETRIES)
    stream.setFpsListener { fps -> runOnUiThread { sentFps = fps; refreshOverlay() } }
    if (!prepare(cfg)) {
      cfg = StreamConfig()
      store.save(cfg)
      prepare(cfg)
    }
    refreshControls()
    refreshOverlay()
  }

  // ---------------------------------------------------------------- vistes

  private fun bindViews() {
    preview = findViewById(R.id.preview)
    txtState = findViewById(R.id.txt_state)
    txtFps = findViewById(R.id.txt_fps)
    txtQuality = findViewById(R.id.txt_quality)
    txtBitrate = findViewById(R.id.txt_bitrate)
    txtNet = findViewById(R.id.txt_net)
    txtUrl = findViewById(R.id.txt_url)
    txtBitrateTarget = findViewById(R.id.txt_bitrate_target)
    btnLive = findViewById(R.id.btn_live)
    spFps = findViewById(R.id.sp_fps)
    spResolution = findViewById(R.id.sp_resolution)
    sbBitrate = findViewById(R.id.sb_bitrate)

    preview.holder.addCallback(object : SurfaceHolder.Callback {
      override fun surfaceCreated(holder: SurfaceHolder) {
        surfaceReady = true
        startPreviewSafe()
      }

      override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        if (::stream.isInitialized) stream.getGlInterface().setPreviewResolution(width, height)
      }

      override fun surfaceDestroyed(holder: SurfaceHolder) {
        surfaceReady = false
        if (::stream.isInitialized && stream.isOnPreview) stream.stopPreview()
      }
    })

    btnLive.setOnClickListener { if (::stream.isInitialized) toggleLive() }
    findViewById<Button>(R.id.btn_switch).setOnClickListener {
      if (::stream.isInitialized) (stream.videoSource as? Camera2Source)?.switchCamera()
    }
    findViewById<Button>(R.id.btn_settings).setOnClickListener { showConfigDialog() }

    spFps.adapter = overlayAdapter(StreamConfig.FPS_CHOICES.map { it.toString() })
    spResolution.adapter = overlayAdapter(StreamConfig.Resolution.entries.map { it.label })
    spFps.onItemSelectedListener = onSelected { pos ->
      val fps = StreamConfig.FPS_CHOICES[pos]
      if (fps != cfg.fps) applyConfig(cfg.copy(fps = fps))
    }
    spResolution.onItemSelectedListener = onSelected { pos ->
      val r = StreamConfig.Resolution.entries[pos]
      if (r != cfg.resolution) applyConfig(cfg.copy(resolution = r))
    }

    sbBitrate.max = BITRATE_STEPS.lastIndex
    sbBitrate.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
      override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) {
        if (fromUser) txtBitrateTarget.text = fmtKbps(BITRATE_STEPS[progress])
      }

      override fun onStartTrackingTouch(sb: SeekBar) {}

      override fun onStopTrackingTouch(sb: SeekBar) {
        val kbps = BITRATE_STEPS[sb.progress]
        if (kbps != cfg.videoKbps) applyConfig(cfg.copy(videoKbps = kbps))
      }
    })
  }

  private fun overlayAdapter(items: List<String>) =
    ArrayAdapter(this, R.layout.spinner_overlay_item, items).apply {
      setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
    }

  private fun onSelected(block: (Int) -> Unit) = object : AdapterView.OnItemSelectedListener {
    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
      if (!updatingControls) block(position)
    }

    override fun onNothingSelected(parent: AdapterView<*>?) {}
  }

  /** Posa els controls ràpids d'acord amb `cfg`. */
  private fun refreshControls() {
    updatingControls = true
    val fpsIdx = StreamConfig.FPS_CHOICES.indexOf(cfg.fps)
    if (fpsIdx >= 0) spFps.setSelection(fpsIdx, false)
    spResolution.setSelection(cfg.resolution.ordinal, false)
    sbBitrate.progress = nearestStep(cfg.videoKbps)
    txtBitrateTarget.text = fmtKbps(cfg.videoKbps)
    updatingControls = false
  }

  private fun refreshOverlay() {
    val (stateText, color) = when (state) {
      State.IDLE -> R.string.state_idle to R.color.state_idle
      State.CONNECTING -> R.string.state_connecting to R.color.state_connecting
      State.LIVE -> R.string.state_live to R.color.state_live
      State.RETRYING -> R.string.state_retrying to R.color.state_connecting
      State.RESTARTING -> R.string.state_restarting to R.color.state_connecting
    }
    txtState.setText(stateText)
    txtState.setTextColor(ContextCompat.getColor(this, color))

    val live = state == State.LIVE
    txtFps.text = if (live) getString(R.string.fps_fmt, sentFps, cfg.fps)
    else getString(R.string.fps_idle_fmt, cfg.fps)
    val codecText = if (cfg.codec == StreamConfig.Codec.H264)
      "H264 ${(activeProfile ?: cfg.profile).name.lowercase().replaceFirstChar { it.uppercase() }}" else cfg.codec.name
    txtQuality.text = getString(R.string.quality_fmt, cfg.resolution.toString(), codecText, cfg.keyframeSec)
    val target = adaptedKbps?.takeIf { cfg.adaptiveBitrate && it < cfg.videoKbps }
    val targetText = if (target != null) getString(R.string.adapted_fmt, fmtKbps(target), fmtKbps(cfg.videoKbps))
    else fmtKbps(cfg.videoKbps)
    txtBitrate.text = if (live) getString(R.string.bitrate_fmt, fmtBps(realBps), targetText)
    else getString(R.string.bitrate_idle_fmt, targetText)

    val r = lastReport
    txtNet.visibility = if (live && r != null) View.VISIBLE else View.GONE
    if (live && r != null) {
      val net = when (r.throughput) {
        Throughput.SUFFICIENT -> getString(R.string.net_ok)
        Throughput.INSUFFICIENT -> getString(R.string.net_low)
        else -> getString(R.string.net_unknown)
      }
      val dropped = stream.getStreamClient().getDroppedVideoFrames()
      txtNet.text = getString(R.string.net_fmt, (r.queueBytesOut / 1024).toInt(), net, dropped)
    }
    txtUrl.text = cfg.url()

    val streaming = ::stream.isInitialized && stream.isStreaming
    btnLive.setText(if (streaming) R.string.stop_live else R.string.go_live)
    btnLive.setBackgroundResource(if (streaming) R.drawable.btn_live else R.drawable.btn_idle)
  }

  // ---------------------------------------------------------------- emissió

  /** Configura codificadors amb `c`. Cal que no hi hagi emissió ni previsualització. */
  private fun prepare(c: StreamConfig): Boolean = try {
    stream.setVideoCodec(if (c.codec == StreamConfig.Codec.H265) VideoCodec.H265 else VideoCodec.H264)
    val videoOk = prepareVideoWithProfile(c)
    val audioOk = stream.prepareAudio(AUDIO_SAMPLE_RATE, true, AUDIO_BITRATE)
    stream.getStreamClient().setOnlyVideo(!c.audio)
    resetAdapter(c)
    videoOk && audioOk
  } catch (e: IllegalArgumentException) {
    false
  } catch (e: IllegalStateException) {
    false
  }

  /** Prova el perfil demanat i, si el codificador del mòbil no l'admet, els inferiors. */
  private fun prepareVideoWithProfile(c: StreamConfig): Boolean {
    fun tryProfile(profile: Int) = stream.prepareVideo(
      c.resolution.width, c.resolution.height, c.videoKbps * 1000,
      fps = c.fps, iFrameInterval = c.keyframeSec, rotation = 0, profile = profile,
    )
    activeProfile = null
    if (c.codec == StreamConfig.Codec.H265) return tryProfile(-1)
    for (p in StreamConfig.Profile.entries.filter { it.ordinal >= c.profile.ordinal }) {
      if (tryProfile(p.avcValue)) { activeProfile = p; return true }
    }
    return tryProfile(-1)
  }

  private fun resetAdapter(c: StreamConfig) {
    adaptedKbps = null
    bitrateAdapter = if (!c.adaptiveBitrate) null else
      QueueAwareBitrateAdapter(c.videoKbps * 1000, MIN_ADAPTIVE_KBPS * 1000) { bps ->
        stream.setVideoBitrateOnFly(bps)
        runOnUiThread { adaptedKbps = bps / 1000; refreshOverlay() }
      }
  }

  private fun configureClient(c: StreamConfig) {
    val client = stream.getStreamClient()
    client.setProtocol(if (c.protocol == StreamConfig.Protocol.RTSP_UDP) RtspProtocol.UDP else RtspProtocol.TCP)
    client.setOnlyVideo(!c.audio)
  }

  private fun startPreviewSafe() {
    if (!::stream.isInitialized || !surfaceReady || stream.isOnPreview) return
    stream.startPreview(preview)
    stream.getGlInterface().setPreviewResolution(preview.width, preview.height)
  }

  private fun toggleLive() {
    if (stream.isStreaming) {
      stream.stopStream()
      state = State.IDLE
      lastReport = null
      sentFps = 0
      realBps = 0
    } else {
      configureClient(cfg)
      state = State.CONNECTING
      stream.startStream(cfg.url())
    }
    refreshOverlay()
  }

  /**
   * Aplica una configuració nova. La taxa es canvia en calent; resolució/fps/còdec/àudio reinicien
   * el codificador; servidor/protocol/camí reconnecten.
   */
  private fun applyConfig(next: StreamConfig) {
    if (!::stream.isInitialized) {
      cfg = next; store.save(cfg); refreshControls(); refreshOverlay(); return
    }
    val prev = cfg
    val wasStreaming = stream.isStreaming
    val restart = prev.needsRestart(next)
    val reconnect = prev.needsReconnect(next)

    if (!restart && !reconnect) {
      if (next.videoKbps != prev.videoKbps || next.adaptiveBitrate != prev.adaptiveBitrate) {
        stream.setVideoBitrateOnFly(next.videoKbps * 1000)
        resetAdapter(next)
        if (wasStreaming && next.videoKbps != prev.videoKbps)
          toast(getString(R.string.toast_bitrate_applied_fmt, fmtKbps(next.videoKbps)))
      }
      cfg = next
    } else {
      if (wasStreaming) {
        state = State.RESTARTING
        refreshOverlay()
        stream.stopStream()
      }
      if (restart) {
        val hadPreview = stream.isOnPreview
        if (hadPreview) stream.stopPreview()
        if (prepare(next)) {
          cfg = next
        } else {
          toast(getString(R.string.toast_prepare_failed))
          // Torna als valors anteriors (si fallen també, als de fàbrica)
          cfg = if (prepare(prev)) prev else StreamConfig().also { prepare(it) }
        }
        if (hadPreview || surfaceReady) startPreviewSafe()
      } else {
        // Només reconnexió: mantenim la taxa nova també
        if (next.videoKbps != prev.videoKbps) stream.setVideoBitrateOnFly(next.videoKbps * 1000)
        resetAdapter(next)
        cfg = next
      }
      if (wasStreaming) {
        configureClient(cfg)
        state = State.CONNECTING
        lastReport = null
        stream.startStream(cfg.url())
      } else {
        state = State.IDLE
      }
    }
    store.save(cfg)
    refreshControls()
    refreshOverlay()
  }

  // ---------------------------------------------------------------- ConnectChecker

  override fun onConnectionStarted(url: String) {
    runOnUiThread { state = State.CONNECTING; bitrateAdapter?.reset(); refreshOverlay() }
  }

  override fun onConnectionSuccess() {
    runOnUiThread {
      state = State.LIVE
      toast(getString(R.string.toast_connected))
      refreshOverlay()
    }
  }

  override fun onConnectionFailed(reason: String) {
    runOnUiThread {
      if (stream.getStreamClient().reTry(RETRY_DELAY_MS, reason, null)) {
        state = State.RETRYING
        toast(getString(R.string.toast_retry_fmt, reason))
      } else {
        stream.stopStream()
        state = State.IDLE
        toast(getString(R.string.toast_failed_fmt, reason))
      }
      refreshOverlay()
    }
  }

  override fun onDisconnect() {
    runOnUiThread {
      // En un reinici (canvi de fps/resolució) ja s'ha tornat a connectar: no el marquem com aturat
      if (!stream.isStreaming) state = State.IDLE
      lastReport = null
      refreshOverlay()
    }
  }

  override fun onAuthError() {
    runOnUiThread { onConnectionFailed("auth") }
  }

  override fun onAuthSuccess() {}

  override fun onNewBitrate(bitrate: Long) {
    runOnUiThread { realBps = bitrate; refreshOverlay() }
  }

  override fun onStreamingStats(report: StreamingStatsReport) {
    runOnUiThread {
      lastReport = report
      bitrateAdapter?.onStreamingStats(report)
      if (report.smoothedBitrate > 0) realBps = report.smoothedBitrate
      refreshOverlay()
    }
  }

  // ---------------------------------------------------------------- diàleg de paràmetres

  private fun showConfigDialog() {
    val v = layoutInflater.inflate(R.layout.dialog_stream_config, null)
    val etServer = v.findViewById<EditText>(R.id.et_server)
    val spProtocol = v.findViewById<Spinner>(R.id.sp_protocol)
    val txtHelp = v.findViewById<TextView>(R.id.txt_protocol_help)
    val etPath = v.findViewById<EditText>(R.id.et_path)
    val etPort = v.findViewById<EditText>(R.id.et_port)
    val spRes = v.findViewById<Spinner>(R.id.sp_cfg_resolution)
    val etFps = v.findViewById<EditText>(R.id.et_fps)
    val etBitrate = v.findViewById<EditText>(R.id.et_bitrate)
    val etKey = v.findViewById<EditText>(R.id.et_keyframe)
    val spCodec = v.findViewById<Spinner>(R.id.sp_codec)
    val spProfile = v.findViewById<Spinner>(R.id.sp_profile)
    val cbAdaptive = v.findViewById<CheckBox>(R.id.cb_adaptive)
    val rowSrt = v.findViewById<View>(R.id.row_srt_latency)
    val etSrt = v.findViewById<EditText>(R.id.et_srt_latency)
    val cbAudio = v.findViewById<CheckBox>(R.id.cb_audio)
    val txtUrlPrev = v.findViewById<TextView>(R.id.txt_url_preview)
    val txtViewer = v.findViewById<TextView>(R.id.txt_viewer_url)
    val btnTest = v.findViewById<Button>(R.id.btn_test_server)
    val txtTest = v.findViewById<TextView>(R.id.txt_test_result)

    val protocols = StreamConfig.Protocol.entries
    spProtocol.adapter = simpleAdapter(protocols.map { getString(protocolLabel(it)) })
    spRes.adapter = simpleAdapter(StreamConfig.Resolution.entries.map { it.toString() })
    spCodec.adapter = simpleAdapter(StreamConfig.Codec.entries.map { it.name })
    spProfile.adapter = simpleAdapter(StreamConfig.Profile.entries.map { it.name.lowercase().replaceFirstChar { c -> c.uppercase() } })

    fun fill(c: StreamConfig) {
      etServer.setText(c.server)
      spProtocol.setSelection(c.protocol.ordinal)
      etPath.setText(c.path)
      etPort.setText(if (c.port == 0) "" else c.port.toString())
      spRes.setSelection(c.resolution.ordinal)
      etFps.setText(c.fps.toString())
      etBitrate.setText(c.videoKbps.toString())
      etKey.setText(c.keyframeSec.toString())
      spCodec.setSelection(c.codec.ordinal)
      spProfile.setSelection(c.profile.ordinal)
      cbAdaptive.isChecked = c.adaptiveBitrate
      etSrt.setText(c.srtLatencyMs.toString())
      cbAudio.isChecked = c.audio
    }

    fun read(): StreamConfig = StreamConfig(
      server = etServer.text.toString().trim(),
      protocol = protocols[spProtocol.selectedItemPosition.coerceAtLeast(0)],
      port = etPort.text.toString().trim().toIntOrNull() ?: 0,
      path = etPath.text.toString().trim(),
      resolution = StreamConfig.Resolution.entries[spRes.selectedItemPosition.coerceAtLeast(0)],
      fps = etFps.text.toString().trim().toIntOrNull() ?: -1,
      videoKbps = etBitrate.text.toString().trim().toIntOrNull() ?: -1,
      keyframeSec = etKey.text.toString().trim().toIntOrNull() ?: -1,
      codec = StreamConfig.Codec.entries[spCodec.selectedItemPosition.coerceAtLeast(0)],
      profile = StreamConfig.Profile.entries[spProfile.selectedItemPosition.coerceAtLeast(0)],
      adaptiveBitrate = cbAdaptive.isChecked,
      audio = cbAudio.isChecked,
      srtLatencyMs = etSrt.text.toString().trim().toIntOrNull() ?: -1,
    )

    fun refreshPreview() {
      val c = read()
      txtHelp.setText(protocolHelp(c.protocol))
      rowSrt.visibility = if (c.protocol == StreamConfig.Protocol.SRT) View.VISIBLE else View.GONE
      val problems = c.validate()
      if (problems.isEmpty()) {
        txtUrlPrev.text = c.url()
        txtViewer.text = getString(R.string.cfg_viewer_fmt, c.viewerUrl())
      } else {
        txtUrlPrev.text = problems.joinToString("\n") { getString(problemText(it)) }
        txtViewer.text = ""
      }
    }

    fill(cfg)
    val watcher = object : TextWatcher {
      override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
      override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
      override fun afterTextChanged(s: Editable?) = refreshPreview()
    }
    listOf(etServer, etPath, etPort, etFps, etBitrate, etKey, etSrt).forEach { it.addTextChangedListener(watcher) }
    val selListener = object : AdapterView.OnItemSelectedListener {
      override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) = refreshPreview()
      override fun onNothingSelected(parent: AdapterView<*>?) {}
    }
    spProtocol.onItemSelectedListener = selListener
    spRes.onItemSelectedListener = selListener
    spCodec.onItemSelectedListener = selListener
    refreshPreview()

    btnTest.setOnClickListener {
      val host = etServer.text.toString().trim()
      if (!StreamConfig.isValidHost(host)) {
        txtTest.setText(R.string.err_server); return@setOnClickListener
      }
      txtTest.setText(R.string.test_running)
      thread(name = "som5g-test") {
        val msg = try {
          val t0 = SystemClock.elapsedRealtime()
          Socket().use { it.connect(InetSocketAddress(host, 8554), 3000) }
          getString(R.string.test_ok_fmt, host, (SystemClock.elapsedRealtime() - t0).toInt())
        } catch (e: Exception) {
          getString(R.string.test_fail_fmt, host, e.javaClass.simpleName)
        }
        runOnUiThread { txtTest.text = msg }
      }
    }

    val dialog = AlertDialog.Builder(this)
      .setTitle(R.string.cfg_title)
      .setView(v)
      .setPositiveButton(R.string.cfg_apply, null)
      .setNegativeButton(R.string.cfg_cancel, null)
      .setNeutralButton(R.string.cfg_reset, null)
      .create()
    dialog.setOnShowListener {
      dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
        val c = read()
        val problems = c.validate()
        if (problems.isEmpty()) {
          dialog.dismiss()
          applyConfig(c)
        } else {
          toast(problems.joinToString("\n") { getString(problemText(it)) })
        }
      }
      dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener {
        fill(StreamConfig()); refreshPreview()
      }
    }
    dialog.show()
  }

  private fun simpleAdapter(items: List<String>) =
    ArrayAdapter(this, android.R.layout.simple_spinner_item, items).apply {
      setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
    }

  private fun protocolLabel(p: StreamConfig.Protocol) = when (p) {
    StreamConfig.Protocol.SRT -> R.string.proto_srt
    StreamConfig.Protocol.RTSP_TCP -> R.string.proto_rtsp_tcp
    StreamConfig.Protocol.RTSP_UDP -> R.string.proto_rtsp_udp
  }

  private fun protocolHelp(p: StreamConfig.Protocol) = when (p) {
    StreamConfig.Protocol.SRT -> R.string.help_srt
    StreamConfig.Protocol.RTSP_TCP -> R.string.help_rtsp_tcp
    StreamConfig.Protocol.RTSP_UDP -> R.string.help_rtsp_udp
  }

  private fun problemText(p: StreamConfig.Problem) = when (p) {
    StreamConfig.Problem.SERVER -> R.string.err_server
    StreamConfig.Problem.PATH -> R.string.err_path
    StreamConfig.Problem.PORT -> R.string.err_port
    StreamConfig.Problem.FPS -> R.string.err_fps
    StreamConfig.Problem.BITRATE -> R.string.err_bitrate
    StreamConfig.Problem.KEYFRAME -> R.string.err_keyframe
    StreamConfig.Problem.SRT_LATENCY -> R.string.err_srt_latency
  }

  // ---------------------------------------------------------------- utilitats

  private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

  private fun fmtKbps(kbps: Int) =
    if (kbps >= 1000) String.format(Locale.US, "%.1f Mbit/s", kbps / 1000f) else "$kbps kbit/s"

  private fun fmtBps(bps: Long) = fmtKbps((bps / 1000).toInt())

  private fun nearestStep(kbps: Int) =
    BITRATE_STEPS.indices.minBy { kotlin.math.abs(BITRATE_STEPS[it] - kbps) }

  companion object {
    private val PERMISSIONS = arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
    private const val REQ_PERMISSIONS = 5
    private const val RETRIES = 10
    private const val RETRY_DELAY_MS = 3000L
    private const val AUDIO_SAMPLE_RATE = 44100
    private const val AUDIO_BITRATE = 96 * 1000
    /** La taxa adaptativa no baixa d'aquí (kbit/s). */
    private const val MIN_ADAPTIVE_KBPS = 300
    /** Passos de la barra de taxa (kbit/s). Al diàleg es pot posar qualsevol valor. */
    val BITRATE_STEPS = listOf(300, 500, 800, 1000, 1500, 2000, 2500, 3000, 4000, 5000, 6000, 8000, 10000, 15000, 20000)
  }
}
