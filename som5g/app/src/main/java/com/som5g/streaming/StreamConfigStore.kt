package com.som5g.streaming

import android.content.Context
import android.os.Build
import com.som5g.radio.CqiProfile
import com.som5g.radio.CqiProfiles

/** Desa i recupera l'última configuració d'emissió (SharedPreferences). */
class StreamConfigStore(context: Context) {

  private val prefs = context.getSharedPreferences("streaming", Context.MODE_PRIVATE)

  fun load(): StreamConfig {
    val d = StreamConfig(path = StreamConfig.defaultPathFor(Build.MODEL ?: ""))
    if (!prefs.contains("version")) {
      save(d)
      return d
    }
    if (prefs.getInt("version", 1) < VERSION) {
      // v0.1 tenia SRT amb 200 ms i imatge clau cada 1 s: es passa als valors nous i es manté
      // només el servidor i el camí (si era "cam1", el de Larix, es canvia pel propi del mòbil).
      val oldPath = prefs.getString("path", d.path) ?: d.path
      val migrated = d.copy(
        server = prefs.getString("server", d.server) ?: d.server,
        path = if (oldPath == "cam1") d.path else oldPath,
      ).let { if (it.validate().isEmpty()) it else d }
      save(migrated)
      return migrated
    }
    return StreamConfig(
      server = prefs.getString("server", d.server) ?: d.server,
      protocol = enumOr(prefs.getString("protocol", null), d.protocol),
      port = prefs.getInt("port", d.port),
      path = prefs.getString("path", d.path) ?: d.path,
      resolution = enumOr(prefs.getString("resolution", null), d.resolution),
      orientation = enumOr(prefs.getString("orientation", null), d.orientation),
      fps = prefs.getInt("fps", d.fps),
      videoKbps = prefs.getInt("videoKbps", d.videoKbps),
      keyframeSec = prefs.getInt("keyframeSec", d.keyframeSec),
      codec = enumOr(prefs.getString("codec", null), d.codec),
      profile = enumOr(prefs.getString("profile", null), d.profile),
      adaptiveBitrate = prefs.getBoolean("adaptiveBitrate", d.adaptiveBitrate),
      audio = prefs.getBoolean("audio", d.audio),
      srtLatencyMs = prefs.getInt("srtLatencyMs", d.srtLatencyMs),
      autoQuality = prefs.getBoolean("autoQuality", d.autoQuality),
      direct = prefs.getBoolean("direct", d.direct),
    ).let { if (it.validate().isEmpty()) it else d }
  }

  fun save(c: StreamConfig) {
    prefs.edit()
      .putInt("version", VERSION)
      .putString("server", c.server)
      .putString("protocol", c.protocol.name)
      .putInt("port", c.port)
      .putString("path", c.path)
      .putString("resolution", c.resolution.name)
      .putString("orientation", c.orientation.name)
      .putInt("fps", c.fps)
      .putInt("videoKbps", c.videoKbps)
      .putInt("keyframeSec", c.keyframeSec)
      .putString("codec", c.codec.name)
      .putString("profile", c.profile.name)
      .putBoolean("adaptiveBitrate", c.adaptiveBitrate)
      .putBoolean("audio", c.audio)
      .putInt("srtLatencyMs", c.srtLatencyMs)
      .putBoolean("autoQuality", c.autoQuality)
      .putBoolean("direct", c.direct)
      .apply()
  }

  /** Taula del mode automàtic (CQI 1-15). */
  fun loadCqiTable(): List<CqiProfile> = CqiProfiles.decode(prefs.getString("cqiTable", null))

  fun saveCqiTable(t: List<CqiProfile>) {
    prefs.edit().putString("cqiTable", CqiProfiles.encode(t)).apply()
  }

  private companion object {
    const val VERSION = 3
  }

  private inline fun <reified T : Enum<T>> enumOr(name: String?, def: T): T =
    name?.let { n -> enumValues<T>().firstOrNull { it.name == n } } ?: def
}
