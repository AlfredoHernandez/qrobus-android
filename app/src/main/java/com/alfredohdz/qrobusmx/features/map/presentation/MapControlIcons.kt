package com.alfredohdz.qrobusmx.features.map.presentation

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

private const val BezierCircleFactor = 0.55228475f

private object ScopeIconSpec {
  const val viewport = 24f
  const val center = 12f
  const val ringOuterRadius = 7.832f
  const val ringInnerRadius = 6.403f
  const val strokeRadius = 0.588f
  const val tickCapOuter = 9.412f
  const val tickCapInner = 3.866f
}

private object CompassIconSpec {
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
    path(
      stroke = SolidColor(Color.Black),
      strokeLineWidth = spec.strokeRadius * 2,
      strokeLineCap = StrokeCap.Round,
    ) {
      val center = spec.center
      val outer = spec.tickCapOuter
      val inner = spec.tickCapInner
      line(center, center - outer, center, center - inner)
      line(center, center + inner, center, center + outer)
      line(center - outer, center, center - inner, center)
      line(center + inner, center, center + outer, center)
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
  val control = radius * BezierCircleFactor
  moveTo(cx + radius, cy)
  curveTo(cx + radius, cy + control, cx + control, cy + radius, cx, cy + radius)
  curveTo(cx - control, cy + radius, cx - radius, cy + control, cx - radius, cy)
  curveTo(cx - radius, cy - control, cx - control, cy - radius, cx, cy - radius)
  curveTo(cx + control, cy - radius, cx + radius, cy - control, cx + radius, cy)
  close()
}

private fun PathBuilder.line(x1: Float, y1: Float, x2: Float, y2: Float) {
  moveTo(x1, y1)
  lineTo(x2, y2)
}

private fun PathBuilder.triangle(tipX: Float, tipY: Float, baseY: Float, halfWidth: Float) {
  moveTo(tipX, tipY)
  lineTo(tipX + halfWidth, baseY)
  lineTo(tipX - halfWidth, baseY)
  close()
}
