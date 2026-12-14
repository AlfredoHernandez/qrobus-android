package com.alfredohdz.qrobusmx.features.stationsearch.presentation

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver

val StationSearchSheetStateSaver: Saver<StationSearchSheetState, Any> = listSaver(
  save = { listOf(it.detent.name, it.query, it.isSearching, it.detentBeforeSearch.name, it.selectedStationId) },
  restore = {
    StationSearchSheetState(
      detent = SheetDetent.valueOf(it[0] as String),
      query = it[1] as String,
      isSearching = it[2] as Boolean,
      detentBeforeSearch = SheetDetent.valueOf(it[3] as String),
      selectedStationId = it[4] as String?,
    )
  },
)
