package com.alfredohdz.qrobusmx.features.map

import com.alfredohdz.qrobusmx.features.map.presentation.regions.queretaroDowntown
import com.google.android.gms.maps.model.LatLng
import org.junit.Assert.assertTrue
import org.junit.Test

class InitialMapRegionTest {

  @Test
  fun `Initial region centers on downtown Queretaro`() {
    val downtown = LatLng(20.593, -100.390)

    val distance = queretaroDowntown.center.distanceInMetersTo(downtown)

    assertTrue("Distance was $distance m", distance <= 400)
  }

  @Test
  fun `Initial region has a neighborhood scale height`() {
    assertTrue(queretaroDowntown.latitudinalMeters in neighborhoodScaleInMeters)
  }

  @Test
  fun `Initial region has a neighborhood scale width`() {
    assertTrue(queretaroDowntown.longitudinalMeters in neighborhoodScaleInMeters)
  }
}
