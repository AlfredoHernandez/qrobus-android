package com.alfredohdz.qrobusmx.features.stationsearch

import androidx.activity.ComponentActivity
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
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.text.AnnotatedString
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.alfredohdz.qrobusmx.features.stationsearch.data.SampleStationCatalog
import com.alfredohdz.qrobusmx.features.stationsearch.presentation.StationSearchSheet
import com.alfredohdz.qrobusmx.ui.theme.QrobusMXTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val SWIPE_DURATION_MILLIS = 600L
private const val COLLAPSED_TO_MEDIUM_SWIPE = -0.3f
private const val EXPANDED_TO_MEDIUM_SWIPE = 0.33f
private const val POSITION_TOLERANCE_PX = 2f

@RunWith(AndroidJUnit4::class)
class StationSearchSheetTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Before
  fun setUp() {
    composeRule.setContent {
      QrobusMXTheme {
        StationSearchSheet(catalog = SampleStationCatalog())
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

  private fun searchField() = composeRule.onNode(hasSetTextAction())

  private fun beginSearch() {
    searchField().performClick()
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
