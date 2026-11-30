package com.alfredohdz.qrobusmx.features.stationsearch

import com.alfredohdz.qrobusmx.features.stationsearch.data.SampleStationCatalog
import com.alfredohdz.qrobusmx.features.stationsearch.domain.StationCatalog
import org.junit.Assert.assertEquals
import org.junit.Test

class SampleStationCatalogTest {

  @Test
  fun `Nearby stations delivers the sample stations in order`() {
    val sut = makeSUT()

    val names = sut.nearbyStations().map { it.name }

    assertEquals(listOf("Alameda", "Plaza de Armas", "Acueducto"), names)
  }

  @Test
  fun `Recent stations delivers the sample stations in order`() {
    val sut = makeSUT()

    val names = sut.recentStations().map { it.name }

    assertEquals(listOf("Cerro de las Campanas", "Alameda"), names)
  }

  @Test
  fun `Nearby stations delivers unique ids`() {
    val sut = makeSUT()

    val ids = sut.nearbyStations().map { it.id }

    assertEquals(ids.size, ids.toSet().size)
  }

  @Test
  fun `Recent stations delivers unique ids`() {
    val sut = makeSUT()

    val ids = sut.recentStations().map { it.id }

    assertEquals(ids.size, ids.toSet().size)
  }

  @Test
  fun `Station listed as nearby and recent is the same station`() {
    val sut = makeSUT()

    val nearby = sut.nearbyStations().single { it.name == "Alameda" }
    val recent = sut.recentStations().single { it.name == "Alameda" }

    assertEquals(nearby, recent)
  }

  @Test
  fun `Stations deliver the sample station detail`() {
    val sut = makeSUT()

    val details = (sut.nearbyStations() + sut.recentStations()).map { it.detail }.toSet()

    assertEquals(setOf("Estación de ejemplo"), details)
  }

  private fun makeSUT(): StationCatalog = SampleStationCatalog()
}
