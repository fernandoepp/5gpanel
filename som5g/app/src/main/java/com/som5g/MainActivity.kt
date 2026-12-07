package com.som5g

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.som5g.streaming.StreamingActivity

/** Menú d'eines de SOM5G. De moment només hi ha el streaming de vídeo. */
class MainActivity : AppCompatActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)

    findViewById<Button>(R.id.btn_tool_streaming).setOnClickListener {
      startActivity(Intent(this, StreamingActivity::class.java))
    }

    val version = packageManager.getPackageInfo(packageName, 0).versionName ?: "?"
    findViewById<TextView>(R.id.txt_version).text = getString(R.string.version_fmt, version)
  }
}
