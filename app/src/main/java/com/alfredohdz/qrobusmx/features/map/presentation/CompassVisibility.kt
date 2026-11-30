package com.alfredohdz.qrobusmx.features.map.presentation

private const val NORTH_TOLERANCE_DEGREES = 0.5f

fun isCompassVisible(bearing: Float): Boolean =
  bearing > NORTH_TOLERANCE_DEGREES && bearing < 360f - NORTH_TOLERANCE_DEGREES
