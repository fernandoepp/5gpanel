package com.som5g.streaming

import android.content.Context

/** Desa i recupera l'última configuració d'emissió (SharedPreferences). */
class StreamConfigStore(context: Context) {

  private val prefs = context.getSharedPreferences("streaming", Context.MODE_PRIVATE)

  fun load(): StreamConfig {
    val d = StreamConfig()
    return StreamConfig(
      server = prefs.getString("server", d.server) ?: d.server,
      protocol = enumOr(prefs.getString("protocol", null), d.protocol),
      port = prefs.getInt("port", d.port),
      path = prefs.getString("path", d.path) ?: d.path,
      resolution = enumOr(prefs.getString("resolution", null), d.resolution),
      fps = prefs.getInt("fps", d.fps),
      videoKbps = prefs.getInt("videoKbps", d.videoKbps),
      keyframeSec = prefs.getInt("keyframeSec", d.keyframeSec),
      codec = enumOr(prefs.getString("codec", null), d.codec),
      audio = prefs.getBoolean("audio", d.audio),
      srtLatencyMs = prefs.getInt("srtLatencyMs", d.srtLatencyMs),
    ).let { if (it.validate().isEmpty()) it else d }
  }

  fun save(c: StreamConfig) {
    prefs.edit()
      .putString("server", c.server)
      .putString("protocol", c.protocol.name)
      .putInt("port", c.port)
      .putString("path", c.path)
      .putString("resolution", c.resolution.name)
      .putInt("fps", c.fps)
      .putInt("videoKbps", c.videoKbps)
      .putInt("keyframeSec", c.keyframeSec)
      .putString("codec", c.codec.name)
      .putBoolean("audio", c.audio)
      .putInt("srtLatencyMs", c.srtLatencyMs)
      .apply()
  }

  private inline fun <reified T : Enum<T>> enumOr(name: String?, def: T): T =
    name?.let { n -> enumValues<T>().firstOrNull { it.name == n } } ?: def
}
