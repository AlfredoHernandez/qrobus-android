package com.alfredohdz.qrobusmx.features.map

import com.alfredohdz.qrobusmx.features.map.presentation.MapCamera
import com.alfredohdz.qrobusmx.features.map.presentation.MapRegion

class MapCameraSpy : MapCamera {
  private val _requestedRegions = mutableListOf<MapRegion>()
  val requestedRegions: List<MapRegion> get() = _requestedRegions.toList()

  override suspend fun animateTo(region: MapRegion) {
    _requestedRegions.add(region)
  }
}
