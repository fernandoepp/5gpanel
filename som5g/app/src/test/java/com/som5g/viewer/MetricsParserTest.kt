package com.som5g.viewer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MetricsParserTest {

  // Sortida real de MediaMTX 1.21.4 (metrics: yes) amb una càmera publicant
  private val sample = """
    paths{name="som5g_pixel",state="ready"} 1
    paths_readers{name="som5g_pixel",readerType="",state="ready"} 0
    paths_inbound_bytes{name="som5g_pixel",state="ready"} 987726
    paths_bytes_received{name="som5g_pixel",state="ready"} 987726
    paths_bytes_sent{name="som5g_pixel",state="ready"} 0
    paths{name="cam1",state="notReady"} 1
    rtsp_sessions{id="x",remoteAddr="1.2.3.4:5",state="publish"} 1
    # comentari
  """.trimIndent()

  @Test
  fun parsesPaths() {
    val p = MetricsParser.parse(sample)
    assertEquals(listOf("cam1", "som5g_pixel"), p.map { it.name })
    val pixel = p[1]
    assertTrue(pixel.ready)
    assertEquals(987726L, pixel.bytesReceived)
    assertEquals(0, pixel.readers)
    assertFalse(p[0].ready)
  }

  @Test
  fun emptyAndGarbage() {
    assertTrue(MetricsParser.parse("").isEmpty())
    assertTrue(MetricsParser.parse("<html>404</html>").isEmpty())
  }
}
