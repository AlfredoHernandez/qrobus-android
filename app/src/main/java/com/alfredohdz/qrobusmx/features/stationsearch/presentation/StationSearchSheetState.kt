package com.alfredohdz.qrobusmx.features.stationsearch.presentation

enum class SheetDetent { Collapsed, Medium, Expanded }

data class StationSearchSheetState(
  val detent: SheetDetent = SheetDetent.Collapsed,
  val query: String = "",
  val isSearching: Boolean = false,
  val detentBeforeSearch: SheetDetent = SheetDetent.Collapsed,
) {
  fun beginSearch(): StationSearchSheetState = copy(
    detent = SheetDetent.Expanded,
    isSearching = true,
    detentBeforeSearch = if (isSearching) detentBeforeSearch else detent,
  )

  fun cancelSearch(): StationSearchSheetState =
    if (isSearching) endSearch().copy(detent = detentBeforeSearch) else this

  fun onDetentChanged(newDetent: SheetDetent): StationSearchSheetState {
    val moved = copy(detent = newDetent)
    return if (isSearching && newDetent != SheetDetent.Expanded) moved.endSearch() else moved
  }

  fun onQueryChanged(query: String): StationSearchSheetState = copy(query = query)

  private fun endSearch() = copy(isSearching = false, query = "")
}
