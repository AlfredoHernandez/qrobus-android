package com.alfredohdz.qrobusmx.features.stationsearch.presentation

data class SheetAnchors(val containerHeight: Float, val topInset: Float, val collapsedHeight: Float) {
  fun offsetOf(detent: SheetDetent): Float = when (detent) {
    SheetDetent.Collapsed -> containerHeight - collapsedHeight
    SheetDetent.Medium -> containerHeight / 2
    SheetDetent.Expanded -> topInset
  }

  fun scrimFraction(offset: Float): Float {
    val medium = offsetOf(SheetDetent.Medium)
    val expanded = offsetOf(SheetDetent.Expanded)
    return ((medium - offset) / (medium - expanded)).coerceIn(0f, 1f)
  }
}
