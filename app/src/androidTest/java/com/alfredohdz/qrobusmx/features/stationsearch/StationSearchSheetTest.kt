package com.alfredohdz.qrobusmx.features.stationsearch

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.AccessibilityAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.alfredohdz.qrobusmx.R
import com.alfredohdz.qrobusmx.features.stationsearch.data.SampleStationCatalog
import com.alfredohdz.qrobusmx.features.stationsearch.domain.StationSearch
import com.alfredohdz.qrobusmx.features.stationsearch.presentation.StationSearchSheet
import com.alfredohdz.qrobusmx.ui.theme.QrobusMXTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.sign

private const val SWIPE_DURATION_MILLIS = 600L
private const val COLLAPSED_TO_MEDIUM_SWIPE = -0.3f
private const val EXPANDED_TO_MEDIUM_SWIPE = 0.33f
private const val POSITION_TOLERANCE_PX = 2f
private const val MID_ANIMATION_MILLIS = 48L
private const val HOLD_MILLIS = 500L
private const val DRAG_CORRECTIONS = 3
private val HandleCenterAboveField = 12.dp

@RunWith(AndroidJUnit4::class)
class StationSearchSheetTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Before
  fun setUp() {
    composeRule.setContent {
      QrobusMXTheme {
        val catalog = SampleStationCatalog()
        StationSearchSheet(catalog = catalog, search = StationSearch(catalog))
      }
    }
    composeRule.waitForIdle()
  }

  @Test
  fun collapsedSheet_hidesContentAndShowsProfile() {
    assertCollapsedContent()
    assertTrue("Field top was ${searchFieldTop()}", searchFieldTop() > rootHeight() * 0.75f)
  }

  @Test
  fun searchFieldClick_expandsAndShowsRecentStationsAndCancel() {
    beginSearch()

    assertSearchingContent()
    searchField().assertIsFocused()
    assertExpanded()
  }

  @Test
  fun cancel_clearsTheQueryAndRemovesFocus() {
    beginSearch()
    searchField().performTextInput("Alameda centro")
    assertQuery("Alameda centro")

    cancelSearch()

    assertQuery("")
    searchField().assertIsNotFocused()
  }

  @Test
  fun typingAQuery_showsOnlyTheMatchingStations() {
    beginSearch()

    searchField().performTextInput("plaza")

    composeRule.onNodeWithText("Resultados").assertIsDisplayed()
    composeRule.onNodeWithText("Plaza de Armas").assertIsDisplayed()
    composeRule.onNodeWithText("Cerro de las Campanas").assertDoesNotExist()
    composeRule.onNodeWithText("Recientes").assertDoesNotExist()
  }

  @Test
  fun typingAQueryWithNoMatch_showsTheNoResultsMessageAndNoStations() {
    beginSearch()

    searchField().performTextInput("zzz")

    composeRule.onNodeWithText("Resultados").assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.search_no_results)).assertIsDisplayed()
    composeRule.onNodeWithText("Recientes").assertDoesNotExist()
    composeRule.onNodeWithText("Estación de ejemplo").assertDoesNotExist()
  }

  @Test
  fun clearButton_existsOnlyWhileTheQueryIsNotEmpty() {
    beginSearch()
    clearButton().assertDoesNotExist()

    searchField().performTextInput("Alameda centro")
    clearButton().assertIsDisplayed()

    clearQuery()
    clearButton().assertDoesNotExist()
  }

  @Test
  fun clearButton_emptiesTheQueryAndKeepsSearching() {
    beginSearch()
    searchField().performTextInput("Alameda centro")

    clearQuery()

    assertQuery("")
    assertSearchingContent()
    assertExpanded()
    searchField().assertIsFocused()
  }

  @Test
  fun cancel_afterSearchingFromCollapsed_returnsToHiddenContent() {
    val collapsedTop = searchFieldTop()
    beginSearch()

    cancelSearch()

    assertCollapsedContent()
    assertSearchFieldTop(collapsedTop)
  }

  @Test
  fun cancel_afterSearchingFromMedium_returnsToMediumWithFavorites() {
    swipeSheet(COLLAPSED_TO_MEDIUM_SWIPE)
    val mediumTop = assertMedium()
    beginSearch()
    assertExpanded()

    cancelSearch()

    assertMediumContent()
    assertSearchFieldTop(mediumTop)
  }

  @Test
  fun stationTapWhileSearching_endsTheSearchAndClearsQueryAndFocusAtMedium() {
    beginSearch()
    searchField().performTextInput("Plaza")

    composeRule.onNodeWithText("Plaza de Armas").performClick()
    composeRule.waitForIdle()

    assertQuery("")
    searchField().assertIsNotFocused()
    assertMedium()
    assertMediumContent()
  }

  @Test
  fun dragDownWhileSearching_endsTheSearchAndClearsQueryAndFocus() {
    beginSearch()
    searchField().performTextInput("any query")

    swipeSheet(EXPANDED_TO_MEDIUM_SWIPE)

    assertMedium()
    assertMediumContent()
    assertQuery("")
    searchField().assertIsNotFocused()
  }

  @Test
  fun systemBackWhileSearching_cancelsTheSearch() {
    val collapsedTop = searchFieldTop()
    beginSearch()
    searchField().performTextInput("any query")

    pressBack()

    assertCollapsedContent()
    assertQuery("")
    searchField().assertIsNotFocused()
    assertSearchFieldTop(collapsedTop)
  }

  @Test
  fun systemBackAtMedium_collapsesTheSheet() {
    val collapsedTop = searchFieldTop()
    swipeSheet(COLLAPSED_TO_MEDIUM_SWIPE)
    assertMedium()

    pressBack()

    assertCollapsedContent()
    assertSearchFieldTop(collapsedTop)
  }

  @Test
  fun dragBackToCollapsedWhileExpandingForSearch_endsTheSearch() {
    val collapsedTop = searchFieldTop()
    composeRule.mainClock.autoAdvance = false
    searchField().performClick()
    composeRule.mainClock.advanceTimeBy(MID_ANIMATION_MILLIS)
    assertCaughtBetween(upperTop = rootHeight() * 0.2f, lowerTop = collapsedTop)

    catchSheetAndReleaseAt(collapsedTop)
    resumeClock()

    assertSearchFieldTop(collapsedTop)
    assertCollapsedContent()
    searchField().assertIsNotFocused()
  }

  @Test
  fun dragBackToMediumWhileCollapsing_keepsMediumContent() {
    val collapsedTop = searchFieldTop()
    swipeSheet(COLLAPSED_TO_MEDIUM_SWIPE)
    val mediumTop = assertMedium()
    composeRule.mainClock.autoAdvance = false
    composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
    composeRule.mainClock.advanceTimeBy(MID_ANIMATION_MILLIS)
    assertCaughtBetween(upperTop = mediumTop, lowerTop = collapsedTop)

    catchSheetAndReleaseAt(mediumTop)
    resumeClock()

    assertSearchFieldTop(mediumTop)
    assertMediumContent()
  }

  @Test
  fun handleExpandAction_fromCollapsed_reachesMediumWithoutStartingSearch() {
    performHandleAction(SemanticsActions.Expand)

    assertMedium()
    assertMediumContent()
    searchField().assertIsNotFocused()
  }

  @Test
  fun handleExpandAction_fromMedium_reachesExpandedWithoutStartingSearch() {
    performHandleAction(SemanticsActions.Expand)

    performHandleAction(SemanticsActions.Expand)

    assertExpanded()
    assertMediumContent()
    searchField().assertIsNotFocused()
  }

  @Test
  fun handleCollapseAction_fromMedium_returnsToCollapsed() {
    val collapsedTop = searchFieldTop()
    swipeSheet(COLLAPSED_TO_MEDIUM_SWIPE)
    assertMedium()

    performHandleAction(SemanticsActions.Collapse)

    assertCollapsedContent()
    assertSearchFieldTop(collapsedTop)
  }

  @Test
  fun handleActions_matchTheCurrentDetent() {
    assertHandleActions(canExpand = true, canCollapse = false)

    performHandleAction(SemanticsActions.Expand)
    assertHandleActions(canExpand = true, canCollapse = true)

    performHandleAction(SemanticsActions.Expand)
    assertHandleActions(canExpand = false, canCollapse = true)
  }

  private fun handle() = composeRule.onNodeWithContentDescription("Panel de estaciones")

  private fun performHandleAction(action: SemanticsPropertyKey<AccessibilityAction<() -> Boolean>>) {
    handle().performSemanticsAction(action)
    composeRule.waitForIdle()
  }

  private fun assertHandleActions(canExpand: Boolean, canCollapse: Boolean) {
    handle()
      .assert(definedWhen(canExpand, SemanticsActions.Expand))
      .assert(definedWhen(canCollapse, SemanticsActions.Collapse))
  }

  private fun definedWhen(isDefined: Boolean, key: SemanticsPropertyKey<*>): SemanticsMatcher =
    if (isDefined) SemanticsMatcher.keyIsDefined(key) else SemanticsMatcher.keyNotDefined(key)

  private fun assertCaughtBetween(upperTop: Float, lowerTop: Float) {
    val top = searchFieldTop()
    assertTrue(
      "Sheet was not mid-animation, field top was $top",
      top > upperTop + POSITION_TOLERANCE_PX && top < lowerTop - POSITION_TOLERANCE_PX,
    )
  }

  /**
   * Grabs the sheet by its handle area while the clock is paused and holds it still before letting
   * go. The hold proves the running animation was cancelled and removes any fling velocity.
   */
  private fun catchSheetAndReleaseAt(targetFieldTop: Float) {
    val field = searchField().fetchSemanticsNode().boundsInRoot
    val handleOffset = with(composeRule.density) { HandleCenterAboveField.toPx() }
    val initialPull = sign(targetFieldTop - field.top) * viewConfigurationSlop() * 2
    composeRule.onRoot().performTouchInput {
      down(Offset(field.center.x, field.top - handleOffset))
      moveBy(Offset(0f, initialPull))
    }
    composeRule.mainClock.advanceTimeByFrame()
    repeat(DRAG_CORRECTIONS) {
      val remaining = targetFieldTop - searchFieldTop()
      composeRule.onRoot().performTouchInput { moveBy(Offset(0f, remaining)) }
      composeRule.mainClock.advanceTimeByFrame()
    }
    composeRule.mainClock.advanceTimeBy(HOLD_MILLIS)
    val heldTop = searchFieldTop()
    assertEquals("Held sheet", targetFieldTop, heldTop, viewConfigurationSlop() * 2)
    composeRule.onRoot().performTouchInput {
      advanceEventTime(HOLD_MILLIS)
      up()
    }
  }

  private fun viewConfigurationSlop(): Float =
    composeRule.onRoot().fetchSemanticsNode().layoutInfo.viewConfiguration.touchSlop

  private fun resumeClock() {
    composeRule.mainClock.autoAdvance = true
    composeRule.waitForIdle()
  }

  private fun searchField() = composeRule.onNode(hasSetTextAction())

  private fun beginSearch() {
    searchField().performClick()
    composeRule.waitForIdle()
  }

  private fun clearButton() = composeRule.onNodeWithContentDescription("Borrar búsqueda")

  private fun clearQuery() {
    clearButton().performClick()
    composeRule.waitForIdle()
  }

  private fun cancelSearch() {
    composeRule.onNodeWithContentDescription("Cancelar").performClick()
    composeRule.waitForIdle()
  }

  private fun pressBack() {
    composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
    composeRule.waitForIdle()
  }

  private fun swipeSheet(rootHeightFraction: Float) {
    val start = searchField().fetchSemanticsNode().boundsInRoot.center
    composeRule.onRoot().performTouchInput {
      swipe(
        start = start,
        end = start.copy(y = start.y + height * rootHeightFraction),
        durationMillis = SWIPE_DURATION_MILLIS,
      )
    }
    composeRule.waitForIdle()
  }

  private fun searchFieldTop(): Float = searchField().fetchSemanticsNode().boundsInRoot.top

  private fun rootHeight(): Int = composeRule.onRoot().fetchSemanticsNode().size.height

  private fun assertExpanded() {
    assertTrue("Field top was ${searchFieldTop()}", searchFieldTop() < rootHeight() * 0.2f)
  }

  private fun assertMedium(): Float {
    val top = searchFieldTop()
    assertTrue("Field top was $top", top > rootHeight() * 0.48f && top < rootHeight() * 0.6f)
    return top
  }

  private fun assertSearchFieldTop(expected: Float) {
    assertEquals(expected, searchFieldTop(), POSITION_TOLERANCE_PX)
  }

  private fun assertQuery(expected: String) {
    searchField().assert(
      SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString(expected))
    )
  }

  private fun assertCollapsedContent() {
    composeRule.onNodeWithText("Favoritos").assertDoesNotExist()
    composeRule.onNodeWithText("Estaciones cercanas").assertDoesNotExist()
    composeRule.onNodeWithText("Recientes").assertDoesNotExist()
    composeRule.onNodeWithContentDescription("Perfil").assertIsDisplayed()
    composeRule.onNodeWithContentDescription("Cancelar").assertDoesNotExist()
  }

  private fun assertMediumContent() {
    composeRule.onNodeWithText("Favoritos").assertIsDisplayed()
    composeRule.onNodeWithText("Estaciones cercanas").assertIsDisplayed()
    composeRule.onNodeWithText("Recientes").assertDoesNotExist()
    composeRule.onNodeWithContentDescription("Perfil").assertIsDisplayed()
    composeRule.onNodeWithContentDescription("Cancelar").assertDoesNotExist()
  }

  private fun assertSearchingContent() {
    composeRule.onNodeWithText("Recientes").assertIsDisplayed()
    composeRule.onNodeWithContentDescription("Cancelar").assertIsDisplayed()
    composeRule.onNodeWithText("Favoritos").assertDoesNotExist()
    composeRule.onNodeWithContentDescription("Perfil").assertDoesNotExist()
  }
}
