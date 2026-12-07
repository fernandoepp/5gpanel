package com.som5g.viewer

import android.os.Bundle
import android.view.View
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import com.som5g.tools.PingParser
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.rtsp.RtspMediaSource
import androidx.media3.ui.PlayerView
import com.som5g.R
import com.som5g.padForSystemBars
import java.util.Locale

/**
 * Mira una càmera del servidor de vídeo del core per RTSP sobre TCP (passa pel NAT de l'UPF),
 * amb memòria intermèdia curta per tenir poc retard. Si la càmera es talla, torna a provar.
 */
@OptIn(UnstableApi::class)
class PlayerActivity : AppCompatActivity() {

  private var player: ExoPlayer? = null
  private lateinit var playerView: PlayerView
  private lateinit var txtInfo: TextView
  private val main = Handler(Looper.getMainLooper())
  private lateinit var url: String
  private lateinit var path: String
  private var status = ""
  private lateinit var host: String
  private var direct = false
  private var rtt: String = "…"
  private lateinit var txtClock: TextView
  @Volatile private var pinging = false
  private val clockTick = object : Runnable {
    override fun run() {
      val ms = System.currentTimeMillis() % 100_000
      txtClock.text = String.format(Locale.US, "%02d.%03d", ms / 1000, ms % 1000)
      if (txtClock.visibility == View.VISIBLE) txtClock.postOnAnimation(this)
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_player)
    findViewById<View>(R.id.overlay_root).padForSystemBars()
    host = intent.getStringExtra(EXTRA_HOST) ?: run { finish(); return }
    direct = intent.getBooleanExtra(EXTRA_DIRECT, false)
    path = intent.getStringExtra(EXTRA_PATH) ?: run { finish(); return }
    url = "rtsp://${if (host.contains(':')) "[$host]" else host}:8554/$path"
    title = path
    playerView = findViewById(R.id.player_view)
    txtInfo = findViewById(R.id.txt_player_info)
    txtClock = findViewById(R.id.txt_clock)
    findViewById<Button>(R.id.btn_clock).setOnClickListener {
      if (txtClock.visibility == View.VISIBLE) {
        txtClock.visibility = View.GONE
      } else {
        txtClock.visibility = View.VISIBLE
        txtClock.postOnAnimation(clockTick)
      }
    }
  }

  override fun onStart() {
    super.onStart()
    startPlayer()
    startPing()
  }

  /** RTT de xarxa fins a l'origen del vídeo (servidor del core o l'altre mòbil), cada 2 s. */
  private fun startPing() {
    pinging = true
    thread(name = "som5g-rtt") {
      while (pinging) {
        val r = try {
          val p = ProcessBuilder("ping", "-c", "1", "-W", "2", host).redirectErrorStream(true).start()
          val out = p.inputStream.bufferedReader().readText()
          p.waitFor(4, TimeUnit.SECONDS)
          out.lineSequence().mapNotNull { PingParser.reply(it) }.firstOrNull()
        } catch (e: Exception) {
          null
        }
        main.post {
          rtt = r?.let { String.format(Locale.US, "%.0f ms", it.rttMs) } ?: "—"
          refreshInfo()
        }
        try { Thread.sleep(2000) } catch (e: InterruptedException) { break }
      }
    }
  }

  override fun onStop() {
    pinging = false
    main.removeCallbacksAndMessages(null)
    player?.release()
    player = null
    super.onStop()
  }

  private fun startPlayer() {
    val loadControl = DefaultLoadControl.Builder()
      .setBufferDurationsMs(MIN_BUFFER_MS, MAX_BUFFER_MS, PLAY_BUFFER_MS, REBUFFER_MS)
      .build()
    val p = ExoPlayer.Builder(this).setLoadControl(loadControl).build()
    player = p
    playerView.player = p
    val source = RtspMediaSource.Factory()
      .setForceUseRtpTcp(true)
      .setTimeoutMs(5000)
      .createMediaSource(MediaItem.fromUri(url))
    p.setMediaSource(source)
    p.addListener(object : Player.Listener {
      override fun onPlaybackStateChanged(playbackState: Int) {
        status = when (playbackState) {
          Player.STATE_BUFFERING -> getString(R.string.player_buffering)
          Player.STATE_READY -> getString(R.string.state_live)
          Player.STATE_ENDED -> getString(R.string.player_ended)
          else -> ""
        }
        refreshInfo()
        if (playbackState == Player.STATE_ENDED) retry()
      }

      override fun onVideoSizeChanged(videoSize: VideoSize) = refreshInfo()

      override fun onPlayerError(error: PlaybackException) {
        status = getString(R.string.player_error_fmt, error.errorCodeName)
        refreshInfo()
        retry()
      }
    })
    p.playWhenReady = true
    p.prepare()
    status = getString(R.string.state_connecting)
    refreshInfo()
  }

  private fun retry() {
    main.removeCallbacksAndMessages(null)
    main.postDelayed({
      player?.release()
      player = null
      startPlayer()
    }, RETRY_MS)
  }

  private fun refreshInfo() {
    val p = player
    val f = p?.videoFormat
    val size = p?.videoSize?.takeIf { it.width > 0 }?.let { "${it.width}×${it.height}" } ?: "—"
    val fps = f?.frameRate?.takeIf { it > 0 }?.let { String.format(Locale.US, "%.0f fps", it) } ?: ""
    val codec = f?.sampleMimeType?.substringAfter('/')?.uppercase() ?: ""
    val route = getString(if (direct) R.string.player_route_direct else R.string.player_route_core)
    txtInfo.text = listOf(path, status, size, fps, codec).filter { it.isNotBlank() }.joinToString("  ·  ") +
      "\n" + getString(R.string.player_rtt_fmt, route, rtt) + "\n" + url
  }

  companion object {
    const val EXTRA_HOST = "host"
    const val EXTRA_PATH = "path"
    const val EXTRA_DIRECT = "direct"
    private const val MIN_BUFFER_MS = 500
    private const val MAX_BUFFER_MS = 2000
    private const val PLAY_BUFFER_MS = 250
    private const val REBUFFER_MS = 500
    private const val RETRY_MS = 3000L
  }
}
