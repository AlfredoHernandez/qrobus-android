package com.alfredohdz.qrobusmx.features.stationsearch.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.alfredohdz.qrobusmx.R

@Composable
internal fun StationSearchHeader(
  query: String,
  onQueryChange: (String) -> Unit,
  isSearching: Boolean,
  onSearchFieldFocused: () -> Unit,
  onCancel: () -> Unit,
) {
  Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
    DragHandle()
    Row(
      modifier = Modifier.padding(start = 16.dp, end = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SearchField(query, onQueryChange, onSearchFieldFocused, Modifier.weight(1f))
      if (isSearching) {
        IconButton(onClick = onCancel) {
          Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.search_cancel))
        }
      } else {
        IconButton(onClick = {}) {
          Icon(
            Icons.Filled.AccountCircle,
            contentDescription = stringResource(R.string.profile),
            modifier = Modifier.size(36.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun DragHandle() {
  Box(
    Modifier
      .padding(vertical = 10.dp)
      .size(width = 32.dp, height = 4.dp)
      .background(MaterialTheme.colorScheme.onSurfaceVariant, CircleShape)
  )
}

@Composable
private fun SearchField(
  query: String,
  onQueryChange: (String) -> Unit,
  onFocused: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val keyboard = LocalSoftwareKeyboardController.current
  TextField(
    value = query,
    onValueChange = onQueryChange,
    modifier = modifier.onFocusChanged { if (it.isFocused) onFocused() },
    placeholder = { Text(stringResource(R.string.search_station)) },
    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
    singleLine = true,
    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
    shape = CircleShape,
    colors = TextFieldDefaults.colors(
      focusedIndicatorColor = Color.Transparent,
      unfocusedIndicatorColor = Color.Transparent,
    ),
  )
}
