package com.alfredohdz.qrobusmx.features.map.presentation

import com.alfredohdz.qrobusmx.features.map.presentation.regions.queretaroAqueduct
import com.alfredohdz.qrobusmx.features.map.presentation.regions.queretaroDowntown

interface MapCamera {
  suspend fun animateTo(region: MapRegion)
}

class DowntownMapCamera(private val camera: MapCamera) {
  companion object {
    val initialRegion: MapRegion = queretaroDowntown
  }

  suspend fun recenter() = camera.animateTo(queretaroDowntown)

  suspend fun centerOnAqueduct() = camera.animateTo(queretaroAqueduct)
}
