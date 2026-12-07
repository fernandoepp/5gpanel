package com.som5g.radio

import com.som5g.streaming.StreamConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoQualityTest {

  @Test
  fun tableRoundTripAndDefaults() {
    assertEquals(15, CqiProfiles.DEFAULTS.size)
    assertEquals(CqiProfiles.DEFAULTS, CqiProfiles.decode(CqiProfiles.encode(CqiProfiles.DEFAULTS)))
    assertEquals(CqiProfiles.DEFAULTS, CqiProfiles.decode("basura"))
    assertEquals(StreamConfig.Resolution.HD1080, CqiProfiles.forCqi(CqiProfiles.DEFAULTS, 99).resolution)
  }

  @Test
  fun estimator() {
    assertEquals(CqiSource.REPORTED, CqiEstimator.read(listOf(0, 12, 99), 5.0, -90).source)
    assertEquals(12, CqiEstimator.read(listOf(12), null, null).cqi)
    val s = CqiEstimator.read(emptyList(), 15.0, -90)
    assertEquals(CqiSource.SINR, s.source); assertEquals(11, s.cqi)
    assertEquals(1, CqiEstimator.fromSinr(-20.0)); assertEquals(15, CqiEstimator.fromSinr(30.0))
    assertEquals(CqiSource.RSRP, CqiEstimator.read(null, null, -100).source)
    assertNull(CqiEstimator.read(null, null, Int.MAX_VALUE).cqi)
  }

  @Test
  fun bitrateFollowsAtOnceButResolutionWaits() {
    val c = AutoQualityController(CqiProfiles.DEFAULTS)
    val first = c.update(0, 9)!!
    assertTrue(first.restartNeeded)
    assertEquals(2500, first.profile.kbps)
    // CQI 10: misma resolución pero 30 fps -> reinicio, debe esperar (estable 8 s y 15 s desde el último)
    var restartAt = -1L
    for (t in 1000L..30000L step 1000) {
      val d = c.update(t, 10)!!
      if (d.restartNeeded) { restartAt = t; assertEquals(30, d.profile.fps); break }
    }
    assertTrue("reinicio a $restartAt", restartAt >= 15000)
    // CQI 9 -> 10 kbps sube; CQI 12 (mismo 720p30) cambia la tasa sin reinicio
    val d = c.update(31000, 12)!!
    assertFalse(d.restartNeeded)
  }

  @Test
  fun bigDropReactsFast() {
    val c = AutoQualityController(CqiProfiles.DEFAULTS)
    c.update(0, 13) // 1080p
    var restarted = false
    for (t in 1000L..4000L step 500) {
      val d = c.update(t, 3)!!
      if (d.restartNeeded) { restarted = true; assertEquals(StreamConfig.Resolution.SD360, d.profile.resolution) }
    }
    assertTrue(restarted)
  }
}
