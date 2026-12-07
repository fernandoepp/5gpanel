package com.som5g.log

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.widget.Button
import android.widget.CheckBox
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.som5g.R
import com.som5g.padForSystemBars
import kotlin.concurrent.thread

/**
 * Registre de l'app: el que ha fet l'emissor (connexions, errors, reintents, canvis del mode
 * automàtic) i, si es vol, el logcat d'aquest procés (inclou els missatges de la llibreria
 * d'emissió). Es pot copiar o compartir per enviar-lo.
 */
class LogActivity : AppCompatActivity() {

  private lateinit var txt: TextView
  private lateinit var scroll: ScrollView
  private lateinit var cbLogcat: CheckBox
  private val main = Handler(Looper.getMainLooper())
  private var lastText = ""
  private var running = false

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_log)
    findViewById<android.view.View>(R.id.root).padForSystemBars()
    txt = findViewById(R.id.txt_log)
    scroll = findViewById(R.id.scroll_log)
    cbLogcat = findViewById(R.id.cb_logcat)
    cbLogcat.setOnCheckedChangeListener { _, _ -> refresh() }
    findViewById<Button>(R.id.btn_log_copy).setOnClickListener {
      getSystemService(ClipboardManager::class.java)
        .setPrimaryClip(ClipData.newPlainText("SOM5G log", lastText))
      Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show()
    }
    findViewById<Button>(R.id.btn_log_share).setOnClickListener {
      startActivity(Intent.createChooser(
        Intent(Intent.ACTION_SEND).setType("text/plain")
          .putExtra(Intent.EXTRA_SUBJECT, "SOM5G log")
          .putExtra(Intent.EXTRA_TEXT, lastText.takeLast(90_000)),
        getString(R.string.log_share),
      ))
    }
    findViewById<Button>(R.id.btn_log_clear).setOnClickListener { AppLog.clear(); refresh() }
  }

  override fun onResume() {
    super.onResume()
    running = true
    tick()
  }

  override fun onPause() {
    running = false
    main.removeCallbacksAndMessages(null)
    super.onPause()
  }

  private fun tick() {
    refresh()
    main.postDelayed({ if (running) tick() }, 2000)
  }

  private fun refresh() {
    val withLogcat = cbLogcat.isChecked
    thread(name = "som5g-log") {
      val sb = StringBuilder()
      AppLog.snapshot().forEach { sb.append(it).append('\n') }
      if (withLogcat) {
        sb.append("\n----- logcat (").append(Process.myPid()).append(") -----\n")
        sb.append(readLogcat())
      }
      val text = sb.toString()
      main.post {
        if (text == lastText) return@post
        val atBottom = scroll.getChildAt(0).bottom <= scroll.height + scroll.scrollY + 40
        lastText = text
        txt.text = text.ifEmpty { getString(R.string.log_empty) }
        if (atBottom) scroll.post { scroll.fullScroll(ScrollView.FOCUS_DOWN) }
      }
    }
  }

  /** Una app pot llegir el seu propi logcat sense cap permís. */
  private fun readLogcat(): String = try {
    val p = ProcessBuilder("logcat", "-d", "-v", "time", "-t", "500", "--pid=${Process.myPid()}")
      .redirectErrorStream(true).start()
    val out = p.inputStream.bufferedReader().readText()
    p.waitFor()
    out
  } catch (e: Exception) {
    "logcat: ${e.message}\n"
  }
}
