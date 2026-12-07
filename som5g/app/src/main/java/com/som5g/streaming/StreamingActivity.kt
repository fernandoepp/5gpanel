package com.som5g.streaming

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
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
import com.pedro.common.Throughput
import com.som5g.R
import com.som5g.log.LogActivity
import com.som5g.radio.CqiSource
import com.som5g.padForSystemBars
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.concurrent.thread

/**
 * Pantalla d'emissió: previsualització, dades en directe i controls. L'emissió la fa
 * [StreamService], així continua encara que es tanqui aquesta pantalla o s'apagui el mòbil.
 *
 * A la pantalla es veu el que s'envia de veritat: imatges per segon que surten del codificador,
 * resolució, còdec i taxa real/objectiu. La pantalla pot girar lliurement; l'orientació del vídeo
 * enviat es tria als paràmetres.
 */
class StreamingActivity : AppCompatActivity(), StreamService.Listener {

  private var svc: StreamService? = null

  private lateinit var preview: SurfaceView
  private lateinit var txtState: TextView
  private lateinit var txtAuto: TextView
  private lateinit var cbAuto: CheckBox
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

  private var surfaceReady = false
  /** Evita que els spinners disparin canvis quan els omplim des del codi. */
  private var updatingControls = false

  private val connection = object : ServiceConnection {
    override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
      val s = (binder as StreamService.LocalBinder).service
      svc = s
      s.setListener(this@StreamingActivity)
      if (surfaceReady) s.attachPreview(preview)
      refreshControls()
      refreshOverlay()
    }

