package com.som5g.streaming

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StreamConfigTest {

  @Test
  fun srtUrlUsesMediaMtxPublishStreamId() {
    val c = StreamConfig(server = "172.22.0.60", protocol = StreamConfig.Protocol.SRT, path = "cam1", srtLatencyMs = 200)
    assertEquals("srt://172.22.0.60:8890?streamid=publish:cam1&latency=200", c.url())
  }

  @Test
  fun rtspUrlAndCustomPort() {
    val c = StreamConfig(server = "172.23.0.60", protocol = StreamConfig.Protocol.RTSP_TCP, path = "/movil1/", port = 9554)
    assertEquals("rtsp://172.23.0.60:9554/movil1", c.url())
    assertEquals("http://172.23.0.60:8888/movil1/", c.viewerUrl())
  }

  @Test
  fun defaultsAreValid() {
    assertTrue(StreamConfig().validate().isEmpty())
  }

  @Test
  fun invalidValuesAreReported() {
    val c = StreamConfig(server = "300.1.1.1", path = "a b", fps = 0, videoKbps = 50, keyframeSec = 0, srtLatencyMs = 5, port = 70000)
    assertEquals(
      setOf(
        StreamConfig.Problem.SERVER, StreamConfig.Problem.PATH, StreamConfig.Problem.PORT, StreamConfig.Problem.FPS,
        StreamConfig.Problem.BITRATE, StreamConfig.Problem.KEYFRAME, StreamConfig.Problem.SRT_LATENCY,
      ),
      c.validate().toSet(),
    )
  }

  @Test
  fun hosts() {
    assertTrue(StreamConfig.isValidHost("192.168.2.99"))
    assertTrue(StreamConfig.isValidHost("core.lab"))
    assertFalse(StreamConfig.isValidHost("1.2.3"))
    assertFalse(StreamConfig.isValidHost(""))
  }

  @Test
  fun bitrateChangeIsLiveButFpsNeedsRestart() {
    val a = StreamConfig()
    assertFalse(a.needsRestart(a.copy(videoKbps = 6000)))
    assertFalse(a.needsReconnect(a.copy(videoKbps = 6000)))
    assertTrue(a.needsRestart(a.copy(fps = 15)))
    assertTrue(a.needsRestart(a.copy(resolution = StreamConfig.Resolution.SD480)))
    assertTrue(a.needsReconnect(a.copy(protocol = StreamConfig.Protocol.SRT)))
    assertTrue(a.needsRestart(a.copy(profile = StreamConfig.Profile.BASELINE)))
    assertFalse(a.needsRestart(a.copy(adaptiveBitrate = false)))
  }

  @Test
  fun portraitSwapsSizeAndDefaultPathIsPerPhone() {
    val c = StreamConfig(resolution = StreamConfig.Resolution.HD720, orientation = StreamConfig.VideoOrientation.PORTRAIT)
    assertEquals(720, c.encodedWidth)
    assertEquals(1280, c.encodedHeight)
    assertTrue(StreamConfig().needsRestart(c))
    assertEquals("som5g_sm_a556b", StreamConfig.defaultPathFor("SM-A556B"))
    assertEquals("som5g", StreamConfig.defaultPathFor("  "))
    assertTrue(StreamConfig(path = StreamConfig.defaultPathFor("Pixel 8 Pro")).validate().isEmpty())
  }

  @Test
  fun defaultsLikeLarix() {
    val d = StreamConfig()
    assertEquals(StreamConfig.Protocol.RTSP_TCP, d.protocol)
    assertEquals(2, d.keyframeSec)
    assertEquals(StreamConfig.Profile.HIGH, d.profile)
    assertTrue(d.srtLatencyMs >= 1000)
  }
}
