package com.som5g.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class Iperf3ClientTest {
  @Test
  fun sumsServerStreamBytes() {
    val j = """{"cpu_util_total":1,"streams":[{"id":1,"bytes":1000,"retransmits":0},{"id":3,"bytes":500}]}"""
    assertEquals(1500L, Iperf3Client.sumStreamBytes(j))
    assertNull(Iperf3Client.sumStreamBytes("{}"))
  }
}
