package com.alfredohdz.qrobusmx.features.map

import com.alfredohdz.qrobusmx.features.map.presentation.isCompassVisible
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CompassVisibilityTest {

  @Test
  fun `Compass is hidden when the map faces north`() {
    assertHidden(0f, 360f)
  }

  @Test
  fun `Compass is hidden within half a degree of north`() {
    assertHidden(0.3f, 0.5f, 359.5f, 359.7f)
  }

  @Test
  fun `Compass is visible just beyond half a degree of north`() {
    assertVisible(0.6f, 359.4f)
  }

  @Test
  fun `Compass is visible when the map faces away from north`() {
    assertVisible(90f, 180f, 270f)
  }

  private fun assertHidden(vararg bearings: Float) {
    bearings.forEach { assertFalse("Bearing $it", isCompassVisible(it)) }
  }

  private fun assertVisible(vararg bearings: Float) {
    bearings.forEach { assertTrue("Bearing $it", isCompassVisible(it)) }
  }
}
