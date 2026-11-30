package com.alfredohdz.qrobusmx.features.stationsearch.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.alfredohdz.qrobusmx.R

@Composable
internal fun StationShortcutsSection() {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SectionTitle(stringResource(R.string.favorites))
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
      Shortcut(R.string.shortcut_home, Icons.Filled.Home)
      Shortcut(R.string.shortcut_work, Icons.Filled.Work)
      Shortcut(R.string.shortcut_add, Icons.Filled.Add)
    }
  }
}

@Composable
private fun Shortcut(@StringRes title: Int, icon: ImageVector) {
  Column(
    modifier = Modifier
      .clip(MaterialTheme.shapes.medium)
      .clickable(role = Role.Button) {}
      .padding(4.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier = Modifier
        .size(60.dp)
        .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
    }
    Text(stringResource(title), style = MaterialTheme.typography.labelMedium)
  }
}
