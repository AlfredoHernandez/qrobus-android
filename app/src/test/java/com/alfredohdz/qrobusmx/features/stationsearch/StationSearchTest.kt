package com.alfredohdz.qrobusmx.features.stationsearch

import com.alfredohdz.qrobusmx.features.stationsearch.domain.Station
import com.alfredohdz.qrobusmx.features.stationsearch.domain.StationCatalog
import com.alfredohdz.qrobusmx.features.stationsearch.domain.StationSearch
import org.junit.Assert.assertEquals
import org.junit.Test

class StationSearchTest {

  @Test
  fun `Results delivers the recent stations in order on empty query`() {
    val sut = makeSUT(
      nearby = listOf(station("1", "Alameda")),
      recent = listOf(station("2", "Acueducto"), station("3", "Cerro de las Campanas")),
    )

    val names = sut.results("").map { it.name }

    assertEquals(listOf("Acueducto", "Cerro de las Campanas"), names)
  }

  @Test
  fun `Results delivers the recent stations in order on query with only spaces`() {
    val sut = makeSUT(
      nearby = listOf(station("1", "Alameda")),
      recent = listOf(station("2", "Acueducto"), station("3", "Cerro de las Campanas")),
    )

    val names = sut.results("   ").map { it.name }

    assertEquals(listOf("Acueducto", "Cerro de las Campanas"), names)
  }

  @Test
  fun `Results delivers only the stations whose name contains the query`() {
    val sut = makeSUT(
      nearby = listOf(station("1", "Alameda"), station("2", "Plaza de Armas")),
      recent = listOf(station("3", "Acueducto")),
    )

    val names = sut.results("plaza").map { it.name }

    assertEquals(listOf("Plaza de Armas"), names)
  }

  @Test
  fun `Results delivers nearby matches before recent matches`() {
    val sut = makeSUT(
      nearby = listOf(station("1", "Plaza Norte")),
      recent = listOf(station("2", "Plaza Sur")),
    )

    val names = sut.results("plaza").map { it.name }

    assertEquals(listOf("Plaza Norte", "Plaza Sur"), names)
  }

  @Test
  fun `Results delivers a station once when it is nearby and recent`() {
    val alameda = station("1", "Alameda")
    val sut = makeSUT(nearby = listOf(alameda), recent = listOf(alameda))

    val ids = sut.results("alameda").map { it.id }

    assertEquals(listOf("1"), ids)
  }

  @Test
  fun `Results matches the query in the middle of the name`() {
    val sut = makeSUT(nearby = listOf(station("1", "Plaza de Armas")))

    val names = sut.results("armas").map { it.name }

    assertEquals(listOf("Plaza de Armas"), names)
  }

  @Test
  fun `Results ignores case when matching`() {
    val sut = makeSUT(nearby = listOf(station("1", "Plaza de Armas")))

    val names = sut.results("PLAZA").map { it.name }

    assertEquals(listOf("Plaza de Armas"), names)
  }

  @Test
  fun `Results matches a query without accents to a name with accents`() {
    val sut = makeSUT(nearby = listOf(station("1", "Estación Centro")))

    val names = sut.results("estacion").map { it.name }

    assertEquals(listOf("Estación Centro"), names)
  }

  @Test
  fun `Results matches a query with accents to a name without accents`() {
    val sut = makeSUT(nearby = listOf(station("1", "Jose Maria")))

    val names = sut.results("José").map { it.name }

    assertEquals(listOf("Jose Maria"), names)
  }

  @Test
  fun `Results ignores spaces at the start and end of the query`() {
    val sut = makeSUT(nearby = listOf(station("1", "Alameda")))

    val names = sut.results("  alameda ").map { it.name }

    assertEquals(listOf("Alameda"), names)
  }

  @Test
  fun `Results delivers an empty list when no station matches the query`() {
    val sut = makeSUT(
      nearby = listOf(station("1", "Alameda")),
      recent = listOf(station("2", "Acueducto")),
    )

    val results = sut.results("zzz")

    assertEquals(emptyList<Station>(), results)
  }

  private fun makeSUT(
    nearby: List<Station> = emptyList(),
    recent: List<Station> = emptyList(),
  ): StationSearch = StationSearch(catalog = StationCatalogStub(nearby, recent))

  private fun station(id: String, name: String): Station =
    Station(id = id, name = name, detail = "Estación de ejemplo")

  private class StationCatalogStub(
    private val nearby: List<Station>,
    private val recent: List<Station>,
  ) : StationCatalog {
    override fun nearbyStations(): List<Station> = nearby
    override fun recentStations(): List<Station> = recent
  }
}
