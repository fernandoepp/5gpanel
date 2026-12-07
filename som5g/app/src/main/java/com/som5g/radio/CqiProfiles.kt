package com.som5g.radio

import com.som5g.streaming.StreamConfig

/**
 * Taula del mode automàtic: per a cada CQI (1-15) quina resolució, fps i taxa s'envien.
 * Kotlin pur (sense Android) per poder-la provar.
 */
data class CqiProfile(val resolution: StreamConfig.Resolution, val fps: Int, val kbps: Int) {
  fun isValid() = fps in StreamConfig.FPS_RANGE && kbps in StreamConfig.KBPS_RANGE
}

object CqiProfiles {

  /** Valors per defecte, pensats per a la pujada d'una cel·la de laboratori (TDD, 20-40 MHz). */
  val DEFAULTS: List<CqiProfile> = listOf(
    CqiProfile(StreamConfig.Resolution.SD240, 10, 300),    // 1
    CqiProfile(StreamConfig.Resolution.SD240, 15, 400),    // 2
    CqiProfile(StreamConfig.Resolution.SD360, 15, 600),    // 3
    CqiProfile(StreamConfig.Resolution.SD360, 20, 800),    // 4
    CqiProfile(StreamConfig.Resolution.SD480, 20, 1000),   // 5
    CqiProfile(StreamConfig.Resolution.SD480, 25, 1300),   // 6
    CqiProfile(StreamConfig.Resolution.SD480, 25, 1600),   // 7
    CqiProfile(StreamConfig.Resolution.HD720, 25, 2000),   // 8
    CqiProfile(StreamConfig.Resolution.HD720, 25, 2500),   // 9
    CqiProfile(StreamConfig.Resolution.HD720, 30, 3000),   // 10
    CqiProfile(StreamConfig.Resolution.HD720, 30, 3500),   // 11
    CqiProfile(StreamConfig.Resolution.HD720, 30, 4000),   // 12
    CqiProfile(StreamConfig.Resolution.HD1080, 30, 5000),  // 13
    CqiProfile(StreamConfig.Resolution.HD1080, 30, 6000),  // 14
    CqiProfile(StreamConfig.Resolution.HD1080, 30, 8000),  // 15
  )

  fun forCqi(table: List<CqiProfile>, cqi: Int): CqiProfile = table[cqi.coerceIn(1, 15) - 1]

  /** "720p,30,3000;..." — format per desar-la a SharedPreferences. */
  fun encode(table: List<CqiProfile>): String =
    table.joinToString(";") { "${it.resolution.name},${it.fps},${it.kbps}" }

  fun decode(s: String?): List<CqiProfile> {
    if (s.isNullOrBlank()) return DEFAULTS
    val rows = s.split(';').mapNotNull { row ->
      val p = row.split(',')
      if (p.size != 3) return@mapNotNull null
      val res = StreamConfig.Resolution.entries.firstOrNull { it.name == p[0] } ?: return@mapNotNull null
      val fps = p[1].toIntOrNull() ?: return@mapNotNull null
      val kbps = p[2].toIntOrNull() ?: return@mapNotNull null
      CqiProfile(res, fps, kbps).takeIf { it.isValid() }
    }
    return if (rows.size == 15) rows else DEFAULTS
  }
}
