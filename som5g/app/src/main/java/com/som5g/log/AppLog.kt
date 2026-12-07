package com.som5g.log

import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Registre propi de l'app (els últims [MAX] missatges en memòria) + logcat amb l'etiqueta SOM5G.
 * Es mira des de la pantalla Registre, sense necessitat d'Android Studio.
 */
object AppLog {
  const val TAG = "SOM5G"
  private const val MAX = 600
  private val lines = ArrayDeque<String>()
  private val fmt = SimpleDateFormat("HH:mm:ss.SSS", Locale.ROOT)

  fun i(area: String, msg: String) = add('I', area, msg)
  fun w(area: String, msg: String) = add('W', area, msg)
  fun e(area: String, msg: String, t: Throwable? = null) =
    add('E', area, if (t == null) msg else "$msg: ${t.javaClass.simpleName}: ${t.message}")

  private fun add(level: Char, area: String, msg: String) {
    when (level) {
      'E' -> Log.e(TAG, "[$area] $msg")
      'W' -> Log.w(TAG, "[$area] $msg")
      else -> Log.i(TAG, "[$area] $msg")
    }
    val line = "${fmt.format(Date())} $level [$area] $msg"
    synchronized(lines) {
      lines.addLast(line)
      while (lines.size > MAX) lines.removeFirst()
    }
  }

  fun snapshot(): List<String> = synchronized(lines) { lines.toList() }

  fun clear() = synchronized(lines) { lines.clear() }
}
