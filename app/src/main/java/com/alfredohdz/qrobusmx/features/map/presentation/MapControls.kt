package com.alfredohdz.qrobusmx.features.map.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alfredohdz.qrobusmx.R

@Composable
fun MapControls(
  bearing: Float,
  onRecenter: () -> Unit,
  onCenterOnAqueduct: () -> Unit,
  onFaceNorth: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    MapButton(Icons.Filled.CenterFocusStrong, stringResource(R.string.map_recenter), onRecenter)
    MapButton(Icons.Filled.AccountBalance, stringResource(R.string.map_aqueduct), onCenterOnAqueduct)
    AnimatedVisibility(visible = isCompassVisible(bearing)) {
      MapButton(
        icon = Icons.Filled.Navigation,
        label = stringResource(R.string.map_compass),
        onClick = onFaceNorth,
        iconModifier = Modifier.rotate(-bearing),
      )
    }
  }
}

@Composable
private fun MapButton(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
  iconModifier: Modifier = Modifier,
) {
  SmallFloatingActionButton(
    onClick = onClick,
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor = MaterialTheme.colorScheme.primary,
  ) {
    Icon(imageVector = icon, contentDescription = label, modifier = iconModifier)
  }
}
