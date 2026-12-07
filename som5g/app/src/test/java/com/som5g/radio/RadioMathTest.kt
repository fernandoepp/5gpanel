package com.som5g.radio

import org.junit.Assert.assertEquals
import org.junit.Test

class RadioMathTest {
  @Test fun nrArfcn() {
    assertEquals(3489.42, RadioMath.nrArfcnToMhz(632628)!!, 0.001)  // n78 típic de laboratori
    assertEquals(1842.5, RadioMath.nrArfcnToMhz(368500)!!, 0.001)   // n3
  }

  @Test fun earfcn() {
    assertEquals(1815.0, RadioMath.earfcnToMhz(1300)!!, 0.001)      // banda 3
    assertEquals(806.0, RadioMath.earfcnToMhz(6300)!!, 0.001)       // banda 20
  }

  @Test fun gnb() {
    assertEquals(1L, RadioMath.gnbId(0x10L, 32))                    // NCI 0x10 = gNB 1, cel·la 0
    assertEquals(0x19BL, RadioMath.gnbId(0x19BL shl 14, 22))
  }
}
