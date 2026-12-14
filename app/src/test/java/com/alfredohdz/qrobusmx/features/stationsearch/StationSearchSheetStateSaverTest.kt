package com.alfredohdz.qrobusmx.features.stationsearch

import androidx.compose.runtime.saveable.SaverScope
import com.alfredohdz.qrobusmx.features.stationsearch.presentation.SheetDetent
import com.alfredohdz.qrobusmx.features.stationsearch.presentation.StationSearchSheetState
import com.alfredohdz.qrobusmx.features.stationsearch.presentation.StationSearchSheetStateSaver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class StationSearchSheetStateSaverTest {

  @Test
  fun `Saver restores a searching state with its query and detent before search`() {
    val state = StationSearchSheetState(
      detent = SheetDetent.Expanded,
      query = "any query",
      isSearching = true,
      detentBeforeSearch = SheetDetent.Medium,
    )

    val restored = saveAndRestore(state)

    assertEquals(state, restored)
  }

  @Test
  fun `Saver restores the selected station id`() {
    val state = StationSearchSheetState(
      detent = SheetDetent.Expanded,
      query = "any query",
      isSearching = true,
      detentBeforeSearch = SheetDetent.Medium,
      selectedStationId = "any-station-id",
    )

    val restored = saveAndRestore(state)

    assertEquals(state, restored)
  }

  private fun saveAndRestore(state: StationSearchSheetState): StationSearchSheetState? {
    val saved = with(StationSearchSheetStateSaver) { SaverScope { true }.save(state) }
    assertNotNull(saved)
    return StationSearchSheetStateSaver.restore(requireNotNull(saved))
  }
}
