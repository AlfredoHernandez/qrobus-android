package com.alfredohdz.qrobusmx.features.stationsearch.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alfredohdz.qrobusmx.R

@Composable
internal fun NoResultsSection(title: String) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SectionTitle(title)
    Text(
      text = stringResource(R.string.search_no_results),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
