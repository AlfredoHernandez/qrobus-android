package com.alfredohdz.qrobusmx.features.stationsearch.presentation

import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity

/** Lets scrollable content drag the sheet: scrolling up expands it first, and overscrolling down collapses it. */
internal class SheetNestedScrollConnection(
  private val draggable: AnchoredDraggableState<SheetDetent>,
  private val flingBehavior: FlingBehavior,
) : NestedScrollConnection {
  override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
    if (available.y < 0 && source == NestedScrollSource.UserInput) drag(available.y) else Offset.Zero

  override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
    if (source == NestedScrollSource.UserInput) drag(available.y) else Offset.Zero

  override suspend fun onPreFling(available: Velocity): Velocity {
    val canMoveUp = draggable.requireOffset() > draggable.anchors.minPosition()
    if (available.y >= 0 || !canMoveUp) return Velocity.Zero
    fling(available.y)
    return available
  }

  override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
    fling(available.y)
    return available
  }

  private fun drag(delta: Float) = Offset(0f, draggable.dispatchRawDelta(delta))

  private suspend fun fling(velocity: Float) {
    draggable.anchoredDrag {
      val dragScope = this
      val scrollScope = object : ScrollScope {
        override fun scrollBy(pixels: Float): Float {
          val current = draggable.requireOffset()
          val target = (current + pixels)
            .coerceIn(draggable.anchors.minPosition(), draggable.anchors.maxPosition())
          dragScope.dragTo(target)
          return target - current
        }
      }
      with(flingBehavior) { scrollScope.performFling(velocity) }
    }
  }
}
