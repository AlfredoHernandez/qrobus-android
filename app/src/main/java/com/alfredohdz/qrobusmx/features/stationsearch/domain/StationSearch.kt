package com.alfredohdz.qrobusmx.features.stationsearch.domain

import java.text.Normalizer

class StationSearch(private val catalog: StationCatalog) {
  fun isEmptyQuery(query: String): Boolean = query.searchable().isEmpty()

  fun results(query: String): List<Station> {
    if (isEmptyQuery(query)) return catalog.recentStations()
    val term = query.searchable()
    return (catalog.nearbyStations() + catalog.recentStations())
      .distinctBy { it.id }
      .filter { it.name.searchable().contains(term) }
  }

  private fun String.searchable(): String =
    Normalizer.normalize(trim(), Normalizer.Form.NFD)
      .replace(COMBINING_MARKS, "")
      .lowercase()

  private companion object {
    val COMBINING_MARKS = Regex("\\p{Mn}+")
  }
}
