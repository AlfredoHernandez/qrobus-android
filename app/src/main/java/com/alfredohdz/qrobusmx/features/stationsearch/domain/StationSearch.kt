package com.alfredohdz.qrobusmx.features.stationsearch.domain

import java.text.Normalizer

class StationSearch(private val catalog: StationCatalog) {
  fun results(query: String): List<Station> {
    val term = query.searchable()
    if (term.isEmpty()) return catalog.recentStations()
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
