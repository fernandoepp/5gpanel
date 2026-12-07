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
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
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
import com.pedro.library.base.StreamBase
import com.pedro.library.generic.GenericStream
import com.pedro.rtspserver.RtspServerStream
import com.pedro.rtspserver.server.ClientListener
import com.pedro.rtspserver.server.ServerClient
import com.som5g.netinfo.NetData
import com.pedro.library.util.QueueAwareBitrateAdapter
import com.pedro.rtsp.rtsp.Protocol as RtspProtocol
import com.som5g.R
import com.som5g.log.AppLog
import com.som5g.radio.AutoQualityController
import com.som5g.radio.CqiProfile
import com.som5g.radio.SignalMonitor
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.concurrent.thread

/**
 * Motor d'emissió. Viu en un servei perquè l'emissió continuï amb la pantalla apagada o amb una
 * altra app al davant: mentre s'emet és un servei en primer pla (tipus càmera + micròfon) amb una
 * notificació que mostra l'estat i té el botó Aturar. La pantalla (StreamingActivity) s'hi lliga
 * per mostrar la previsualització i les dades.
 */
class StreamService : Service(), ConnectChecker {

  /** SERVING = mode directe: el mòbil és servidor RTSP i espera (o ja té) espectadors. */
  enum class State { IDLE, CONNECTING, LIVE, RETRYING, RESTARTING, SERVING }

  /** Rep avisos (sempre al fil principal) quan canvia alguna dada. */
  interface Listener {
    fun onStreamEvent(message: String?)
    /** El servei ha reiniciat el codificador pel seu compte (mode automàtic): cal tornar a posar
     *  la previsualització. */
    fun onPreviewRemoved() {}
  }

  inner class LocalBinder : Binder() {
    val service: StreamService get() = this@StreamService
  }

  private val binder = LocalBinder()
  private val main = Handler(Looper.getMainLooper())
  private lateinit var store: StreamConfigStore
  lateinit var stream: StreamBase
    private set

  /** Configuració triada per l'usuari (la que es desa). */
  var cfg: StreamConfig = StreamConfig()
    private set
  /** El que fa servir el codificador ara mateix: igual que [cfg] o, en mode automàtic, la
   *  resolució/fps/taxa que toca pel CQI. */
  var active: StreamConfig = StreamConfig()
    private set
  /** Últim error de connexió (es mostra a la pantalla mentre no s'està en directe). */
  var lastError: String? = null
    private set
  /** Reintents fets des de l'últim cop que s'ha estat en directe. */
  var retries = 0
    private set
  /** Darrera lectura de senyal (mode automàtic). */
  var signal: SignalMonitor.Snapshot? = null
    private set
  var state = State.IDLE
    private set
  /** Mode directe: mòbils que estan mirant. */
  var viewers = 0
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

