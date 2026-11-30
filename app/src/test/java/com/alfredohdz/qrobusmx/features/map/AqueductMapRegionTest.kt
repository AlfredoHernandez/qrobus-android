package com.alfredohdz.qrobusmx.features.map

import com.alfredohdz.qrobusmx.features.map.presentation.regions.queretaroAqueduct
import com.alfredohdz.qrobusmx.features.map.presentation.regions.queretaroDowntown
import com.google.android.gms.maps.model.LatLng
import org.junit.Assert.assertTrue
import org.junit.Test

class AqueductMapRegionTest {

  @Test
  fun `Aqueduct region centers on the Queretaro aqueduct`() {
    val aqueduct = LatLng(20.594, -100.374)

    val distance = queretaroAqueduct.center.distanceInMetersTo(aqueduct)

    assertTrue("Distance was $distance m", distance <= 400)
  }

  @Test
  fun `Aqueduct region is away from downtown Queretaro`() {
    val distance = queretaroAqueduct.center.distanceInMetersTo(queretaroDowntown.center)

    assertTrue("Distance was $distance m", distance > 1000)
  }

  @Test
  fun `Aqueduct region has a neighborhood scale height`() {
    assertTrue(queretaroAqueduct.latitudinalMeters in neighborhoodScaleInMeters)
  }

  @Test
  fun `Aqueduct region has a neighborhood scale width`() {
    assertTrue(queretaroAqueduct.longitudinalMeters in neighborhoodScaleInMeters)
  }
}
