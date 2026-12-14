package com.alfredohdz.qrobusmx.features.stationsearch.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.alfredohdz.qrobusmx.R
import com.alfredohdz.qrobusmx.features.stationsearch.domain.Station
import com.alfredohdz.qrobusmx.features.stationsearch.domain.StationCatalog
import com.alfredohdz.qrobusmx.features.stationsearch.domain.StationSearch
import com.alfredohdz.qrobusmx.features.stationsearch.presentation.components.NoResultsSection
import com.alfredohdz.qrobusmx.features.stationsearch.presentation.components.StationListSection
import com.alfredohdz.qrobusmx.features.stationsearch.presentation.components.StationSearchHeader
import com.alfredohdz.qrobusmx.features.stationsearch.presentation.components.StationShortcutsSection

val StationSearchSheetCollapsedHeight = 80.dp

@Composable
fun StationSearchSheet(catalog: StationCatalog, search: StationSearch, modifier: Modifier = Modifier) {
  var state by rememberSaveable(stateSaver = StationSearchSheetStateSaver) {
    mutableStateOf(StationSearchSheetState())
  }
  val focusManager = LocalFocusManager.current

  LaunchedEffect(state.isSearching) {
    if (!state.isSearching) focusManager.clearFocus()
  }
  BackHandler(enabled = state.detent != SheetDetent.Collapsed) {
    state = if (state.isSearching) {
      state.cancelSearch()
    } else {
      state.onDetentChanged(SheetDetent.Collapsed)
    }
  }

  ThreeDetentSheet(
    detent = state.detent,
    onDetentSettled = { state = state.onDetentChanged(it) },
    collapsedHeight = StationSearchSheetCollapsedHeight,
    modifier = modifier,
  ) {
    StationSearchHeader(
      query = state.query,
      onQueryChange = { state = state.onQueryChanged(it) },
      isSearching = state.isSearching,
      onSearchFieldFocused = { state = state.beginSearch() },
      onCancel = { state = state.cancelSearch() },
    )
    StationSearchContent(
      catalog = catalog,
      search = search,
      state = state,
      onStationClick = { state = state.onStationSelected(it) },
    )
  }
}

@Composable
private fun StationSearchContent(
  catalog: StationCatalog,
  search: StationSearch,
  state: StationSearchSheetState,
  onStationClick: (Station) -> Unit,
) {
  val isHidden = state.detent == SheetDetent.Collapsed
  val alpha by animateFloatAsState(if (isHidden) 0f else 1f, label = "contentAlpha")

  Column(
    modifier = Modifier
      .fillMaxSize()
      .alpha(alpha)
      .then(if (isHidden) Modifier.clearAndSetSemantics {} else Modifier)
      .verticalScroll(rememberScrollState())
      .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(24.dp),
  ) {
    if (state.isSearching) {
      when (val listing = remember(search, state.query) { search.listing(state.query) }) {
        is SearchListing.Recent ->
          StationListSection(stringResource(R.string.stations_recent), listing.stations, onStationClick)
        is SearchListing.Matches ->
          StationListSection(stringResource(R.string.search_results), listing.stations, onStationClick)
        SearchListing.NoMatches -> NoResultsSection(stringResource(R.string.search_results))
      }
    } else {
      StationShortcutsSection()
      StationListSection(stringResource(R.string.stations_nearby), catalog.nearbyStations(), onStationClick)
    }
  }
}
