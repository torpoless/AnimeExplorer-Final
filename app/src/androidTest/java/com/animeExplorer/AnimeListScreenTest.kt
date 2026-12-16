package com.animeExplorer

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.animeExplorer.ui.actions.animeList.AnimeListAction
import com.animeExplorer.ui.actions.animeList.AnimeListUiState
import com.animeExplorer.ui.screens.animeList.AnimeListScreen
import com.animeExplorer.ui.viewmodel.AnimeListError
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AnimeListScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun offlineCard() = checkCard(
        AnimeListError.OFFLINE, R.string.list_offline_title, R.string.list_offline_message
    )

    @Test
    fun loadFailureCard() = checkCard(
        AnimeListError.LOAD_FAILED, R.string.list_failed_title, R.string.list_failed_message
    )

    private fun checkCard(error: AnimeListError, title: Int, message: Int) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val actions = mutableListOf<AnimeListAction>()
        compose.setContent {
            MaterialTheme {
                AnimeListScreen(
                    uiState = AnimeListUiState.ERROR,
                    animeList = emptyList(),
                    error = error,
                    onAction = { actions.add(it) },
                    onEvent = {}
                )
            }
        }
        compose.onNodeWithText(context.getString(title)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(message)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.list_retry)).performClick()
        compose.runOnIdle {
            assertEquals(listOf(AnimeListAction.RetryLoadAnimeList), actions)
        }
    }
}
