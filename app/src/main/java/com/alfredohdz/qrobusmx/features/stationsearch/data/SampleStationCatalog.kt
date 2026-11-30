package com.alfredohdz.qrobusmx.features.stationsearch.data

import com.alfredohdz.qrobusmx.features.stationsearch.domain.Station
import com.alfredohdz.qrobusmx.features.stationsearch.domain.StationCatalog

class SampleStationCatalog : StationCatalog {
  override fun nearbyStations(): List<Station> = listOf(
    sample(id = "alameda", name = "Alameda"),
    sample(id = "plaza-de-armas", name = "Plaza de Armas"),
    sample(id = "acueducto", name = "Acueducto"),
  )

  override fun recentStations(): List<Station> = listOf(
    sample(id = "cerro-de-las-campanas", name = "Cerro de las Campanas"),
    sample(id = "alameda", name = "Alameda"),
  )

  private fun sample(id: String, name: String) = Station(id = id, name = name, detail = "Estación de ejemplo")
}