  private lateinit var signalMonitor: SignalMonitor
  private lateinit var autoCtl: AutoQualityController
  private var autoTicking = false
  private val autoTick = object : Runnable {
    override fun run() {
      onAutoTick()
      if (autoTicking) main.postDelayed(this, AUTO_TICK_MS)
    }
  }
  private val watchdog = Runnable { onConnectTimeout() }
  private var watchdogArmed = false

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
    signalMonitor = SignalMonitor(this)
    cqiTable = store.loadCqiTable()
    autoCtl = AutoQualityController(cqiTable)
    stream = createStream(cfg.direct)
    active = cfg
    if (!prepare(active)) {
      AppLog.w(TAG_LOG, "el codificador no accepta la configuració desada; es torna als valors per defecte")
      cfg = StreamConfig(path = cfg.path, server = cfg.server)
      active = cfg
      if (!prepare(active)) prepare(StreamConfig().also { cfg = it; active = it })
      store.save(cfg)
    }
    AppLog.i(TAG_LOG, "servei creat: ${describe(active)}")
    updateAutoTicking()
  }

  /** Emissor cap al servidor del core (GenericStream) o servidor RTSP dins del mòbil (directe). */
  private fun createStream(direct: Boolean): StreamBase {
    val s: StreamBase = if (direct) {
      RtspServerStream(this, StreamConfig.DIRECT_PORT, this).apply {
        getStreamClient().setClientListener(clientListener)
      }
    } else {
      GenericStream(this, this).apply { getStreamClient().setReTries(RETRIES) }
    }
    s.getGlInterface().autoHandleOrientation = true
    s.setFpsListener { fps -> main.post { sentFps = fps; changed() } }
    return s
  }

  private val clientListener = object : ClientListener {
    override fun onClientConnected(client: ServerClient) {
      AppLog.i(TAG_LOG, "DIRECTE: espectador connectat ($client)")
      main.post { viewers++; changed(getString(R.string.toast_viewer_in)) }
    }

    override fun onClientDisconnected(client: ServerClient) {
      AppLog.i(TAG_LOG, "DIRECTE: espectador desconnectat ($client)")
      main.post { viewers = (viewers - 1).coerceAtLeast(0); changed() }
    }

    override fun onClientNewBitrate(bitrate: Long, client: ServerClient) {
      onNewBitrate(bitrate)
    }

    override fun onClientStreamingStats(report: StreamingStatsReport, client: ServerClient) {
      onStreamingStats(report)
    }
  }

  /** Canvia d'emissor (core <-> directe): cal alliberar la càmera i fer-ne un de nou. */
  private fun rebuildStream(direct: Boolean) {
    if (stream.isStreaming) stream.stopStream()
    if (stream.isOnPreview) stream.stopPreview()
    stream.release()
    viewers = 0
    stream = createStream(direct)
  }

  /** URL per mirar aquest mòbil en mode directe (amb la IP de dades mòbils). */
  fun directUrl(): String? = NetData.mainIp(this)?.first?.let { StreamConfig.directUrl(it) }

  override fun onBind(intent: Intent?): IBinder = binder

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (intent?.action == ACTION_STOP) stopLive()
    return START_NOT_STICKY
  }

  override fun onDestroy() {
    autoTicking = false
    main.removeCallbacksAndMessages(null)
    if (stream.isStreaming) stream.stopStream()
    stream.release()
    releaseWakeLock()
    super.onDestroy()
  }

  fun setListener(l: Listener?) {
    listener = l
    updateAutoTicking()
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
    if (stream.isStreaming || checking) return
    // Servei iniciat (no només lligat) perquè sobrevisqui quan es tanca la pantalla
    ContextCompat.startForegroundService(this, Intent(this, StreamService::class.java))
    goForeground()
    acquireWakeLock()
    updateAutoTicking()
    lastError = null
    retries = 0
    state = State.CONNECTING
    changed()
    val url = if (active.direct) "servidor directe ${directUrl() ?: "(sense IP)"}" else active.url()
    AppLog.i(TAG_LOG, "EMETRE -> $url (${describe(active)}; xarxa: ${networkDescription()})")
    if (active.direct || active.protocol == StreamConfig.Protocol.SRT) {
      beginStream()
      return
    }
    // RTSP va per TCP: es comprova primer que el servidor respon, així un servidor apagat o
    // inaccessible dona un error clar en 3 s en lloc de quedar-se "Connectant".
    checking = true
    val host = active.server.trim()
    val port = active.effectivePort
    thread(name = "som5g-check") {
      val err = try {
        Socket().use { it.connect(InetSocketAddress(host, port), CHECK_TIMEOUT_MS) }
        null
      } catch (e: Exception) {
        "${e.javaClass.simpleName}${e.message?.let { ": $it" } ?: ""}"
      }
      main.post {
        checking = false
        if (state != State.CONNECTING || stream.isStreaming) return@post // s'ha aturat mentrestant
        if (err == null) {
          AppLog.i(TAG_LOG, "servidor $host:$port accessible per TCP")
          beginStream()
        } else {
          AppLog.e(TAG_LOG, "servidor $host:$port no respon: $err")
          lastError = getString(R.string.err_unreachable_fmt, "$host:$port", err)
          stopLive()
          changed(lastError)
        }
      }
    }
  }

  private var checking = false

  private fun beginStream() {
    configureClient(active)
    if (active.direct) {
      // El servidor no "connecta": queda escoltant al port i els espectadors hi entren
      viewers = 0
      stream.startStream("")
      state = State.SERVING
      changed(getString(R.string.toast_direct_fmt, directUrl() ?: "?"))
      return
    }
    armWatchdog()
    stream.startStream(active.url())
  }

  fun stopLive() {
    if (stream.isStreaming) stream.stopStream()
    if (state != State.IDLE) AppLog.i(TAG_LOG, "aturat")
    disarmWatchdog()
    state = State.IDLE
    viewers = 0
    lastReport = null
    sentFps = 0
    realBps = 0
    retries = 0
    releaseWakeLock()
    leaveForeground()
    updateAutoTicking()
    changed()
  }

  // ---------------------------------------------------------------- temps límit de connexió

  private fun armWatchdog() {
    if (watchdogArmed) return
    watchdogArmed = true
    main.postDelayed(watchdog, CONNECT_TIMEOUT_MS)
  }

  private fun disarmWatchdog() {
    watchdogArmed = false
    main.removeCallbacks(watchdog)
  }

  /** Massa temps sense arribar a "en directe": s'atura i es diu per què. */
  private fun onConnectTimeout() {
    watchdogArmed = false
    if (!stream.isStreaming || state == State.LIVE) return
    val why = lastError ?: getString(R.string.err_no_answer)
    AppLog.e(TAG_LOG, "temps esgotat (${CONNECT_TIMEOUT_MS / 1000} s) sense connectar: $why")
    val msg = getString(R.string.err_timeout_fmt, (CONNECT_TIMEOUT_MS / 1000).toInt(), why)
    stopLive()
    lastError = msg
    changed(msg)
  }

  /**
   * Aplica una configuració nova. La taxa es canvia en calent; resolució/fps/còdec/orientació
   * reinicien el codificador; servidor/protocol/camí reconnecten.
   * @param hadPreview la pantalla tenia previsualització (cal tornar-la a posar després).
   * @return true si s'ha hagut de treure la previsualització (la pantalla l'ha de tornar a lligar).
   */
  fun applyConfig(next: StreamConfig): Boolean {
    if (next.autoQuality != cfg.autoQuality) {
      AppLog.i(TAG_LOG, "mode automàtic per CQI: ${if (next.autoQuality) "activat" else "desactivat"}")
      cqiTable = store.loadCqiTable()
      autoCtl.setTable(cqiTable)
      autoRejected = null
    }
    cfg = next
    store.save(cfg)
    updateAutoTicking()
    return applyActive(autoTarget() ?: next)
  }

  /** En mode automàtic, la configuració que toca pel CQI actual (null si no hi ha lectura). */
  private fun autoTarget(): StreamConfig? {
    if (!cfg.autoQuality) return null
    val d = autoCtl.update(SystemClock.elapsedRealtime(), signal?.cqi?.cqi) ?: return null
    return withProfile(cfg, d.profile)
  }

  private fun withProfile(c: StreamConfig, p: CqiProfile) =
    c.copy(resolution = p.resolution, fps = p.fps, videoKbps = p.kbps)

  private fun applyActive(next: StreamConfig): Boolean {
    val prev = active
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
      active = next
    } else {
      AppLog.i(TAG_LOG, (if (restart) "reinici del codificador: " else "reconnexió: ") + describe(next))
      if (wasStreaming) {
        state = State.RESTARTING
        changed()
        stream.stopStream()
        disarmWatchdog()
      }
      val modeChange = prev.direct != next.direct
      if (modeChange) {
        AppLog.i(TAG_LOG, if (next.direct) "mode DIRECTE (el mòbil fa de servidor RTSP)" else "mode servidor del core")
        rebuildStream(next.direct)
        previewRemoved = true
      }
      if (restart || modeChange) {
        if (stream.isOnPreview) { stream.stopPreview(); previewRemoved = true }
        if (prepare(next)) {
          active = next
        } else if (modeChange) {
          lastPrepareFailed = true
          active = StreamConfig(server = next.server, path = next.path, direct = next.direct).also { prepare(it) }
        } else {
          lastPrepareFailed = true
          AppLog.e(TAG_LOG, "el codificador no accepta ${describe(next)}; es torna a l'anterior")
          active = if (prepare(prev)) prev else StreamConfig().also { prepare(it) }
          if (!next.autoQuality) { cfg = active; store.save(cfg) }
        }
      } else {
        if (next.videoKbps != prev.videoKbps) stream.setVideoBitrateOnFly(next.videoKbps * 1000)
        resetAdapter(next)
        active = next
      }
      if (wasStreaming) {
        state = State.CONNECTING
        lastReport = null
        retries = 0
        beginStream()
      } else {
        state = State.IDLE
      }
    }
    changed(if (lastPrepareFailed) getString(R.string.toast_prepare_failed) else null)
    return previewRemoved
  }

  // ---------------------------------------------------------------- mode automàtic (CQI)

  private fun updateAutoTicking() {
    val want = cfg.autoQuality && (listener != null || stream.isStreaming)
    if (want == autoTicking) return
    autoTicking = want
    main.removeCallbacks(autoTick)
    if (want) main.post(autoTick)
  }

  private fun onAutoTick() {
    if (!cfg.autoQuality) return
    // La taula es pot haver editat a la seva pantalla (és a SharedPreferences, llegir-la és barat)
    val t = store.loadCqiTable()
    if (t != cqiTable) { cqiTable = t; autoCtl.setTable(t); autoRejected = null }
    val snap = signalMonitor.read()
    signal = snap
    val d = autoCtl.update(SystemClock.elapsedRealtime(), snap.cqi.cqi)
    if (d == null) { changed(); return }
    val target = withProfile(cfg, d.profile)
    val busy = state == State.CONNECTING || state == State.RETRYING || state == State.RESTARTING || checking
    when {
      active.needsRestart(target) -> if (!busy && target != autoRejected) {
        AppLog.i(TAG_LOG, "AUTO: CQI ${d.cqi} (${snap.cqi.source}) -> ${p(d.profile)}")
        if (applyActive(target)) listener?.onPreviewRemoved()
        // Si el mòbil no admet aquesta combinació no es torna a provar cada segon
        autoRejected = if (lastPrepareFailed) target else null
      } else changed()
      target.videoKbps != active.videoKbps -> {
        AppLog.i(TAG_LOG, "AUTO: CQI ${d.cqi} -> taxa ${d.profile.kbps} kbit/s")
        applyActive(target)
      }
      else -> changed()
    }
  }

  private var autoRejected: StreamConfig? = null
  private var cqiTable: List<CqiProfile> = emptyList()

  private fun p(x: CqiProfile) = "${x.resolution.label} ${x.fps} fps ${x.kbps} kbit/s"

  private fun prepare(c: StreamConfig): Boolean = try {
    AppLog.i(TAG_LOG, "prepara codificador: ${describe(c)}")
    stream.setVideoCodec(if (c.codec == StreamConfig.Codec.H265) VideoCodec.H265 else VideoCodec.H264)
    val videoOk = prepareVideoWithProfile(c)
    val audioOk = stream.prepareAudio(AUDIO_SAMPLE_RATE, true, AUDIO_BITRATE)
    stream.getStreamClient().setOnlyVideo(!c.audio)
    resetAdapter(c)
    videoOk && audioOk
  } catch (e: IllegalArgumentException) {
    AppLog.e(TAG_LOG, "prepare", e); false
  } catch (e: IllegalStateException) {
    AppLog.e(TAG_LOG, "prepare", e); false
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
    (stream as? GenericStream)?.getStreamClient()?.setProtocol(
      if (c.protocol == StreamConfig.Protocol.RTSP_UDP) RtspProtocol.UDP else RtspProtocol.TCP
    )
    stream.getStreamClient().setOnlyVideo(!c.audio)
  }

  // ---------------------------------------------------------------- ConnectChecker

  override fun onConnectionStarted(url: String) {
    AppLog.i(TAG_LOG, "connectant a $url")
    main.post {
      state = if (retries > 0) State.RETRYING else State.CONNECTING
      bitrateAdapter?.reset()
      changed()
    }
  }

  override fun onConnectionSuccess() {
    AppLog.i(TAG_LOG, "CONNECTAT: en directe")
    main.post {
      disarmWatchdog()
      state = State.LIVE
      lastError = null
      retries = 0
      changed(getString(R.string.toast_connected))
    }
  }

  override fun onConnectionFailed(reason: String) {
    AppLog.w(TAG_LOG, "connexió fallida: $reason")
    main.post {
      if (!stream.isStreaming && state == State.IDLE) return@post
      lastError = reason
      if (active.direct) {
        // Servidor directe: no hi ha res a reintentar (p. ex. port ocupat o sense vídeo)
        AppLog.e(TAG_LOG, "servidor directe: $reason")
        stopLive()
        lastError = reason
        changed(getString(R.string.toast_failed_fmt, reason))
        return@post
      }
      armWatchdog()
      if (stream.getStreamClient().reTry(RETRY_DELAY_MS, reason, null)) {
        retries++
        state = State.RETRYING
        changed(getString(R.string.toast_retry_fmt, reason))
      } else {
        AppLog.e(TAG_LOG, "sense més reintents: $reason")
        stopLive()
        lastError = reason
        changed(getString(R.string.toast_failed_fmt, reason))
      }
    }
  }

  override fun onDisconnect() {
    AppLog.i(TAG_LOG, "desconnectat")
    main.post {
      // En un reinici (canvi de fps/resolució) ja s'ha tornat a connectar: no el marquem com aturat
      if (!stream.isStreaming && state != State.SERVING) state = State.IDLE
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
      State.SERVING -> getString(R.string.notif_direct_fmt, viewers)
      State.RETRYING -> getString(R.string.state_retrying_fmt, retries, RETRIES)
      State.RESTARTING -> getString(R.string.state_restarting)
      else -> getString(R.string.state_connecting)
    }
    val text = getString(
      R.string.notif_text_fmt, sentFps, active.fps, "${active.encodedWidth}×${active.encodedHeight}",
      Format.kbps((realBps / 1000).toInt()),
    )
    return NotificationCompat.Builder(this, CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_stat_live)
      .setContentTitle(title)
      .setContentText(text)
      .setSubText(if (active.direct) directUrl() ?: "" else active.url())
      .setOngoing(true)
      .setOnlyAlertOnce(true)
      .setCategory(NotificationCompat.CATEGORY_SERVICE)
      .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
      .setContentIntent(open)
      .addAction(0, getString(R.string.stop_live), stop)
      .build()
  }

  // ---------------------------------------------------------------- utilitats

  private fun describe(c: StreamConfig) =
    "${c.protocol} ${c.resolution.label} ${c.encodedWidth}x${c.encodedHeight} ${c.fps} fps ${c.videoKbps} kbit/s " +
      "${c.codec}/${c.profile} I=${c.keyframeSec}s àudio=${c.audio}${if (c.autoQuality) " AUTO" else ""}" +
      if (c.direct) " DIRECTE" else ""

  /** Per on surt el trànsit (per al registre: Wi-Fi o mòbil). */
  private fun networkDescription(): String = try {
    val cm = getSystemService(ConnectivityManager::class.java)
    val caps = cm.getNetworkCapabilities(cm.activeNetwork)
    when {
      caps == null -> "cap"
      caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "mòbil"
      caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
      caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
      else -> "altra"
    } + (cm.getLinkProperties(cm.activeNetwork)?.interfaceName?.let { " ($it)" } ?: "")
  } catch (e: Exception) {
    "?"
  }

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
    const val RETRIES = 10
    private const val TAG_LOG = "emissor"
    /** Si en aquest temps no s'arriba a "en directe", s'atura i es mostra el motiu. */
    private const val CONNECT_TIMEOUT_MS = 25_000L
    private const val CHECK_TIMEOUT_MS = 3000
    private const val AUTO_TICK_MS = 1000L
    private const val CHANNEL_ID = "streaming"
    private const val NOTIF_ID = 5
    private const val NOTIFY_EVERY_MS = 1000L
    private const val RETRY_DELAY_MS = 3000L
    private const val AUDIO_SAMPLE_RATE = 44100
    private const val AUDIO_BITRATE = 96 * 1000
    /** La taxa adaptativa no baixa d'aquí (kbit/s). */
    private const val MIN_ADAPTIVE_KBPS = 300
  }
}
