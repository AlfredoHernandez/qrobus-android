package com.alfredohdz.qrobusmx.features.stationsearch.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.alfredohdz.qrobusmx.features.stationsearch.domain.Station

@Composable
internal fun StationListSection(title: String, stations: List<Station>, onStationClick: (Station) -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SectionTitle(title)
    Card(
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
    ) {
      stations.forEachIndexed { index, station ->
        if (index > 0) HorizontalDivider(Modifier.padding(start = 72.dp))
        StationRow(station, onClick = { onStationClick(station) })
      }
    }
  }
}

@Composable
private fun StationRow(station: Station, onClick: () -> Unit) {
  ListItem(
    headlineContent = { Text(station.name) },
    supportingContent = { Text(station.detail) },
    leadingContent = { StationIcon() },
    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    modifier = Modifier.clickable(role = Role.Button, onClick = onClick),
  )
}

@Composable
private fun StationIcon() {
  Box(
    modifier = Modifier
      .size(40.dp)
      .background(MaterialTheme.colorScheme.primary, CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    Icon(Icons.Filled.DirectionsBus, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
  }
}