    override fun onServiceDisconnected(name: ComponentName?) {
      svc = null
    }
  }

  // ---------------------------------------------------------------- cicle de vida

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_streaming)
    findViewById<View>(R.id.overlay_root).padForSystemBars()
    bindViews()
    if (hasPermissions()) bindStream()
    else ActivityCompat.requestPermissions(this, permissionsToAsk(), REQ_PERMISSIONS)
  }

  override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    if (requestCode != REQ_PERMISSIONS) return
    if (hasPermissions()) bindStream()
    else {
      toast(getString(R.string.toast_permissions))
      finish()
    }
  }

  override fun onDestroy() {
    svc?.let {
      it.setListener(null)
      it.detachPreview()
      unbindService(connection)
    }
    svc = null
    super.onDestroy()
  }

  private fun bindStream() {
    bindService(Intent(this, StreamService::class.java), connection, Context.BIND_AUTO_CREATE)
  }

  /** Càmera i micròfon són obligatoris; les notificacions (Android 13+) només es demanen. */
  private fun hasPermissions() = REQUIRED.all {
    ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
  }

  private fun permissionsToAsk(): Array<String> =
    if (Build.VERSION.SDK_INT >= 33) REQUIRED + Manifest.permission.POST_NOTIFICATIONS else REQUIRED

  override fun onStreamEvent(message: String?) {
    if (message != null) toast(message)
    refreshControls()
    refreshOverlay()
  }

  override fun onPreviewRemoved() {
    if (surfaceReady) svc?.attachPreview(preview)
  }

  // ---------------------------------------------------------------- vistes

  private fun bindViews() {
    preview = findViewById(R.id.preview)
    txtState = findViewById(R.id.txt_state)
    txtAuto = findViewById(R.id.txt_auto)
    cbAuto = findViewById(R.id.cb_auto)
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
        svc?.attachPreview(preview)
      }

      override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        svc?.setPreviewSize(width, height)
      }

      override fun surfaceDestroyed(holder: SurfaceHolder) {
        surfaceReady = false
        svc?.detachPreview()
      }
    })

    btnLive.setOnClickListener {
      val s = svc ?: return@setOnClickListener
      if (s.isStreaming) s.stopLive() else s.startLive()
    }
    findViewById<Button>(R.id.btn_switch).setOnClickListener { svc?.switchCamera() }
    findViewById<Button>(R.id.btn_settings).setOnClickListener { showConfigDialog() }
    findViewById<Button>(R.id.btn_log).setOnClickListener { startActivity(Intent(this, LogActivity::class.java)) }
    cbAuto.setOnCheckedChangeListener { _, checked ->
      if (updatingControls) return@setOnCheckedChangeListener
      val c = svc?.cfg ?: return@setOnCheckedChangeListener
      if (checked != c.autoQuality) {
        apply(c.copy(autoQuality = checked))
        toast(getString(if (checked) R.string.toast_auto_on else R.string.toast_auto_off))
      }
    }
    cbAuto.setOnLongClickListener { startActivity(Intent(this, CqiTableActivity::class.java)); true }

    spFps.adapter = overlayAdapter(StreamConfig.FPS_CHOICES.map { it.toString() })
    spResolution.adapter = overlayAdapter(StreamConfig.Resolution.entries.map { it.label })
    spFps.onItemSelectedListener = onSelected { pos ->
      val c = svc?.cfg ?: return@onSelected
      val fps = StreamConfig.FPS_CHOICES[pos]
      if (fps != c.fps) apply(c.copy(fps = fps))
    }
    spResolution.onItemSelectedListener = onSelected { pos ->
      val c = svc?.cfg ?: return@onSelected
      val r = StreamConfig.Resolution.entries[pos]
      if (r != c.resolution) apply(c.copy(resolution = r))
    }

    sbBitrate.max = BITRATE_STEPS.lastIndex
    sbBitrate.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
      override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) {
        if (fromUser) txtBitrateTarget.text = Format.kbps(BITRATE_STEPS[progress])
      }

      override fun onStartTrackingTouch(sb: SeekBar) {}

      override fun onStopTrackingTouch(sb: SeekBar) {
        val c = svc?.cfg ?: return
        val kbps = BITRATE_STEPS[sb.progress]
        if (kbps != c.videoKbps) {
          apply(c.copy(videoKbps = kbps))
          if (svc?.isStreaming == true) toast(getString(R.string.toast_bitrate_applied_fmt, Format.kbps(kbps)))
        }
      }
    })
  }

  private fun apply(next: StreamConfig) {
    val s = svc ?: return
    if (s.applyConfig(next) && surfaceReady) s.attachPreview(preview)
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

  /** Posa els controls ràpids d'acord amb la configuració del servei. */
  private fun refreshControls() {
    val s = svc ?: return
    val cfg = s.active
    val auto = s.cfg.autoQuality
    updatingControls = true
    cbAuto.isChecked = auto
    val fpsIdx = StreamConfig.FPS_CHOICES.indexOf(cfg.fps)
    if (fpsIdx >= 0) spFps.setSelection(fpsIdx, false)
    spResolution.setSelection(cfg.resolution.ordinal, false)
    if (!sbBitrate.isPressed) sbBitrate.progress = nearestStep(cfg.videoKbps)
    txtBitrateTarget.text = Format.kbps(cfg.videoKbps)
    // En automàtic els valors els posa el CQI: es veuen però no es toquen
    spFps.isEnabled = !auto
    spResolution.isEnabled = !auto
    sbBitrate.isEnabled = !auto
    updatingControls = false
  }

  private fun refreshOverlay() {
    val s = svc ?: return
    val cfg = s.active
    val (stateText, color) = when (s.state) {
      StreamService.State.IDLE -> getString(R.string.state_idle) to R.color.state_idle
      StreamService.State.CONNECTING -> getString(R.string.state_connecting) to R.color.state_connecting
      StreamService.State.LIVE -> getString(R.string.state_live) to R.color.state_live
      StreamService.State.RETRYING ->
        getString(R.string.state_retrying_fmt, s.retries, StreamService.RETRIES) to R.color.state_connecting
      StreamService.State.RESTARTING -> getString(R.string.state_restarting) to R.color.state_connecting
      StreamService.State.SERVING -> getString(R.string.state_serving_fmt, s.viewers) to R.color.state_live
    }
    txtState.text = stateText
    txtState.setTextColor(ContextCompat.getColor(this, color))

    if (s.cfg.autoQuality) {
      txtAuto.visibility = View.VISIBLE
      val r = s.signal?.cqi
      txtAuto.text = if (r?.cqi == null) getString(R.string.auto_no_cqi)
      else getString(R.string.auto_fmt, r.cqi, getString(sourceText(r.source)))
    } else {
      txtAuto.visibility = View.GONE
    }

    val live = s.state == StreamService.State.LIVE || s.state == StreamService.State.SERVING
    txtFps.text = if (live) getString(R.string.fps_fmt, s.sentFps, cfg.fps)
    else getString(R.string.fps_idle_fmt, cfg.fps)
    val codecText = if (cfg.codec == StreamConfig.Codec.H264)
      "H264 ${(s.activeProfile ?: cfg.profile).name.lowercase().replaceFirstChar { it.uppercase() }}" else cfg.codec.name
    val size = "${cfg.resolution.label} (${cfg.encodedWidth}×${cfg.encodedHeight})"
    txtQuality.text = getString(R.string.quality_fmt, size, codecText, cfg.keyframeSec)
    val target = s.adaptedKbps?.takeIf { cfg.adaptiveBitrate && it < cfg.videoKbps }
    val targetText = if (target != null) getString(R.string.adapted_fmt, Format.kbps(target), Format.kbps(cfg.videoKbps))
    else Format.kbps(cfg.videoKbps)
    txtBitrate.text = if (live) getString(R.string.bitrate_fmt, Format.bps(s.realBps), targetText)
    else getString(R.string.bitrate_idle_fmt, targetText)

    val r = s.lastReport
    val err = s.lastError
    txtNet.visibility = if ((live && r != null) || (!live && err != null)) View.VISIBLE else View.GONE
    if (!live && err != null) txtNet.text = getString(R.string.last_error_fmt, err)
    if (live && r != null) {
      val net = when (r.throughput) {
        Throughput.SUFFICIENT -> getString(R.string.net_ok)
        Throughput.INSUFFICIENT -> getString(R.string.net_low)
        else -> getString(R.string.net_unknown)
      }
      val dropped = s.stream.getStreamClient().getDroppedVideoFrames()
      txtNet.text = getString(R.string.net_fmt, (r.queueBytesOut / 1024).toInt(), net, dropped)
    }
    txtUrl.text = if (cfg.direct) getString(R.string.direct_url_fmt, s.directUrl() ?: getString(R.string.nt_no_ip))
    else cfg.url()

    btnLive.setText(if (s.isStreaming) R.string.stop_live else R.string.go_live)
    btnLive.setBackgroundResource(if (s.isStreaming) R.drawable.btn_live else R.drawable.btn_idle)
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
    val spOrient = v.findViewById<Spinner>(R.id.sp_orientation)
    val etFps = v.findViewById<EditText>(R.id.et_fps)
    val etBitrate = v.findViewById<EditText>(R.id.et_bitrate)
    val etKey = v.findViewById<EditText>(R.id.et_keyframe)
    val spCodec = v.findViewById<Spinner>(R.id.sp_codec)
    val spProfile = v.findViewById<Spinner>(R.id.sp_profile)
    val cbAdaptive = v.findViewById<CheckBox>(R.id.cb_adaptive)
    val cbAutoCfg = v.findViewById<CheckBox>(R.id.cb_auto_cfg)
    val cbDirect = v.findViewById<CheckBox>(R.id.cb_direct)
    v.findViewById<Button>(R.id.btn_cqi_table).setOnClickListener {
      startActivity(Intent(this, CqiTableActivity::class.java))
    }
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
    spOrient.adapter = simpleAdapter(listOf(getString(R.string.orient_landscape), getString(R.string.orient_portrait)))
    spCodec.adapter = simpleAdapter(StreamConfig.Codec.entries.map { it.name })
    spProfile.adapter = simpleAdapter(StreamConfig.Profile.entries.map { it.name.lowercase().replaceFirstChar { c -> c.uppercase() } })

    fun fill(c: StreamConfig) {
      etServer.setText(c.server)
      spProtocol.setSelection(c.protocol.ordinal)
      etPath.setText(c.path)
      etPort.setText(if (c.port == 0) "" else c.port.toString())
      spRes.setSelection(c.resolution.ordinal)
      spOrient.setSelection(c.orientation.ordinal)
      etFps.setText(c.fps.toString())
      etBitrate.setText(c.videoKbps.toString())
      etKey.setText(c.keyframeSec.toString())
      spCodec.setSelection(c.codec.ordinal)
      spProfile.setSelection(c.profile.ordinal)
      cbAdaptive.isChecked = c.adaptiveBitrate
      cbAutoCfg.isChecked = c.autoQuality
      cbDirect.isChecked = c.direct
      etSrt.setText(c.srtLatencyMs.toString())
      cbAudio.isChecked = c.audio
    }

    fun read(): StreamConfig = StreamConfig(
      server = etServer.text.toString().trim(),
      protocol = protocols[spProtocol.selectedItemPosition.coerceAtLeast(0)],
      port = etPort.text.toString().trim().toIntOrNull() ?: 0,
      path = etPath.text.toString().trim(),
      resolution = StreamConfig.Resolution.entries[spRes.selectedItemPosition.coerceAtLeast(0)],
      orientation = StreamConfig.VideoOrientation.entries[spOrient.selectedItemPosition.coerceAtLeast(0)],
      fps = etFps.text.toString().trim().toIntOrNull() ?: -1,
      videoKbps = etBitrate.text.toString().trim().toIntOrNull() ?: -1,
      keyframeSec = etKey.text.toString().trim().toIntOrNull() ?: -1,
      codec = StreamConfig.Codec.entries[spCodec.selectedItemPosition.coerceAtLeast(0)],
      profile = StreamConfig.Profile.entries[spProfile.selectedItemPosition.coerceAtLeast(0)],
      adaptiveBitrate = cbAdaptive.isChecked,
      audio = cbAudio.isChecked,
      srtLatencyMs = etSrt.text.toString().trim().toIntOrNull() ?: -1,
      autoQuality = cbAutoCfg.isChecked,
      direct = cbDirect.isChecked,
    )

    fun refreshPreview() {
      val c = read()
      txtHelp.setText(protocolHelp(c.protocol))
      rowSrt.visibility = if (c.protocol == StreamConfig.Protocol.SRT) View.VISIBLE else View.GONE
      val problems = c.validate()
      if (c.direct) {
        txtUrlPrev.text = getString(R.string.direct_url_fmt, svc?.directUrl() ?: getString(R.string.nt_no_ip))
        txtViewer.text = ""
      } else if (problems.isEmpty()) {
        txtUrlPrev.text = c.url()
        txtViewer.text = getString(R.string.cfg_viewer_fmt, c.viewerUrl())
      } else {
        txtUrlPrev.text = problems.joinToString("\n") { getString(problemText(it)) }
        txtViewer.text = ""
      }
    }

    val cfg = svc?.cfg ?: StreamConfig()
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
    spOrient.onItemSelectedListener = selListener
    spCodec.onItemSelectedListener = selListener
    cbDirect.setOnCheckedChangeListener { _, _ -> refreshPreview() }
    refreshPreview()

    btnTest.setOnClickListener {
      val host = etServer.text.toString().trim()
      if (!StreamConfig.isValidHost(host)) {
        txtTest.setText(R.string.err_server); return@setOnClickListener
      }
      txtTest.setText(R.string.test_running)
      val c = read()
      // SRT va per UDP (no es pot provar amb una connexió): es prova l'RTSP del mateix servidor
      val port = if (c.protocol == StreamConfig.Protocol.SRT) 8554 else c.effectivePort
      val target = "$host:$port"
      thread(name = "som5g-test") {
        val msg = try {
          val t0 = SystemClock.elapsedRealtime()
          Socket().use { it.connect(InetSocketAddress(host, port), 3000) }
          getString(R.string.test_ok_fmt, target, (SystemClock.elapsedRealtime() - t0).toInt())
        } catch (e: Exception) {
          getString(R.string.test_fail_fmt, target, e.javaClass.simpleName)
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
          apply(c)
        } else {
          toast(problems.joinToString("\n") { getString(problemText(it)) })
        }
      }
      dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener {
        fill(StreamConfig(path = StreamConfig.defaultPathFor(Build.MODEL ?: ""))); refreshPreview()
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

  private fun sourceText(src: CqiSource) = when (src) {
    CqiSource.REPORTED -> R.string.cqi_src_reported
    CqiSource.SINR -> R.string.cqi_src_sinr
    CqiSource.RSRP -> R.string.cqi_src_rsrp
    CqiSource.NONE -> R.string.cqi_src_none
  }

  private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

  private fun nearestStep(kbps: Int) =
    BITRATE_STEPS.indices.minBy { kotlin.math.abs(BITRATE_STEPS[it] - kbps) }

  companion object {
    private val REQUIRED = arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
    private const val REQ_PERMISSIONS = 5
    /** Passos de la barra de taxa (kbit/s). Al diàleg es pot posar qualsevol valor. */
    val BITRATE_STEPS = listOf(300, 500, 800, 1000, 1500, 2000, 2500, 3000, 4000, 5000, 6000, 8000, 10000, 15000, 20000)
  }
}
