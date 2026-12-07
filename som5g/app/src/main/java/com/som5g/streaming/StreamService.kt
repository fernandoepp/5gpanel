package com.som5g.streaming

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Binder
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.view.SurfaceView
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.pedro.common.ConnectChecker
import com.pedro.common.StreamingStatsReport
import com.pedro.common.VideoCodec
import com.pedro.encoder.input.sources.video.Camera2Source
import com.pedro.library.generic.GenericStream
import com.pedro.library.util.QueueAwareBitrateAdapter
import com.pedro.rtsp.rtsp.Protocol as RtspProtocol
import com.som5g.R

/**
 * Motor d'emissió. Viu en un servei perquè l'emissió continuï amb la pantalla apagada o amb una
 * altra app al davant: mentre s'emet és un servei en primer pla (tipus càmera + micròfon) amb una
 * notificació que mostra l'estat i té el botó Aturar. La pantalla (StreamingActivity) s'hi lliga
 * per mostrar la previsualització i les dades.
 */
class StreamService : Service(), ConnectChecker {

  enum class State { IDLE, CONNECTING, LIVE, RETRYING, RESTARTING }

  /** Rep avisos (sempre al fil principal) quan canvia alguna dada. */
  fun interface Listener {
    fun onStreamEvent(message: String?)
  }

  inner class LocalBinder : Binder() {
    val service: StreamService get() = this@StreamService
  }

  private val binder = LocalBinder()
  private val main = Handler(Looper.getMainLooper())
  private lateinit var store: StreamConfigStore
  lateinit var stream: GenericStream
    private set

  var cfg: StreamConfig = StreamConfig()
    private set
  var state = State.IDLE
    private set
  var sentFps = 0
    private set
  var realBps = 0L
    private set
  var lastReport: StreamingStatsReport? = null
    private set
  /** Perfil H.264 que ha acceptat el codificador (pot ser més baix que el demanat). */
  var activeProfile: StreamConfig.Profile? = null
    private set
  /** Taxa posada per la taxa adaptativa (kbit/s); null si no ha tocat res. */
  var adaptedKbps: Int? = null
    private set
  /** Si el darrer prepare() ha fallat i s'ha tornat enrere. */
  var lastPrepareFailed = false
    private set

  private var bitrateAdapter: QueueAwareBitrateAdapter? = null
  private var listener: Listener? = null
  private var wakeLock: PowerManager.WakeLock? = null
  private var inForeground = false
  private var lastNotifyMs = 0L

  val isStreaming: Boolean get() = stream.isStreaming

  // ---------------------------------------------------------------- cicle de vida

  override fun onCreate() {
    super.onCreate()
    store = StreamConfigStore(this)
    cfg = store.load()
    stream = GenericStream(this, this).apply {
      getGlInterface().autoHandleOrientation = true
      getStreamClient().setReTries(RETRIES)
      setFpsListener { fps -> main.post { sentFps = fps; changed() } }
    }
    if (!prepare(cfg)) {
      cfg = StreamConfig(path = cfg.path, server = cfg.server)
      if (!prepare(cfg)) prepare(StreamConfig().also { cfg = it })
      store.save(cfg)
    }
  }

