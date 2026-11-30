package com.alfredohdz.qrobusmx.features.map

import com.google.android.gms.maps.model.LatLng
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

private const val MEAN_EARTH_RADIUS_METERS = 6_371_008.8

val neighborhoodScaleInMeters = 500.0..5000.0

fun LatLng.distanceInMetersTo(other: LatLng): Double {
  val latitudeDelta = Math.toRadians(other.latitude - latitude)
  val longitudeDelta = Math.toRadians(other.longitude - longitude)
  val haversine = sin(latitudeDelta / 2).pow(2) +
    cos(Math.toRadians(latitude)) * cos(Math.toRadians(other.latitude)) * sin(longitudeDelta / 2).pow(2)
  return 2 * MEAN_EARTH_RADIUS_METERS * asin(sqrt(haversine))
}
