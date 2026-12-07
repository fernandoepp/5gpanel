package com.som5g.radio

/**
 * Decideix el perfil (resolució, fps, taxa) del mode automàtic a partir de les lectures de CQI.
 *
 * - Fa servir la mediana dels últims [windowMs] ms per no reaccionar a un sol valor dolent.
 * - La taxa es canvia de seguida (no talla el vídeo).
 * - Resolució i fps només canvien si el perfil nou s'aguanta [stableMs] ms i han passat
 *   [minRestartGapMs] ms des de l'últim canvi: cada canvi reinicia el codificador (tall d'1-2 s).
 * - Si el CQI baixa molt (3 escalons o més), es redueix sense esperar tant (la ràdio no aguantaria).
 *
 * Kotlin pur: el temps es passa com a paràmetre (ms) per poder-lo provar.
 */
class AutoQualityController(
  private var table: List<CqiProfile>,
  private val windowMs: Long = 3000,
  private val stableMs: Long = 8000,
  private val fastDropMs: Long = 2000,
  private val minRestartGapMs: Long = 15000,
) {
  data class Decision(val profile: CqiProfile, val cqi: Int?, val restartNeeded: Boolean)

  private val samples = ArrayDeque<Pair<Long, Int>>()
  private var current: CqiProfile? = null
  private var currentCqi: Int? = null
  private var candidateCqi: Int? = null
  private var candidateSince = 0L
  private var lastRestart = Long.MIN_VALUE / 2

  fun setTable(t: List<CqiProfile>) {
    table = t
    current = null
  }

  /** Mediana dels últims ms. */
  fun smoothedCqi(): Int? {
    if (samples.isEmpty()) return null
    val v = samples.map { it.second }.sorted()
    return v[v.size / 2]
  }

  /**
   * @param cqi lectura actual (null si no n'hi ha: es manté el perfil)
   * @return la decisió, o null si encara no hi ha cap lectura
   */
  fun update(nowMs: Long, cqi: Int?): Decision? {
    if (cqi != null) samples.addLast(nowMs to cqi.coerceIn(1, 15))
    while (samples.isNotEmpty() && nowMs - samples.first().first > windowMs) samples.removeFirst()
    val s = smoothedCqi() ?: return current?.let { Decision(it, currentCqi, false) }
    val target = CqiProfiles.forCqi(table, s)
    val cur = current
    if (cur == null) {
      current = target; currentCqi = s; lastRestart = nowMs
      return Decision(target, s, true)
    }
    val needsRestart = target.resolution != cur.resolution || target.fps != cur.fps
    if (!needsRestart) {
      // Mateixa resolució i fps: la taxa segueix el CQI de seguida
      current = target; currentCqi = s; candidateCqi = null
      return Decision(target, s, false)
    }
    if (candidateCqi == null || kotlin.math.abs(candidateCqi!! - s) > 1) {
      candidateCqi = s; candidateSince = nowMs
    }
    val held = nowMs - candidateSince
    val bigDrop = (currentCqi ?: s) - s >= 3
    val ready = if (bigDrop) held >= fastDropMs else held >= stableMs && nowMs - lastRestart >= minRestartGapMs
    if (ready) {
      current = target; currentCqi = s; candidateCqi = null; lastRestart = nowMs
      return Decision(target, s, true)
    }
    // Mentrestant, si la taxa nova és més baixa, s'aplica ja (sense canviar resolució ni fps)
    val interim = if (target.kbps < cur.kbps) cur.copy(kbps = target.kbps) else cur
    current = interim
    return Decision(interim, s, false)
  }
}
