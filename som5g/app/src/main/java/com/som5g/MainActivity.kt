package com.som5g

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.som5g.log.LogActivity
import com.som5g.netinfo.NetInfoActivity
import com.som5g.streaming.StreamService
import com.som5g.tools.NetToolsActivity
import com.som5g.streaming.StreamingActivity
import com.som5g.viewer.StreamListActivity

/** Menú principal de SOM5G: una targeta per eina. */
class MainActivity : AppCompatActivity() {

  private lateinit var txtLive: TextView

  /** Només per saber si s'està emetent en segon pla (no crea el servei si no existeix). */
  private val probe = object : ServiceConnection {
    override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
      val live = (binder as StreamService.LocalBinder).service.isStreaming
      txtLive.visibility = if (live) View.VISIBLE else View.GONE
    }

    override fun onServiceDisconnected(name: ComponentName?) {
      txtLive.visibility = View.GONE
    }
  }
  private var probing = false

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)
    findViewById<View>(R.id.root).padForSystemBars()
    txtLive = findViewById(R.id.txt_streaming_live)

    findViewById<View>(R.id.card_streaming).setOnClickListener {
      startActivity(Intent(this, StreamingActivity::class.java))
    }
    findViewById<View>(R.id.card_viewer).setOnClickListener {
      startActivity(Intent(this, StreamListActivity::class.java))
    }
    findViewById<View>(R.id.card_netinfo).setOnClickListener {
      startActivity(Intent(this, NetInfoActivity::class.java))
    }
    findViewById<View>(R.id.card_nettools).setOnClickListener {
      startActivity(Intent(this, NetToolsActivity::class.java))
    }
    findViewById<View>(R.id.card_log).setOnClickListener {
      startActivity(Intent(this, LogActivity::class.java))
    }

    val version = packageManager.getPackageInfo(packageName, 0).versionName ?: "?"
    findViewById<TextView>(R.id.txt_version).text = getString(R.string.version_fmt, version)
  }

  override fun onStart() {
    super.onStart()
    txtLive.visibility = View.GONE
    probing = bindService(Intent(this, StreamService::class.java), probe, 0)
  }

  override fun onStop() {
    if (probing) unbindService(probe)
    probing = false
    super.onStop()
  }
}