  override fun onBind(intent: Intent?): IBinder = binder

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (intent?.action == ACTION_STOP) stopLive()
    return START_NOT_STICKY
  }

  override fun onDestroy() {
    if (stream.isStreaming) stream.stopStream()
    stream.release()
    releaseWakeLock()
    super.onDestroy()
  }

  fun setListener(l: Listener?) {
    listener = l
  }

  // ---------------------------------------------------------------- previsualització

  fun attachPreview(view: SurfaceView) {
    if (!stream.isOnPreview) stream.startPreview(view)
    stream.getGlInterface().setPreviewResolution(view.width, view.height)
  }

  fun setPreviewSize(width: Int, height: Int) {
    stream.getGlInterface().setPreviewResolution(width, height)
  }

  /** Treu la previsualització; si s'està emetent, la càmera i el codificador continuen. */
  fun detachPreview() {
    if (stream.isOnPreview) stream.stopPreview()
  }

  fun switchCamera() {
    (stream.videoSource as? Camera2Source)?.switchCamera()
  }

  // ---------------------------------------------------------------- emissió

  fun startLive() {
    if (stream.isStreaming) return
    // Servei iniciat (no només lligat) perquè sobrevisqui quan es tanca la pantalla
    ContextCompat.startForegroundService(this, Intent(this, StreamService::class.java))
    goForeground()
    acquireWakeLock()
    configureClient(cfg)
    state = State.CONNECTING
    stream.startStream(cfg.url())
    changed()
  }

  fun stopLive() {
    if (stream.isStreaming) stream.stopStream()
    state = State.IDLE
    lastReport = null
    sentFps = 0
    realBps = 0
    releaseWakeLock()
    leaveForeground()
    changed()
  }

  /**
   * Aplica una configuració nova. La taxa es canvia en calent; resolució/fps/còdec/orientació
   * reinicien el codificador; servidor/protocol/camí reconnecten.
   * @param hadPreview la pantalla tenia previsualització (cal tornar-la a posar després).
   * @return true si s'ha hagut de treure la previsualització (la pantalla l'ha de tornar a lligar).
   */
  fun applyConfig(next: StreamConfig): Boolean {
    val prev = cfg
    val wasStreaming = stream.isStreaming
    val restart = prev.needsRestart(next)
    val reconnect = prev.needsReconnect(next)
    var previewRemoved = false
    lastPrepareFailed = false

    if (!restart && !reconnect) {
      if (next.videoKbps != prev.videoKbps || next.adaptiveBitrate != prev.adaptiveBitrate) {
        stream.setVideoBitrateOnFly(next.videoKbps * 1000)
        resetAdapter(next)
      }
      cfg = next
    } else {
      if (wasStreaming) {
        state = State.RESTARTING
        changed()
        stream.stopStream()
      }
      if (restart) {
        if (stream.isOnPreview) { stream.stopPreview(); previewRemoved = true }
        if (prepare(next)) {
          cfg = next
        } else {
          lastPrepareFailed = true
          cfg = if (prepare(prev)) prev else StreamConfig().also { prepare(it) }
        }
      } else {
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
    changed(if (lastPrepareFailed) getString(R.string.toast_prepare_failed) else null)
    return previewRemoved
  }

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
      fps = c.fps, iFrameInterval = c.keyframeSec, rotation = c.orientation.rotation, profile = profile,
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
        main.post { adaptedKbps = bps / 1000; changed() }
      }
  }

  private fun configureClient(c: StreamConfig) {
    val client = stream.getStreamClient()
    client.setProtocol(if (c.protocol == StreamConfig.Protocol.RTSP_UDP) RtspProtocol.UDP else RtspProtocol.TCP)
    client.setOnlyVideo(!c.audio)
  }

  // ---------------------------------------------------------------- ConnectChecker

  override fun onConnectionStarted(url: String) {
    main.post { state = State.CONNECTING; bitrateAdapter?.reset(); changed() }
  }

  override fun onConnectionSuccess() {
    main.post { state = State.LIVE; changed(getString(R.string.toast_connected)) }
  }

  override fun onConnectionFailed(reason: String) {
    main.post {
      if (stream.getStreamClient().reTry(RETRY_DELAY_MS, reason, null)) {
        state = State.RETRYING
        changed(getString(R.string.toast_retry_fmt, reason))
      } else {
        stopLive()
        changed(getString(R.string.toast_failed_fmt, reason))
      }
    }
  }

  override fun onDisconnect() {
    main.post {
      // En un reinici (canvi de fps/resolució) ja s'ha tornat a connectar: no el marquem com aturat
      if (!stream.isStreaming) state = State.IDLE
      lastReport = null
      changed()
    }
  }

  override fun onAuthError() {
    onConnectionFailed("auth")
  }

  override fun onAuthSuccess() {}

  override fun onNewBitrate(bitrate: Long) {
    main.post { realBps = bitrate; changed() }
  }

  override fun onStreamingStats(report: StreamingStatsReport) {
    main.post {
      lastReport = report
      bitrateAdapter?.onStreamingStats(report)
      if (report.smoothedBitrate > 0) realBps = report.smoothedBitrate
      changed()
    }
  }

  // ---------------------------------------------------------------- notificació

  private fun changed(message: String? = null) {
    listener?.onStreamEvent(message)
    if (inForeground) {
      val now = SystemClock.elapsedRealtime()
      if (message != null || now - lastNotifyMs >= NOTIFY_EVERY_MS) {
        lastNotifyMs = now
        getSystemService(NotificationManager::class.java).notify(NOTIF_ID, buildNotification())
      }
    }
  }

  private fun goForeground() {
    createChannel()
    var type = ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA
    if (granted(Manifest.permission.RECORD_AUDIO)) type = type or ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
    ServiceCompat.startForeground(this, NOTIF_ID, buildNotification(), type)
    inForeground = true
  }

  private fun leaveForeground() {
    if (!inForeground) return
    ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
    inForeground = false
    stopSelf() // si la pantalla hi està lligada, el servei continua viu fins que es deslligui
  }

  private fun createChannel() {
    val nm = getSystemService(NotificationManager::class.java)
    if (nm.getNotificationChannel(CHANNEL_ID) == null) {
      nm.createNotificationChannel(
        NotificationChannel(CHANNEL_ID, getString(R.string.notif_channel), NotificationManager.IMPORTANCE_LOW)
      )
    }
  }

  private fun buildNotification(): Notification {
    val open = PendingIntent.getActivity(
      this, 0, Intent(this, StreamingActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
      PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
    val stop = PendingIntent.getService(
      this, 1, Intent(this, StreamService::class.java).setAction(ACTION_STOP),
      PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
    val title = when (state) {
      State.LIVE -> getString(R.string.notif_live_fmt, cfg.path)
      State.RETRYING -> getString(R.string.state_retrying)
      State.RESTARTING -> getString(R.string.state_restarting)
      else -> getString(R.string.state_connecting)
    }
    val text = getString(
      R.string.notif_text_fmt, sentFps, cfg.fps, "${cfg.encodedWidth}×${cfg.encodedHeight}",
      Format.kbps((realBps / 1000).toInt()),
    )
    return NotificationCompat.Builder(this, CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_stat_live)
      .setContentTitle(title)
      .setContentText(text)
      .setSubText(cfg.url())
      .setOngoing(true)
      .setOnlyAlertOnce(true)
      .setCategory(NotificationCompat.CATEGORY_SERVICE)
      .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
      .setContentIntent(open)
      .addAction(0, getString(R.string.stop_live), stop)
      .build()
  }

  // ---------------------------------------------------------------- utilitats

  private fun granted(p: String) = ContextCompat.checkSelfPermission(this, p) == PackageManager.PERMISSION_GRANTED

  private fun acquireWakeLock() {
    if (wakeLock?.isHeld == true) return
    wakeLock = (getSystemService(Context.POWER_SERVICE) as PowerManager)
      .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "som5g:streaming").apply { acquire() }
  }

  private fun releaseWakeLock() {
    wakeLock?.let { if (it.isHeld) it.release() }
    wakeLock = null
  }

  companion object {
    const val ACTION_STOP = "com.som5g.streaming.STOP"
    private const val CHANNEL_ID = "streaming"
    private const val NOTIF_ID = 5
    private const val NOTIFY_EVERY_MS = 1000L
    private const val RETRIES = 10
    private const val RETRY_DELAY_MS = 3000L
    private const val AUDIO_SAMPLE_RATE = 44100
    private const val AUDIO_BITRATE = 96 * 1000
    /** La taxa adaptativa no baixa d'aquí (kbit/s). */
    private const val MIN_ADAPTIVE_KBPS = 300
  }
}
