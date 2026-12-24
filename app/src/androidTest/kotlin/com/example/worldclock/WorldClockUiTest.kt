package com.example.worldclock

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.worldclock.data.CityCatalog
import com.example.worldclock.data.SelectedCitiesStore
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WorldClockUiTest {

  @get:Rule
  val composeRule = createEmptyComposeRule()

  @Before
  fun resetSavedSelection() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    context.getSharedPreferences(SelectedCitiesStore.PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .clear()
      .commit()
  }

  @Test
  fun defaultCitiesAreShownAndCityCanBeAddedThenRemoved() {
    ActivityScenario.launch(MainActivity::class.java).use {
      composeRule.onNodeWithTag("city_count").assertTextEquals("5 个城市")
      // The list is lazy, so scroll each default card into view before asserting it.
      CityCatalog.defaultCityIds.forEach { id ->
        composeRule.onNodeWithTag("city_list").performScrollToNode(hasTestTag("city_card_$id"))
        composeRule.onNodeWithTag("city_card_$id").assertIsDisplayed()
      }

      composeRule.onNodeWithTag("add_city_button").performClick()
      composeRule.onNodeWithTag("add_city_sheet").assertIsDisplayed()
      composeRule.onNodeWithTag("city_search_field").performTextInput("Mumbai")
      composeRule.onNodeWithTag("city_option_mumbai").assertIsDisplayed().performClick()

      composeRule.waitUntil(timeoutMillis = 5_000) {
        composeRule.onAllNodesWithTag("add_city_sheet").fetchSemanticsNodes().isEmpty()
      }
      composeRule.onNodeWithTag("city_list").performScrollToNode(hasTestTag("city_card_mumbai"))
      composeRule.onNodeWithTag("city_card_mumbai").assertIsDisplayed()

      composeRule.onNodeWithTag("remove_city_mumbai").performClick()
      composeRule.waitForIdle()
      composeRule.onNodeWithTag("city_card_mumbai").assertDoesNotExist()
    }
  }

  @Test
  fun addedCityIsRestoredAfterActivityIsRecreated() {
    ActivityScenario.launch(MainActivity::class.java).use {
      composeRule.onNodeWithTag("add_city_button").performClick()
      composeRule.onNodeWithTag("city_search_field").performTextInput("Zurich")
      composeRule.onNodeWithTag("city_option_zurich").assertIsDisplayed().performClick()
      composeRule.waitUntil(timeoutMillis = 5_000) {
        composeRule.onAllNodesWithTag("add_city_sheet").fetchSemanticsNodes().isEmpty()
      }
      composeRule.onNodeWithTag("city_list").performScrollToNode(hasTestTag("city_card_zurich"))
      composeRule.onNodeWithTag("city_card_zurich").assertIsDisplayed()
    }

    ActivityScenario.launch(MainActivity::class.java).use {
      composeRule.onNodeWithTag("city_list").performScrollToNode(hasTestTag("city_card_zurich"))
      composeRule.onNodeWithTag("city_card_zurich").assertIsDisplayed()
    }
  }
}
