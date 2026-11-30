package com.alfredohdz.qrobusmx.features.stationsearch

import com.alfredohdz.qrobusmx.features.stationsearch.presentation.SheetAnchors
import com.alfredohdz.qrobusmx.features.stationsearch.presentation.SheetDetent
import org.junit.Assert.assertEquals
import org.junit.Test

private const val TOLERANCE = 0.0001f

class SheetAnchorsTest {

  @Test
  fun `Collapsed offset leaves the collapsed height visible at the bottom`() {
    val sut = makeSUT()

    assertEquals(1800f, sut.offsetOf(SheetDetent.Collapsed), TOLERANCE)
  }

  @Test
  fun `Medium offset is half of the container height`() {
    val sut = makeSUT()

    assertEquals(1000f, sut.offsetOf(SheetDetent.Medium), TOLERANCE)
  }

  @Test
  fun `Expanded offset is the top inset`() {
    val sut = makeSUT()

    assertEquals(100f, sut.offsetOf(SheetDetent.Expanded), TOLERANCE)
  }

  @Test
  fun `Scrim fraction is zero on the medium detent`() {
    val sut = makeSUT()

    assertEquals(0f, sut.scrimFraction(1000f), TOLERANCE)
  }

  @Test
  fun `Scrim fraction is zero below the medium detent`() {
    val sut = makeSUT()

    assertEquals(0f, sut.scrimFraction(1001f), TOLERANCE)
    assertEquals(0f, sut.scrimFraction(1800f), TOLERANCE)
    assertEquals(0f, sut.scrimFraction(2000f), TOLERANCE)
  }

  @Test
  fun `Scrim fraction is one on the expanded detent`() {
    val sut = makeSUT()

    assertEquals(1f, sut.scrimFraction(100f), TOLERANCE)
  }

  @Test
  fun `Scrim fraction is one above the expanded detent`() {
    val sut = makeSUT()

    assertEquals(1f, sut.scrimFraction(99f), TOLERANCE)
    assertEquals(1f, sut.scrimFraction(0f), TOLERANCE)
  }

  @Test
  fun `Scrim fraction grows linearly from the medium to the expanded detent`() {
    val sut = makeSUT()

    assertEquals(0.25f, sut.scrimFraction(775f), TOLERANCE)
    assertEquals(0.5f, sut.scrimFraction(550f), TOLERANCE)
    assertEquals(0.75f, sut.scrimFraction(325f), TOLERANCE)
  }

  private fun makeSUT(): SheetAnchors =
    SheetAnchors(containerHeight = 2000f, topInset = 100f, collapsedHeight = 200f)
}
