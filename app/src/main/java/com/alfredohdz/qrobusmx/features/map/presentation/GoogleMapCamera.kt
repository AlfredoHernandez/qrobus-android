package com.alfredohdz.qrobusmx.features.map.presentation

import androidx.compose.ui.unit.DpSize
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.CameraPositionState

fun MapRegion.toCameraPosition(viewport: DpSize): CameraPosition =
  CameraPosition.fromLatLngZoom(center, zoomToFit(viewport.width.value, viewport.height.value))

class GoogleMapCamera(
  private val cameraPositionState: CameraPositionState,
  private val viewport: () -> DpSize,
) : MapCamera {
  override suspend fun animateTo(region: MapRegion) {
    cameraPositionState.animate(CameraUpdateFactory.newCameraPosition(region.toCameraPosition(viewport())))
  }

  suspend fun faceNorth() {
    val northUp = CameraPosition.Builder(cameraPositionState.position).bearing(0f).build()
    cameraPositionState.animate(CameraUpdateFactory.newCameraPosition(northUp))
  }
}
