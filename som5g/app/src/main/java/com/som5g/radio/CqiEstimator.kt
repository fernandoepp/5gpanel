package com.som5g.radio

/**
 * D'on surt el CQI. Android només dona el CQI real (informe CSI) si el mòdem el publica; si no,
 * s'estima a partir de la SINR o, com a últim recurs, de la RSRP.
 */
enum class CqiSource { REPORTED, SINR, RSRP, NONE }

data class CqiReading(val cqi: Int?, val source: CqiSource)

object CqiEstimator {

  /**
   * SINR mínima (dB) per a cada CQI 1..15 amb la taula 1 de CQI (3GPP 38.214, 5.2.2.1-2) i un 10 %
   * d'errors de bloc. Valors aproximats de simulació AWGN: serveixen per orientar, no són exactes.
   */
  private val SINR_THRESHOLDS = doubleArrayOf(
    -6.7, -4.7, -2.3, 0.2, 2.4, 4.3, 5.9, 8.1, 10.3, 11.7, 14.1, 16.3, 18.7, 21.0, 22.7,
  )

  fun fromSinr(sinrDb: Double): Int {
    var cqi = 1
    for (i in SINR_THRESHOLDS.indices) if (sinrDb >= SINR_THRESHOLDS[i]) cqi = i + 1
    return cqi
  }

  /** Molt aproximat: -120 dBm -> 1, -80 dBm -> 15 (lineal). Només si no hi ha res més. */
  fun fromRsrp(rsrpDbm: Int): Int = (1 + ((rsrpDbm + 120) * 14.0 / 40.0)).toInt().coerceIn(1, 15)

  /**
   * @param reported CQI dels informes CSI (pot ser buit o fora de rang)
   * @param sinrDb SS-SINR (o SINR CSI) en dB, null si no n'hi ha
   * @param rsrpDbm SS-RSRP en dBm, null si no n'hi ha
   */
  fun read(reported: List<Int>?, sinrDb: Double?, rsrpDbm: Int?): CqiReading {
    val r = reported?.filter { it in 1..15 }
    if (!r.isNullOrEmpty()) return CqiReading(r.max(), CqiSource.REPORTED)
    if (sinrDb != null && sinrDb > -30 && sinrDb < 50) return CqiReading(fromSinr(sinrDb), CqiSource.SINR)
    if (rsrpDbm != null && rsrpDbm in -156..-31) return CqiReading(fromRsrp(rsrpDbm), CqiSource.RSRP)
    return CqiReading(null, CqiSource.NONE)
  }
}
