package com.alfredohdz.qrobusmx.features.stationsearch.presentation

import androidx.compose.foundation.gestures.AnchoredDraggableDefaults
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private const val SCRIM_ALPHA = 0.32f
private val ExpandedTopGap = 8.dp
private val SheetMaxWidth = 640.dp

/**
 * A persistent bottom sheet with the three [SheetDetent]s, which Material's sheet does not offer.
 * It cannot be dismissed. Content behind it stays interactive except on [SheetDetent.Expanded].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreeDetentSheet(
  detent: SheetDetent,
  onDetentSettled: (SheetDetent) -> Unit,
  collapsedHeight: Dp,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  BoxWithConstraints(modifier.fillMaxSize()) {
    val density = LocalDensity.current
    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + ExpandedTopGap
    val bottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val anchors = with(density) {
      SheetAnchors(
        containerHeight = constraints.maxHeight.toFloat(),
        topInset = topPadding.toPx(),
        collapsedHeight = (collapsedHeight + bottomPadding).toPx(),
      )
    }
    val draggable = remember { AnchoredDraggableState(initialValue = detent) }
    remember(anchors) {
      draggable.updateAnchors(
        DraggableAnchors { SheetDetent.entries.forEach { it at anchors.offsetOf(it) } },
        detent,
      )
    }
    val currentOnDetentSettled by rememberUpdatedState(onDetentSettled)
    val snapFlingBehavior = AnchoredDraggableDefaults.flingBehavior(draggable)
    val flingBehavior = remember(draggable, snapFlingBehavior) {
      SettleReportingFlingBehavior(snapFlingBehavior) {
        draggable.anchors.closestAnchor(draggable.requireOffset())?.let { currentOnDetentSettled(it) }
      }
    }
    val nestedScrollConnection = remember(draggable, flingBehavior) {
      SheetNestedScrollConnection(draggable, flingBehavior)
    }

    LaunchedEffect(detent) { draggable.animateTo(detent) }

    Scrim(
      fraction = { anchors.scrimFraction(draggable.requireOffset()) },
      blocksTouches = detent == SheetDetent.Expanded,
    )
    Surface(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .widthIn(max = SheetMaxWidth)
        .fillMaxWidth()
        .height(with(density) { (anchors.containerHeight - anchors.topInset).toDp() })
        .offset { IntOffset(0, draggable.requireOffset().roundToInt()) }
        .nestedScroll(nestedScrollConnection)
        .anchoredDraggable(draggable, Orientation.Vertical, flingBehavior = flingBehavior),
      shape = BottomSheetDefaults.ExpandedShape,
      color = BottomSheetDefaults.ContainerColor,
      shadowElevation = 3.dp,
    ) {
      Column {
        SheetDragHandle(detent, onDetentSettled, Modifier.align(Alignment.CenterHorizontally))
        content()
      }
    }
  }
}

@Composable
private fun BoxScope.Scrim(fraction: () -> Float, blocksTouches: Boolean) {
  val color = MaterialTheme.colorScheme.scrim
  Box(
    Modifier
      .matchParentSize()
      .drawBehind { drawRect(color, alpha = SCRIM_ALPHA * fraction()) }
      .then(
        if (blocksTouches) Modifier.pointerInput(Unit) { detectTapGestures {} } else Modifier
      )
  )
}
