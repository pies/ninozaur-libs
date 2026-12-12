package pl.ninozaur.libs.sound

import kotlin.test.Test
import kotlin.test.assertEquals

class SmartRewindTest {
  @Test fun stepsBackMoreAfterLongerPauses() {
    assertEquals(0, smartRewindMs(10_000))
    assertEquals(3_000, smartRewindMs(60_000))
    assertEquals(8_000, smartRewindMs(30 * 60_000))
    assertEquals(15_000, smartRewindMs(3 * 60 * 60_000))
    assertEquals(30_000, smartRewindMs(2 * 24 * 60 * 60_000L))
    assertEquals(60_000, smartRewindMs(30 * 24 * 60 * 60_000L))
  }
}
