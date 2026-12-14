package com.alfredohdz.qrobusmx.features.stationsearch.presentation

import com.alfredohdz.qrobusmx.features.stationsearch.domain.Station
import com.alfredohdz.qrobusmx.features.stationsearch.domain.StationSearch

sealed interface SearchListing {
  data class Recent(val stations: List<Station>) : SearchListing
  data class Matches(val stations: List<Station>) : SearchListing
  data object NoMatches : SearchListing
}

fun StationSearch.listing(query: String): SearchListing {
  val stations = results(query)
  return when {
    isEmptyQuery(query) -> SearchListing.Recent(stations)
    stations.isEmpty() -> SearchListing.NoMatches
    else -> SearchListing.Matches(stations)
  }
}
