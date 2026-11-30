package com.alfredohdz.qrobusmx.features.map.presentation

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import kotlin.math.hypot

internal object ScopeIconSpec {
  const val viewport = 24f
  const val center = 12f
  const val ringOuterRadius = 7.832f
  const val ringInnerRadius = 6.403f
  const val strokeRadius = 0.588f
  const val tickCapOuter = 9.412f
  const val tickCapInner = 3.866f
  const val tickCount = 4
}

internal object CompassIconSpec {
  const val viewport = 24f
  const val center = 12f
  const val northTip = 3.4f
  const val southTip = 20.6f
  const val halfWidth = 5.2f
  const val northColor = 0xFFFF3B30.toInt()
  const val southColor = 0xFF8E8E93.toInt()
}

object MapControlIcons {
  val scope: ImageVector by lazy { buildScope() }
  val compass: ImageVector by lazy { buildCompass() }
}

private fun buildScope(): ImageVector {
  val spec = ScopeIconSpec
  return ImageVector.Builder(
    name = "Scope",
    defaultWidth = spec.viewport.dp,
    defaultHeight = spec.viewport.dp,
    viewportWidth = spec.viewport,
    viewportHeight = spec.viewport,
  ).apply {
    path(
      fill = SolidColor(Color.Black),
      pathFillType = PathFillType.EvenOdd,
    ) {
      circle(spec.center, spec.center, spec.ringOuterRadius)
      circle(spec.center, spec.center, spec.ringInnerRadius)
    }
    path(fill = SolidColor(Color.Black)) {
      val center = spec.center
      val outer = spec.tickCapOuter
      val inner = spec.tickCapInner
      val radius = spec.strokeRadius
      capsule(center, center - outer, center, center - inner, radius)
      capsule(center, center + inner, center, center + outer, radius)
      capsule(center - outer, center, center - inner, center, radius)
      capsule(center + inner, center, center + outer, center, radius)
    }
  }.build()
}

private fun buildCompass(): ImageVector {
  val spec = CompassIconSpec
  return ImageVector.Builder(
    name = "Compass",
    defaultWidth = spec.viewport.dp,
    defaultHeight = spec.viewport.dp,
    viewportWidth = spec.viewport,
    viewportHeight = spec.viewport,
  ).apply {
    path(fill = SolidColor(Color(spec.northColor))) {
      triangle(spec.center, spec.northTip, spec.center, spec.halfWidth)
    }
    path(fill = SolidColor(Color(spec.southColor))) {
      triangle(spec.center, spec.southTip, spec.center, spec.halfWidth)
    }
  }.build()
}

private fun PathBuilder.circle(cx: Float, cy: Float, radius: Float) {
  val control = radius * 0.55228475f
  moveTo(cx + radius, cy)
  curveTo(cx + radius, cy + control, cx + control, cy + radius, cx, cy + radius)
  curveTo(cx - control, cy + radius, cx - radius, cy + control, cx - radius, cy)
  curveTo(cx - radius, cy - control, cx - control, cy - radius, cx, cy - radius)
  curveTo(cx + control, cy - radius, cx + radius, cy - control, cx + radius, cy)
  close()
}

private fun PathBuilder.capsule(
  x1: Float,
  y1: Float,
  x2: Float,
  y2: Float,
  radius: Float,
) {
  circle(x1, y1, radius)
  circle(x2, y2, radius)
  val dx = x2 - x1
  val dy = y2 - y1
  val length = hypot(dx.toDouble(), dy.toDouble()).toFloat()
  val px = -dy / length * radius
  val py = dx / length * radius
  moveTo(x1 + px, y1 + py)
  lineTo(x2 + px, y2 + py)
  lineTo(x2 - px, y2 - py)
  lineTo(x1 - px, y1 - py)
  close()
}

private fun PathBuilder.triangle(tipX: Float, tipY: Float, baseY: Float, halfWidth: Float) {
  moveTo(tipX, tipY)
  lineTo(tipX + halfWidth, baseY)
  lineTo(tipX - halfWidth, baseY)
  close()
}
