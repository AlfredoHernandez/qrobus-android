package com.alfredohdz.qrobusmx.features.map.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import com.alfredohdz.qrobusmx.features.map.presentation.regions.queretaroDowntown
import com.google.maps.android.compose.ComposeMapColorScheme
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.launch

@Composable
fun QueretaroMapView(bottomInset: Dp, modifier: Modifier = Modifier) {
  BoxWithConstraints(modifier.fillMaxSize()) {
    val layoutDirection = LocalLayoutDirection.current
    // Without the keyboard inset, so the map stays still while the keyboard is open.
    val safeArea = WindowInsets.systemBars.union(WindowInsets.displayCutout).asPaddingValues()
    val mapPadding = PaddingValues(
      start = safeArea.calculateStartPadding(layoutDirection),
      top = safeArea.calculateTopPadding(),
      end = safeArea.calculateEndPadding(layoutDirection),
      bottom = safeArea.calculateBottomPadding() + bottomInset,
    )
    val viewport by rememberUpdatedState(
      DpSize(
        width = maxWidth - mapPadding.calculateStartPadding(layoutDirection) -
          mapPadding.calculateEndPadding(layoutDirection),
        height = maxHeight - mapPadding.calculateTopPadding() - mapPadding.calculateBottomPadding(),
      )
    )
    val cameraPositionState = rememberCameraPositionState {
      position = queretaroDowntown.toCameraPosition(viewport)
    }
    val mapCamera = remember(cameraPositionState) { GoogleMapCamera(cameraPositionState) { viewport } }
    val downtownCamera = remember(mapCamera) { DowntownMapCamera(mapCamera) }
    val bearing by remember(cameraPositionState) {
      derivedStateOf { cameraPositionState.position.bearing }
    }
    val scope = rememberCoroutineScope()

    GoogleMap(
      modifier = Modifier.fillMaxSize(),
      cameraPositionState = cameraPositionState,
      contentPadding = mapPadding,
      mapColorScheme = ComposeMapColorScheme.FOLLOW_SYSTEM,
      uiSettings = MapUiSettings(
        compassEnabled = false,
        indoorLevelPickerEnabled = false,
        mapToolbarEnabled = false,
        myLocationButtonEnabled = false,
        zoomControlsEnabled = false,
      ),
    )
    Box(Modifier.fillMaxSize()) {
      MapControls(
        bearing = bearing,
        onRecenter = { scope.launch { downtownCamera.recenter() } },
        onCenterOnAqueduct = { scope.launch { downtownCamera.centerOnAqueduct() } },
        onFaceNorth = { scope.launch { mapCamera.faceNorth() } },
        modifier = Modifier.align(Alignment.TopEnd),
      )
    }
  }
}
