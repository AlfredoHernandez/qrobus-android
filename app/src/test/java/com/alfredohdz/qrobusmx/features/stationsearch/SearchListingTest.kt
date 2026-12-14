package com.alfredohdz.qrobusmx.features.stationsearch

import com.alfredohdz.qrobusmx.features.stationsearch.domain.Station
import com.alfredohdz.qrobusmx.features.stationsearch.domain.StationSearch
import com.alfredohdz.qrobusmx.features.stationsearch.presentation.SearchListing
import com.alfredohdz.qrobusmx.features.stationsearch.presentation.listing
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchListingTest {

  @Test
  fun `Listing delivers the recent stations in order on empty query`() {
    val sut = makeSUT(
      nearby = listOf(station("1", "Alameda")),
      recent = listOf(station("2", "Acueducto"), station("3", "Cerro de las Campanas")),
    )

    val listing = sut.listing("")

    assertEquals(
      SearchListing.Recent(listOf(station("2", "Acueducto"), station("3", "Cerro de las Campanas"))),
      listing,
    )
  }

  @Test
  fun `Listing delivers the recent stations on query with only spaces`() {
    val sut = makeSUT(
      nearby = listOf(station("1", "Alameda")),
      recent = listOf(station("2", "Acueducto")),
    )

    val listing = sut.listing("   ")

    assertEquals(SearchListing.Recent(listOf(station("2", "Acueducto"))), listing)
  }

  @Test
  fun `Listing delivers the recent stations on query with only accent marks`() {
    val sut = makeSUT(
      nearby = listOf(station("1", "Alameda")),
      recent = listOf(station("2", "Acueducto")),
    )

    val listing = sut.listing("\u0301")

    assertEquals(SearchListing.Recent(listOf(station("2", "Acueducto"))), listing)
  }

  @Test
  fun `Listing delivers the matching stations on query with matches`() {
    val sut = makeSUT(
      nearby = listOf(station("1", "Alameda"), station("2", "Plaza de Armas")),
      recent = listOf(station("3", "Acueducto")),
    )

    val listing = sut.listing("plaza")

    assertEquals(SearchListing.Matches(listOf(station("2", "Plaza de Armas"))), listing)
  }

  @Test
  fun `Listing delivers no matches on query that matches no station`() {
    val sut = makeSUT(
      nearby = listOf(station("1", "Alameda")),
      recent = listOf(station("2", "Acueducto")),
    )

    val listing = sut.listing("zzz")

    assertEquals(SearchListing.NoMatches, listing)
  }

  private fun makeSUT(
    nearby: List<Station> = emptyList(),
    recent: List<Station> = emptyList(),
  ): StationSearch = StationSearch(catalog = StationCatalogStub(nearby, recent))

  private fun station(id: String, name: String): Station =
    Station(id = id, name = name, detail = "Estación de ejemplo")
}
