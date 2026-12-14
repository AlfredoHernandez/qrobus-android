package com.alfredohdz.qrobusmx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.alfredohdz.qrobusmx.features.map.presentation.QueretaroMapView
import com.alfredohdz.qrobusmx.features.stationsearch.domain.StationCatalog
import com.alfredohdz.qrobusmx.features.stationsearch.domain.StationSearch
import com.alfredohdz.qrobusmx.features.stationsearch.presentation.StationSearchSheet
import com.alfredohdz.qrobusmx.features.stationsearch.presentation.StationSearchSheetCollapsedHeight

@Composable
fun QrobusApp(stationCatalog: StationCatalog, stationSearch: StationSearch) {
  Box(Modifier.fillMaxSize()) {
    QueretaroMapView(bottomInset = StationSearchSheetCollapsedHeight)
    StationSearchSheet(catalog = stationCatalog, search = stationSearch)
  }
}
