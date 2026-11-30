package com.alfredohdz.qrobusmx.features.map

import androidx.compose.ui.unit.dp
import com.alfredohdz.qrobusmx.features.map.presentation.CompassIconSpec
import com.alfredohdz.qrobusmx.features.map.presentation.MapControlIcons
import com.alfredohdz.qrobusmx.features.map.presentation.ScopeIconSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class MapControlIconsTest {

  @Test
  fun `Scope icon keeps the iOS scope shape`() {
    val ring = ScopeIconSpec.ringOuterRadius - ScopeIconSpec.ringInnerRadius
    val inkInner = ScopeIconSpec.tickCapInner - ScopeIconSpec.strokeRadius
    val inkOuter = ScopeIconSpec.tickCapOuter + ScopeIconSpec.strokeRadius

    assertTrue(ring > 0f)
    assertTrue(inkOuter > ScopeIconSpec.ringOuterRadius)
    assertTrue(inkInner < ScopeIconSpec.ringInnerRadius)
    assertTrue(inkInner > 0f)
    assertEquals(4, ScopeIconSpec.tickCount)
    assertEquals(24.dp, MapControlIcons.scope.defaultWidth)
    assertEquals(24.dp, MapControlIcons.scope.defaultHeight)
  }

  @Test
  fun `Compass icon uses a red north and a gray south`() {
    val northRed = channel(CompassIconSpec.northColor, 16)
    val northGreen = channel(CompassIconSpec.northColor, 8)
    val northBlue = channel(CompassIconSpec.northColor, 0)
    val southRed = channel(CompassIconSpec.southColor, 16)
    val southGreen = channel(CompassIconSpec.southColor, 8)
    val southBlue = channel(CompassIconSpec.southColor, 0)

    assertTrue(northRed > northGreen + 80)
    assertTrue(northRed > northBlue + 80)
    assertTrue(abs(southRed - southGreen) < 20)
    assertTrue(abs(southGreen - southBlue) < 20)
    assertTrue(CompassIconSpec.northTip < CompassIconSpec.center)
    assertTrue(CompassIconSpec.southTip > CompassIconSpec.center)
    assertEquals(24.dp, MapControlIcons.compass.defaultWidth)
    assertEquals(24.dp, MapControlIcons.compass.defaultHeight)
  }

  private fun channel(color: Int, shift: Int): Int = (color ushr shift) and 0xFF
}
