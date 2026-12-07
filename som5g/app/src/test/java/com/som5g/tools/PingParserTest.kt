package com.som5g.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PingParserTest {
  @Test
  fun replies() {
    val r = PingParser.reply("64 bytes from 172.22.0.60: icmp_seq=1 ttl=63 time=12.4 ms")!!
    assertEquals("172.22.0.60", r.from); assertEquals(12.4, r.rttMs, 0.001)
    assertNull(PingParser.reply("PING 8.8.8.8 (8.8.8.8) 56(84) bytes of data."))
  }

  @Test
  fun hops() {
    assertEquals(PingParser.Hop.Router("192.168.100.1"),
      PingParser.hop("PING x\nFrom 192.168.100.1: icmp_seq=1 Time to live exceeded\n"))
    assertEquals(PingParser.Hop.Router("10.0.0.1"), PingParser.hop("From 10.0.0.1 icmp_seq=1 Time to live exceeded"))
    assertEquals(PingParser.Hop.Reached("172.22.0.60", 3.1), PingParser.hop("64 bytes from 172.22.0.60: icmp_seq=1 ttl=63 time=3.1 ms"))
    assertEquals(PingParser.Hop.Timeout, PingParser.hop("1 packets transmitted, 0 received"))
  }

  @Test
  fun cidr() {
    val h = PingParser.hosts("172.22.0.77/24")
    assertEquals(254, h.size); assertEquals("172.22.0.1", h.first()); assertEquals("172.22.0.254", h.last())
    assertEquals(listOf("10.0.0.5"), PingParser.hosts("10.0.0.5/32"))
  }
}
