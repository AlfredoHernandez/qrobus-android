package com.alfredohdz.qrobusmx.features.stationsearch.presentation

import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope

/**
 * Calls [onSettled] after every fling, also when the sheet returns to the detent it started on.
 * `AnchoredDraggableState.settledValue` does not change then, for example after a drag interrupts an animation.
 */
internal class SettleReportingFlingBehavior(
  private val delegate: FlingBehavior,
  private val onSettled: () -> Unit,
) : FlingBehavior {
  override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
    val remainingVelocity = with(delegate) { performFling(initialVelocity) }
    onSettled()
    return remainingVelocity
  }
}
