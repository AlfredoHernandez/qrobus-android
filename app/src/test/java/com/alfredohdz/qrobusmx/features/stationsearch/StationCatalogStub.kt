package com.alfredohdz.qrobusmx.features.stationsearch

import com.alfredohdz.qrobusmx.features.stationsearch.domain.Station
import com.alfredohdz.qrobusmx.features.stationsearch.domain.StationCatalog

internal class StationCatalogStub(
  private val nearby: List<Station>,
  private val recent: List<Station>,
) : StationCatalog {
  override fun nearbyStations(): List<Station> = nearby
  override fun recentStations(): List<Station> = recent
}
