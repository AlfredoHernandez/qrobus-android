package com.alfredohdz.qrobusmx.features.stationsearch.domain

interface StationCatalog {
  fun nearbyStations(): List<Station>
  fun recentStations(): List<Station>
}
