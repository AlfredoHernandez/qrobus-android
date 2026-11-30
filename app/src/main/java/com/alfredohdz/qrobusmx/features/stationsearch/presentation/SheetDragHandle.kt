package com.alfredohdz.qrobusmx.features.stationsearch.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.alfredohdz.qrobusmx.R

/** Its expand and collapse actions are how accessibility services move the sheet. */
@Composable
internal fun SheetDragHandle(
  detent: SheetDetent,
  onDetentRequested: (SheetDetent) -> Unit,
  modifier: Modifier = Modifier,
) {
  val description = stringResource(R.string.sheet_handle)
  val higher = SheetDetent.entries.getOrNull(detent.ordinal + 1)
  val lower = SheetDetent.entries.getOrNull(detent.ordinal - 1)
  Box(
    modifier = modifier
      .size(width = 48.dp, height = 24.dp)
      .semantics {
        contentDescription = description
        if (higher != null) {
          expand {
            onDetentRequested(higher)
            true
          }
        }
        if (lower != null) {
          collapse {
            onDetentRequested(lower)
            true
          }
        }
      },
    contentAlignment = Alignment.Center,
  ) {
    Box(
      Modifier
        .size(width = 32.dp, height = 4.dp)
        .background(MaterialTheme.colorScheme.onSurfaceVariant, CircleShape)
    )
  }
}
