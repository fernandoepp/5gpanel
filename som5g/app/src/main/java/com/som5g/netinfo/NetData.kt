package com.som5g.netinfo

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import java.net.Inet4Address
import java.net.NetworkInterface

/** Dades IP de les xarxes del mòbil (sense permisos especials). */
object NetData {

  data class Net(
    val transport: String,
    val iface: String?,
    val addresses: List<String>,
    val gateways: List<String>,
    val dns: List<String>,
    val mtu: Int?,
    val downKbps: Int,
    val upKbps: Int,
    val isDefault: Boolean,
    val validated: Boolean,
    val network: Network,
  ) {
    val ipv4: String? get() = addresses.firstOrNull { !it.contains(':') }?.substringBefore('/')
  }

  fun transportOf(c: NetworkCapabilities?): String = when {
    c == null -> "?"
    c.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "mobile"
    c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
    c.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ethernet"
    c.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "vpn"
    else -> "other"
  }

  @Suppress("DEPRECATION")
  fun networks(ctx: Context): List<Net> {
    val cm = ctx.getSystemService(ConnectivityManager::class.java) ?: return emptyList()
    val def = cm.activeNetwork
    return cm.allNetworks.mapNotNull { n ->
      val lp: LinkProperties = cm.getLinkProperties(n) ?: return@mapNotNull null
      val caps = cm.getNetworkCapabilities(n)
      Net(
        transport = transportOf(caps),
        iface = lp.interfaceName,
        addresses = lp.linkAddresses.map { it.toString() },
        gateways = lp.routes.filter { it.isDefaultRoute && it.gateway != null && !it.gateway!!.isAnyLocalAddress }
          .mapNotNull { it.gateway?.hostAddress }.distinct(),
        dns = lp.dnsServers.mapNotNull { it.hostAddress },
        mtu = if (Build.VERSION.SDK_INT >= 29) lp.mtu.takeIf { it > 0 } else null,
        downKbps = caps?.linkDownstreamBandwidthKbps ?: 0,
        upKbps = caps?.linkUpstreamBandwidthKbps ?: 0,
        isDefault = n == def,
        validated = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true,
        network = n,
      )
    }.sortedWith(compareByDescending<Net> { it.isDefault }.thenBy { it.transport != "mobile" })
  }

  /** IP de dades mòbils (la que dona l'SMF/UPF al mòbil), o la de la xarxa per defecte. */
  fun mainIp(ctx: Context): Pair<String, Net>? {
    val nets = networks(ctx)
    val n = nets.firstOrNull { it.transport == "mobile" && it.ipv4 != null }
      ?: nets.firstOrNull { it.isDefault && it.ipv4 != null } ?: return null
    return n.ipv4!! to n
  }

  /** Totes les interfícies actives amb IPv4 (rmnet_data*, wlan0, ...). */
  fun interfaces(): List<Pair<String, List<String>>> = try {
    NetworkInterface.getNetworkInterfaces().toList()
      .filter { it.isUp && !it.isLoopback }
      .map { ni -> ni.name to ni.interfaceAddresses.filter { it.address is Inet4Address }
        .map { "${it.address.hostAddress}/${it.networkPrefixLength}" } }
      .filter { it.second.isNotEmpty() }
  } catch (e: Exception) {
    emptyList()
  }
}
