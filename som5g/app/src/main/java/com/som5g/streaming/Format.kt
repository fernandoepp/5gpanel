package com.som5g.streaming

import java.util.Locale

/** Formats de text compartits. */
object Format {
  fun kbps(kbps: Int): String =
    if (kbps >= 1000) String.format(Locale.US, "%.1f Mbit/s", kbps / 1000f) else "$kbps kbit/s"

  fun bps(bps: Long): String = kbps((bps / 1000).toInt())
}
