package com.alfredohdz.qrobusmx.features.map.presentation

import com.google.android.gms.maps.model.LatLng
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.log2
import kotlin.math.min

private const val EARTH_RADIUS_METERS = 6_378_137.0
private const val WORLD_WIDTH_DP_AT_ZOOM_ZERO = 256.0

data class MapRegion(val center: LatLng, val latitudinalMeters: Double, val longitudinalMeters: Double) {
  fun zoomToFit(widthDp: Float, heightDp: Float): Float =
    min(zoomToSpan(longitudinalMeters, widthDp), zoomToSpan(latitudinalMeters, heightDp))

  private fun zoomToSpan(meters: Double, sizeDp: Float): Float {
    val metersPerDpAtZoomZero =
      cos(Math.toRadians(center.latitude)) * 2 * PI * EARTH_RADIUS_METERS / WORLD_WIDTH_DP_AT_ZOOM_ZERO
    return log2(metersPerDpAtZoomZero * sizeDp / meters).toFloat()
  }
}
