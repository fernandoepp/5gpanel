package com.som5g.radio

/** Càlculs de ràdio sense Android (es poden provar). */
object RadioMath {

  /** Freqüència (MHz) d'un NR-ARFCN (3GPP 38.104, 5.4.2.1: ràster global). */
  fun nrArfcnToMhz(n: Int): Double? = when (n) {
    in 0..599_999 -> 0.005 * n
    in 600_000..2_016_666 -> 3000.0 + 0.015 * (n - 600_000)
    in 2_016_667..3_279_165 -> 24_250.08 + 0.06 * (n - 2_016_667)
    else -> null
  }

  /** Freqüència de baixada (MHz) d'un EARFCN de LTE (bandes més habituals a Europa). */
  fun earfcnToMhz(n: Int): Double? {
    // (banda, FDL_low, NOffs-DL, rang)
    val bands = listOf(
      Triple(1, 2110.0, 0 until 600), Triple(3, 1805.0, 1200 until 1950),
      Triple(7, 2620.0, 2750 until 3450), Triple(8, 925.0, 3450 until 3800),
      Triple(20, 791.0, 6150 until 6450), Triple(28, 758.0, 9210 until 9660),
      Triple(38, 2570.0, 37750 until 38250), Triple(40, 2300.0, 38650 until 39650),
      Triple(42, 3400.0, 41590 until 43590), Triple(43, 3600.0, 43590 until 45590),
    )
    for ((_, fLow, range) in bands) if (n in range) return fLow + 0.1 * (n - range.first)
    return null
  }

  /** ID del gNB a partir del NCI (36 bits) si se sap la llargada de l'ID (22-32 bits). */
  fun gnbId(nci: Long, gnbIdBits: Int): Long = nci shr (36 - gnbIdBits.coerceIn(22, 32))

  /** Text curt d'un valor de senyal amb unitats; "—" si no n'hi ha. */
  fun fmt(v: Int?, unit: String) = if (v == null) "—" else "$v $unit"
}
