package com.som5g.viewer

import android.os.Bundle
import android.view.View
import android.os.Handler
import android.os.Looper
import android.widget.TextView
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

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_player)
    findViewById<View>(R.id.overlay_root).padForSystemBars()
    val host = intent.getStringExtra(EXTRA_HOST) ?: run { finish(); return }
    path = intent.getStringExtra(EXTRA_PATH) ?: run { finish(); return }
    url = "rtsp://${if (host.contains(':')) "[$host]" else host}:8554/$path"
    title = path
    playerView = findViewById(R.id.player_view)
    txtInfo = findViewById(R.id.txt_player_info)
  }

  override fun onStart() {
    super.onStart()
    startPlayer()
  }

  override fun onStop() {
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
    txtInfo.text = listOf(path, status, size, fps, codec, url).filter { it.isNotBlank() }.joinToString("  ·  ")
  }

  companion object {
    const val EXTRA_HOST = "host"
    const val EXTRA_PATH = "path"
    private const val MIN_BUFFER_MS = 500
    private const val MAX_BUFFER_MS = 2000
    private const val PLAY_BUFFER_MS = 250
    private const val REBUFFER_MS = 500
    private const val RETRY_MS = 3000L
  }
}
