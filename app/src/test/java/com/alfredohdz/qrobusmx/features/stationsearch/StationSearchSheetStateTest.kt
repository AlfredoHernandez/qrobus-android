package com.alfredohdz.qrobusmx.features.stationsearch

import com.alfredohdz.qrobusmx.features.stationsearch.domain.Station
import com.alfredohdz.qrobusmx.features.stationsearch.presentation.SheetDetent
import com.alfredohdz.qrobusmx.features.stationsearch.presentation.StationSearchSheetState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StationSearchSheetStateTest {

  @Test
  fun `Sheet starts collapsed with an empty query and without searching`() {
    val sut = StationSearchSheetState()

    assertEquals(SheetDetent.Collapsed, sut.detent)
    assertEquals("", sut.query)
    assertFalse(sut.isSearching)
  }

  @Test
  fun `Sheet offers the collapsed, medium and expanded detents`() {
    assertEquals(
      listOf(SheetDetent.Collapsed, SheetDetent.Medium, SheetDetent.Expanded),
      SheetDetent.entries.toList(),
    )
  }

  @Test
  fun `Begin search starts searching on the expanded detent`() {
    val sut = StationSearchSheetState().beginSearch()

    assertTrue(sut.isSearching)
    assertEquals(SheetDetent.Expanded, sut.detent)
  }

  @Test
  fun `Cancel search restores the collapsed detent the sheet had before searching`() {
    val sut = makeSUT(SheetDetent.Collapsed).beginSearch().cancelSearch()

    assertEquals(SheetDetent.Collapsed, sut.detent)
  }

  @Test
  fun `Cancel search restores the medium detent the sheet had before searching`() {
    val sut = makeSUT(SheetDetent.Medium).beginSearch().cancelSearch()

    assertEquals(SheetDetent.Medium, sut.detent)
  }

  @Test
  fun `Cancel search restores the expanded detent the sheet had before searching`() {
    val sut = makeSUT(SheetDetent.Expanded).beginSearch().cancelSearch()

    assertEquals(SheetDetent.Expanded, sut.detent)
  }

  @Test
  fun `Cancel search stops searching and clears the query`() {
    val sut = makeSearchingSUT(query = "any query").cancelSearch()

    assertFalse(sut.isSearching)
    assertEquals("", sut.query)
  }

  @Test
  fun `Begin search while searching keeps the first remembered detent`() {
    val sut = makeSUT(SheetDetent.Medium)
      .beginSearch()
      .beginSearch()
      .cancelSearch()

    assertEquals(SheetDetent.Medium, sut.detent)
  }

  @Test
  fun `Begin search again after cancelling remembers the new detent`() {
    val sut = makeSearchingSUT()
      .cancelSearch()
      .onDetentChanged(SheetDetent.Medium)
      .beginSearch()
      .cancelSearch()

    assertEquals(SheetDetent.Medium, sut.detent)
  }

  @Test
  fun `Cancel search without searching changes nothing`() {
    val initial = makeSUT(SheetDetent.Medium).onQueryChanged("any query")

    val sut = initial.cancelSearch()

    assertEquals(initial, sut)
  }

  @Test
  fun `Detent change to collapsed while searching ends the search and keeps the new detent`() {
    val sut = makeSearchingSUT(query = "any query").onDetentChanged(SheetDetent.Collapsed)

    assertFalse(sut.isSearching)
    assertEquals("", sut.query)
    assertEquals(SheetDetent.Collapsed, sut.detent)
  }

  @Test
  fun `Detent change to medium while searching ends the search and keeps the new detent`() {
    val sut = makeSearchingSUT(query = "any query").onDetentChanged(SheetDetent.Medium)

    assertFalse(sut.isSearching)
    assertEquals("", sut.query)
    assertEquals(SheetDetent.Medium, sut.detent)
  }

  @Test
  fun `Detent change to expanded while searching keeps the search`() {
    val sut = makeSearchingSUT(query = "any query").onDetentChanged(SheetDetent.Expanded)

    assertTrue(sut.isSearching)
    assertEquals("any query", sut.query)
    assertEquals(SheetDetent.Expanded, sut.detent)
  }

  @Test
  fun `Detent change without searching only sets the new detent`() {
    val sut = makeSUT(SheetDetent.Medium)
      .onQueryChanged("any query")
      .onDetentChanged(SheetDetent.Collapsed)

    assertEquals(SheetDetent.Collapsed, sut.detent)
    assertEquals("any query", sut.query)
    assertFalse(sut.isSearching)
  }

  @Test
  fun `Cancel search after the sheet was dragged down keeps the dragged detent`() {
    val sut = makeSearchingSUT()
      .onDetentChanged(SheetDetent.Medium)
      .cancelSearch()

    assertEquals(SheetDetent.Medium, sut.detent)
  }

  @Test
  fun `Query change updates only the query`() {
    val initial = makeSearchingSUT()

    val sut = initial.onQueryChanged("any query")

    assertEquals(initial.copy(query = "any query"), sut)
  }

  @Test
  fun `Sheet starts without a selected station`() {
    val sut = StationSearchSheetState()

    assertNull(sut.selectedStationId)
  }

  @Test
  fun `Station selection stores its id as the selected station`() {
    val sut = makeSUT(SheetDetent.Medium).onStationSelected(anyStation(id = "station-1"))

    assertEquals("station-1", sut.selectedStationId)
  }

  @Test
  fun `Station selection while searching ends the search and clears the query`() {
    val sut = makeSearchingSUT(query = "any query").onStationSelected(anyStation())

    assertFalse(sut.isSearching)
    assertEquals("", sut.query)
  }

  @Test
  fun `Station selection while searching moves the sheet to the medium detent`() {
    val sut = makeSearchingSUT().onStationSelected(anyStation())

    assertEquals(SheetDetent.Medium, sut.detent)
  }

  @Test
  fun `Station selection from the expanded detent without a search moves the sheet to the medium detent`() {
    val sut = makeSUT(SheetDetent.Expanded).onStationSelected(anyStation())

    assertEquals(SheetDetent.Medium, sut.detent)
  }

  @Test
  fun `Station selection replaces the previously selected station`() {
    val sut = makeSUT(SheetDetent.Medium)
      .onStationSelected(anyStation(id = "station-1"))
      .onStationSelected(anyStation(id = "station-2"))

    assertEquals("station-2", sut.selectedStationId)
  }

  private fun makeSUT(detent: SheetDetent): StationSearchSheetState =
    StationSearchSheetState(detent = detent)

  private fun makeSearchingSUT(query: String = ""): StationSearchSheetState =
    StationSearchSheetState().beginSearch().onQueryChanged(query)

  private fun anyStation(id: String = "any-id"): Station =
    Station(id = id, name = "any name", detail = "any detail")
}
