package com.som5g.radio

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.telephony.CellSignalStrengthLte
import android.telephony.CellSignalStrengthNr
import android.telephony.TelephonyManager

/**
 * Llegeix el senyal mòbil que dona Android (sense permisos: getSignalStrength no en necessita).
 * Valors null = el mòdem no els publica.
 */
class SignalMonitor(context: Context) {

  data class Nr(
    val ssRsrp: Int?, val ssRsrq: Int?, val ssSinr: Int?,
    val csiRsrp: Int?, val csiRsrq: Int?, val csiSinr: Int?,
    val cqiReport: List<Int>, val cqiTable: Int?, val level: Int,
  )

  data class Lte(val rsrp: Int?, val rsrq: Int?, val rssnr: Int?, val rssi: Int?, val cqi: Int?, val ta: Int?, val level: Int)

  data class Snapshot(val nr: Nr?, val lte: Lte?, val cqi: CqiReading) {
    val hasSignal get() = nr != null || lte != null
  }

  private val tm = context.getSystemService(TelephonyManager::class.java)

  @SuppressLint("MissingPermission")
  fun read(): Snapshot {
    if (Build.VERSION.SDK_INT < 29) return Snapshot(null, null, CqiReading(null, CqiSource.NONE))
    val list = try {
      tm?.signalStrength?.cellSignalStrengths.orEmpty()
    } catch (e: SecurityException) {
      emptyList()
    }
    val nr = list.filterIsInstance<CellSignalStrengthNr>().firstOrNull()?.let { s ->
      Nr(
        ssRsrp = ok(s.ssRsrp), ssRsrq = ok(s.ssRsrq), ssSinr = ok(s.ssSinr),
        csiRsrp = ok(s.csiRsrp), csiRsrq = ok(s.csiRsrq), csiSinr = ok(s.csiSinr),
        cqiReport = if (Build.VERSION.SDK_INT >= 33) s.csiCqiReport.orEmpty() else emptyList(),
        cqiTable = if (Build.VERSION.SDK_INT >= 33) ok(s.csiCqiTableIndex) else null,
        level = s.level,
      )
    }
    val lte = list.filterIsInstance<CellSignalStrengthLte>().firstOrNull()?.let { s ->
      Lte(ok(s.rsrp), ok(s.rsrq), ok(s.rssnr), ok(s.rssi), ok(s.cqi), ok(s.timingAdvance), s.level)
    }
    val cqi = when {
      nr != null -> CqiEstimator.read(nr.cqiReport, (nr.ssSinr ?: nr.csiSinr)?.toDouble(), nr.ssRsrp ?: nr.csiRsrp)
      // A LTE l'RSSNR ve en dB (alguns mòdems en dècimes; es descarten valors absurds)
      lte != null -> CqiEstimator.read(listOfNotNull(lte.cqi), lte.rssnr?.toDouble(), lte.rsrp)
      else -> CqiReading(null, CqiSource.NONE)
    }
    return Snapshot(nr, lte, cqi)
  }

  companion object {
    /** CellInfo.UNAVAILABLE i valors fora de rang -> null. */
    fun ok(v: Int): Int? = if (v == Int.MAX_VALUE || v == Int.MIN_VALUE) null else v
  }
}
