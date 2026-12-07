package com.som5g.netinfo

import android.Manifest
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.telephony.CellIdentityLte
import android.telephony.CellIdentityNr
import android.telephony.CellInfo
import android.telephony.CellInfoLte
import android.telephony.CellInfoNr
import android.telephony.CellSignalStrengthLte
import android.telephony.CellSignalStrengthNr
import android.telephony.TelephonyCallback
import android.telephony.TelephonyDisplayInfo
import android.telephony.TelephonyManager
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.som5g.R
import com.som5g.padForSystemBars
import com.som5g.radio.CqiSource
import com.som5g.radio.RadioMath
import com.som5g.radio.SignalMonitor

/**
 * Informació de la xarxa mòbil: operador, tecnologia (5G SA/NSA, LTE), cel·la servidora i
 * veïnes, senyal (RSRP, RSRQ, SINR, CQI) i dades IP (adreça que dona el core, passarel·la, DNS,
 * MTU). S'actualitza cada 2 s.
 */
class NetInfoActivity : AppCompatActivity() {

  private lateinit var tm: TelephonyManager
  private lateinit var monitor: SignalMonitor
  private lateinit var txtCqi: TextView
  private lateinit var txtCqiSrc: TextView
  private lateinit var txtTech: TextView
  private lateinit var boxOperator: TextView
  private lateinit var boxCell: TextView
  private lateinit var boxSignal: TextView
  private lateinit var boxNeigh: TextView
  private lateinit var boxIp: TextView
  private lateinit var txtPerm: TextView
  private val main = Handler(Looper.getMainLooper())
  private var running = false
  private var displayOverride: Int? = null
  private var displayCallback: Any? = null
  private var cells: List<CellInfo> = emptyList()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_net_info)
    findViewById<View>(R.id.root).padForSystemBars()
    tm = getSystemService(TelephonyManager::class.java)
    monitor = SignalMonitor(this)
    txtCqi = findViewById(R.id.txt_ni_cqi)
    txtCqiSrc = findViewById(R.id.txt_ni_cqi_src)
    txtTech = findViewById(R.id.txt_ni_tech)
    txtPerm = findViewById(R.id.txt_ni_perm)
    val content = findViewById<LinearLayout>(R.id.ni_content)
    boxOperator = section(content, R.string.ni_operator)
    boxCell = section(content, R.string.ni_cell)
    boxSignal = section(content, R.string.ni_signal)
    boxNeigh = section(content, R.string.ni_neighbours)
    boxIp = section(content, R.string.ni_ip)
    findViewById<Button>(R.id.btn_ni_copy).setOnClickListener {
      getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("SOM5G", allText()))
      Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show()
    }
    txtPerm.setOnClickListener { askPermissions() }
    if (missingPermissions().isNotEmpty()) askPermissions()
  }

  private fun section(parent: LinearLayout, title: Int): TextView {
    parent.addView(TextView(this, null, 0, R.style.SectionTitle).apply { setText(title) })
    val box = TextView(this, null, 0, R.style.MonoBox)
    parent.addView(box, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
    return box
  }

  override fun onResume() {
    super.onResume()
    running = true
    registerDisplayInfo()
    tick()
  }

  override fun onPause() {
    running = false
    main.removeCallbacksAndMessages(null)
    unregisterDisplayInfo()
    super.onPause()
  }

  override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    unregisterDisplayInfo()
    registerDisplayInfo()
    refresh()
  }

  // ---------------------------------------------------------------- permisos

  private fun missingPermissions() = PERMS.filter {
    ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
  }

  private fun askPermissions() {
    val m = missingPermissions()
    if (m.isNotEmpty()) ActivityCompat.requestPermissions(this, m.toTypedArray(), 7)
  }

  private fun has(p: String) = ContextCompat.checkSelfPermission(this, p) == PackageManager.PERMISSION_GRANTED

  // ---------------------------------------------------------------- 5G NSA / 5G+ (TelephonyDisplayInfo)

  private fun registerDisplayInfo() {
    if (Build.VERSION.SDK_INT < 31 || displayCallback != null) return
    try {
      val cb = DisplayCb()
      tm.registerTelephonyCallback(mainExecutor, cb)
      displayCallback = cb
    } catch (e: SecurityException) {
      displayCallback = null
    }
  }

  private fun unregisterDisplayInfo() {
    if (Build.VERSION.SDK_INT >= 31) (displayCallback as? TelephonyCallback)?.let {
      try { tm.unregisterTelephonyCallback(it) } catch (e: Exception) { /* res */ }
    }
    displayCallback = null
  }

  @RequiresApi(31)
  private inner class DisplayCb : TelephonyCallback(), TelephonyCallback.DisplayInfoListener {
    override fun onDisplayInfoChanged(info: TelephonyDisplayInfo) {
      displayOverride = info.overrideNetworkType
      refresh()
    }
  }

  // ---------------------------------------------------------------- refresc

  private fun tick() {
    requestCells()
    refresh()
    main.postDelayed({ if (running) tick() }, 2000)
  }

  @SuppressLint("MissingPermission")
  private fun requestCells() {
    if (!has(Manifest.permission.ACCESS_FINE_LOCATION)) { cells = emptyList(); return }
    try {
      if (Build.VERSION.SDK_INT >= 29) {
        tm.requestCellInfoUpdate(mainExecutor, object : TelephonyManager.CellInfoCallback() {
          override fun onCellInfo(cellInfo: MutableList<CellInfo>) {
            cells = cellInfo
            if (running) refresh()
          }
        })
      } else {
        cells = tm.allCellInfo.orEmpty()
      }
    } catch (e: SecurityException) {
      cells = emptyList()
    }
  }

  private fun refresh() {
    val missing = missingPermissions()
    txtPerm.visibility = if (missing.isEmpty()) View.GONE else View.VISIBLE

    val snap = monitor.read()
    val cqi = snap.cqi
    txtCqi.text = cqi.cqi?.toString() ?: "—"
    txtCqi.setTextColor(cqiColor(cqi.cqi))
    txtCqiSrc.text = getString(R.string.ni_cqi_fmt, getString(when (cqi.source) {
      CqiSource.REPORTED -> R.string.cqi_src_reported
      CqiSource.SINR -> R.string.cqi_src_sinr
      CqiSource.RSRP -> R.string.cqi_src_rsrp
      CqiSource.NONE -> R.string.cqi_src_none
    }))
    txtTech.text = techText()

    boxOperator.text = operatorText()
    val serving = cells.filter { it.isRegistered }
    boxCell.text = if (serving.isEmpty()) getString(
      if (has(Manifest.permission.ACCESS_FINE_LOCATION)) R.string.ni_no_cell else R.string.ni_need_location
    ) else serving.joinToString("\n\n") { cellText(it) }
    boxSignal.text = signalText(snap)
    val neigh = cells.filter { !it.isRegistered }
    boxNeigh.text = if (neigh.isEmpty()) getString(R.string.ni_none) else neigh.take(12).joinToString("\n") { neighText(it) }
    boxIp.text = ipText()
  }

  private fun allText() = listOf(
    txtTech.text, "CQI ${txtCqi.text} (${txtCqiSrc.text})",
    "== ${getString(R.string.ni_operator)}", boxOperator.text,
    "== ${getString(R.string.ni_cell)}", boxCell.text,
    "== ${getString(R.string.ni_signal)}", boxSignal.text,
    "== ${getString(R.string.ni_neighbours)}", boxNeigh.text,
    "== ${getString(R.string.ni_ip)}", boxIp.text,
  ).joinToString("\n")

  // ---------------------------------------------------------------- textos

  @SuppressLint("MissingPermission")
  private fun dataNetworkType(): Int? = try {
    if (has(Manifest.permission.READ_PHONE_STATE)) tm.dataNetworkType else null
  } catch (e: SecurityException) {
    null
  }

  private fun techText(): String {
    val t = dataNetworkType()
    val base = when (t) {
      null -> getString(R.string.ni_tech_unknown)
      TelephonyManager.NETWORK_TYPE_NR -> "5G SA (NR)"
      TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
      TelephonyManager.NETWORK_TYPE_UNKNOWN -> getString(R.string.ni_no_data)
      else -> netTypeName(t)
    }
    val extra = when (displayOverride) {
      TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_NR_NSA -> " + 5G NSA"
      TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_NR_ADVANCED -> " + 5G+"
      TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_LTE_CA -> " (LTE CA)"
      TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_LTE_ADVANCED_PRO -> " (LTE A Pro)"
      else -> ""
    }
    return base + extra
  }

  private fun netTypeName(t: Int) = when (t) {
    TelephonyManager.NETWORK_TYPE_HSPAP, TelephonyManager.NETWORK_TYPE_HSPA,
    TelephonyManager.NETWORK_TYPE_HSDPA, TelephonyManager.NETWORK_TYPE_HSUPA,
    TelephonyManager.NETWORK_TYPE_UMTS -> "3G"
    TelephonyManager.NETWORK_TYPE_EDGE, TelephonyManager.NETWORK_TYPE_GPRS -> "2G"
    TelephonyManager.NETWORK_TYPE_IWLAN -> "Wi-Fi (IWLAN)"
    else -> "tipo $t"
  }

  @SuppressLint("MissingPermission")
  private fun operatorText(): String = buildString {
    kv(getString(R.string.ni_network_name), tm.networkOperatorName.ifBlank { "—" })
    val plmn = tm.networkOperator.orEmpty()
    kv("PLMN (MCC-MNC)", if (plmn.length >= 5) "${plmn.take(3)}-${plmn.drop(3)}" else "—")
    kv(getString(R.string.ni_sim), "${tm.simOperatorName.ifBlank { "—" }} (${tm.simOperator.ifBlank { "—" }})")
    kv("Roaming", if (tm.isNetworkRoaming) getString(R.string.yes) else getString(R.string.no))
    kv(getString(R.string.ni_data_state), when (tm.dataState) {
      TelephonyManager.DATA_CONNECTED -> getString(R.string.ni_connected)
      TelephonyManager.DATA_CONNECTING -> getString(R.string.state_connecting)
      TelephonyManager.DATA_SUSPENDED -> getString(R.string.ni_suspended)
      else -> getString(R.string.ni_disconnected)
    })
  }.trimEnd()

  private fun cellText(c: CellInfo): String = buildString {
    if (Build.VERSION.SDK_INT >= 29 && c is CellInfoNr) {
      val id = c.cellIdentity as CellIdentityNr
      val s = c.cellSignalStrength as CellSignalStrengthNr
      append("5G NR\n")
      kv("PLMN", "${id.mccString ?: "—"}-${id.mncString ?: "—"}")
      kv("NCI", if (id.nci == Long.MAX_VALUE) "—" else "${id.nci} (0x${id.nci.toString(16)})")
      kv("PCI", SignalMonitor.ok(id.pci)?.toString() ?: "—")
      kv("TAC", SignalMonitor.ok(id.tac)?.toString() ?: "—")
      val arfcn = SignalMonitor.ok(id.nrarfcn)
      kv("NR-ARFCN", arfcn?.let { a -> "$a (${RadioMath.nrArfcnToMhz(a)?.let { "%.2f MHz".format(it) } ?: "?"})" } ?: "—")
      if (Build.VERSION.SDK_INT >= 30) kv(getString(R.string.ni_bands), id.bands.joinToString { "n$it" }.ifEmpty { "—" })
      kv("SS-RSRP", RadioMath.fmt(SignalMonitor.ok(s.ssRsrp), "dBm"))
    } else if (c is CellInfoLte) {
      val id = c.cellIdentity
      append("4G LTE\n")
      if (Build.VERSION.SDK_INT >= 28) kv("PLMN", "${id.mccString ?: "—"}-${id.mncString ?: "—"}")
      val ci = SignalMonitor.ok(id.ci)
      kv("ECI", ci?.let { "$it (eNB ${it shr 8}, ${getString(R.string.ni_cell_short)} ${it and 255})" } ?: "—")
      kv("PCI", SignalMonitor.ok(id.pci)?.toString() ?: "—")
      kv("TAC", SignalMonitor.ok(id.tac)?.toString() ?: "—")
      val e = SignalMonitor.ok(id.earfcn)
      kv("EARFCN", e?.let { a -> "$a (${RadioMath.earfcnToMhz(a)?.let { "%.1f MHz".format(it) } ?: "?"})" } ?: "—")
      if (Build.VERSION.SDK_INT >= 30) kv(getString(R.string.ni_bands), id.bands.joinToString { "B$it" }.ifEmpty { "—" })
      if (Build.VERSION.SDK_INT >= 28) SignalMonitor.ok(id.bandwidth)?.let { kv(getString(R.string.ni_bandwidth), "${it / 1000} MHz") }
      kv("RSRP", RadioMath.fmt(SignalMonitor.ok((c.cellSignalStrength as CellSignalStrengthLte).rsrp), "dBm"))
    } else {
      append(c.javaClass.simpleName.removePrefix("CellInfo"))
    }
  }.trimEnd()

  private fun neighText(c: CellInfo): String = when {
    Build.VERSION.SDK_INT >= 29 && c is CellInfoNr -> {
      val id = c.cellIdentity as CellIdentityNr
      val s = c.cellSignalStrength as CellSignalStrengthNr
      "NR  PCI ${SignalMonitor.ok(id.pci) ?: "—"}  ARFCN ${SignalMonitor.ok(id.nrarfcn) ?: "—"}  " +
        RadioMath.fmt(SignalMonitor.ok(s.ssRsrp), "dBm")
    }
    c is CellInfoLte -> {
      val id: CellIdentityLte = c.cellIdentity
      "LTE PCI ${SignalMonitor.ok(id.pci) ?: "—"}  EARFCN ${SignalMonitor.ok(id.earfcn) ?: "—"}  " +
        RadioMath.fmt(SignalMonitor.ok(c.cellSignalStrength.rsrp), "dBm")
    }
    else -> c.javaClass.simpleName
  }

  private fun signalText(s: SignalMonitor.Snapshot): String = buildString {
    s.nr?.let { n ->
      append("5G NR (${getString(R.string.ni_level)} ${n.level}/4)\n")
      kv(getString(R.string.ni_rsrp), RadioMath.fmt(n.ssRsrp, "dBm"))
      kv(getString(R.string.ni_rsrq), RadioMath.fmt(n.ssRsrq, "dB"))
      kv(getString(R.string.ni_sinr), RadioMath.fmt(n.ssSinr, "dB"))
      kv("CSI-RSRP / RSRQ / SINR", "${RadioMath.fmt(n.csiRsrp, "dBm")} / ${RadioMath.fmt(n.csiRsrq, "dB")} / ${RadioMath.fmt(n.csiSinr, "dB")}")
      kv(getString(R.string.ni_cqi_report), if (n.cqiReport.isEmpty()) getString(R.string.ni_not_published) else n.cqiReport.joinToString())
      n.cqiTable?.let { kv(getString(R.string.ni_cqi_table), it.toString()) }
    }
    s.lte?.let { l ->
      if (isNotEmpty()) append('\n')
      append("4G LTE (${getString(R.string.ni_level)} ${l.level}/4)\n")
      kv("RSRP", RadioMath.fmt(l.rsrp, "dBm"))
      kv("RSRQ", RadioMath.fmt(l.rsrq, "dB"))
      kv("RSSNR", RadioMath.fmt(l.rssnr, "dB"))
      kv("RSSI", RadioMath.fmt(l.rssi, "dBm"))
      kv("CQI", l.cqi?.toString() ?: "—")
      kv("Timing advance", l.ta?.toString() ?: "—")
    }
    if (!s.hasSignal) append(getString(R.string.ni_no_signal))
    append('\n').append(getString(R.string.ni_signal_help))
  }.trimEnd()

  private fun ipText(): String = buildString {
    val nets = NetData.networks(this@NetInfoActivity)
    if (nets.isEmpty()) append(getString(R.string.ni_no_network))
    for (n in nets) {
      val kind = when (n.transport) {
        "mobile" -> getString(R.string.ni_mobile)
        "wifi" -> "Wi-Fi"
        else -> n.transport
      }
      append("$kind${if (n.isDefault) " ★" else ""} · ${n.iface ?: "?"}\n")
      kv("IP", n.addresses.joinToString("\n                ").ifEmpty { "—" })
      kv(getString(R.string.ni_gateway), n.gateways.joinToString().ifEmpty { "—" })
      kv("DNS", n.dns.joinToString().ifEmpty { "—" })
      kv("MTU", n.mtu?.toString() ?: "—")
      kv(getString(R.string.ni_estimate), "↓ ${n.downKbps / 1000} / ↑ ${n.upKbps / 1000} Mbit/s")
      kv(getString(R.string.ni_internet), if (n.validated) getString(R.string.yes) else getString(R.string.no))
      append('\n')
    }
    append(getString(R.string.ni_interfaces)).append('\n')
    NetData.interfaces().forEach { (name, ips) -> append("  ${name.padEnd(14)} ${ips.joinToString()}\n") }
  }.trimEnd()

  private fun StringBuilder.kv(k: String, v: String) {
    append(k.padEnd(16)).append(' ').append(v).append('\n')
  }

  private fun cqiColor(cqi: Int?) = when {
    cqi == null -> 0xFF888888.toInt()
    cqi <= 4 -> 0xFFD32F2F.toInt()
    cqi <= 9 -> 0xFFF9A825.toInt()
    else -> 0xFF2E7D32.toInt()
  }

  companion object {
    private val PERMS = listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.READ_PHONE_STATE)
  }
}
