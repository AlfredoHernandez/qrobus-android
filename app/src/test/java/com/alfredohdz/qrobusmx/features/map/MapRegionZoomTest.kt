package com.alfredohdz.qrobusmx.features.map

import com.alfredohdz.qrobusmx.features.map.presentation.MapRegion
import com.google.android.gms.maps.model.LatLng
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val METERS_TOLERANCE = 1.0

class MapRegionZoomTest {

  @Test
  fun `Zoom to fit shows the exact region width on a portrait viewport`() {
    val sut = makeSUT()

    val zoom = sut.zoomToFit(widthDp = 400f, heightDp = 800f)

    assertEquals(1500.0, visibleMeters(400f, zoom, sut), METERS_TOLERANCE)
    assertTrue(visibleMeters(800f, zoom, sut) >= 1500.0)
  }

  @Test
  fun `Zoom to fit shows the exact region height on a landscape viewport`() {
    val sut = makeSUT()

    val zoom = sut.zoomToFit(widthDp = 800f, heightDp = 400f)

    assertEquals(1500.0, visibleMeters(400f, zoom, sut), METERS_TOLERANCE)
    assertTrue(visibleMeters(800f, zoom, sut) >= 1500.0)
  }

  @Test
  fun `Zoom to fit follows the region height on a tall region`() {
    val sut = makeSUT(latitudinalMeters = 3000.0, longitudinalMeters = 1000.0)

    val zoom = sut.zoomToFit(widthDp = 500f, heightDp = 500f)

    assertEquals(3000.0, visibleMeters(500f, zoom, sut), METERS_TOLERANCE)
  }

  @Test
  fun `Zoom to fit follows the region width on a wide region`() {
    val sut = makeSUT(latitudinalMeters = 1000.0, longitudinalMeters = 3000.0)

    val zoom = sut.zoomToFit(widthDp = 500f, heightDp = 500f)

    assertEquals(3000.0, visibleMeters(500f, zoom, sut), METERS_TOLERANCE)
  }

  @Test
  fun `Zoom to fit accounts for the latitude of the region center`() {
    val sut = makeSUT(center = LatLng(60.0, 10.0))

    val zoom = sut.zoomToFit(widthDp = 400f, heightDp = 800f)

    assertEquals(1500.0, visibleMeters(400f, zoom, sut), METERS_TOLERANCE)
  }

  private fun makeSUT(
    center: LatLng = LatLng(20.5931, -100.3899),
    latitudinalMeters: Double = 1500.0,
    longitudinalMeters: Double = 1500.0,
  ): MapRegion = MapRegion(center, latitudinalMeters, longitudinalMeters)

  private fun visibleMeters(viewportDp: Float, zoom: Float, region: MapRegion): Double {
    val metersPerDp = cos(Math.toRadians(region.center.latitude)) * 2 * PI * 6_378_137 /
      (256 * 2.0.pow(zoom.toDouble()))
    return viewportDp * metersPerDp
  }
}
