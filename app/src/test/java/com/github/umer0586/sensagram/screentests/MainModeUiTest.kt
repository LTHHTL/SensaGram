package com.github.umer0586.sensagram.screentests

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.umer0586.sensagram.data.model.CradleCommand
import com.github.umer0586.sensagram.data.model.MainMode
import com.github.umer0586.sensagram.ui.screens.home.HomeScreenContent
import com.github.umer0586.sensagram.ui.screens.home.HomeScreenEvent
import com.github.umer0586.sensagram.ui.screens.home.HomeScreenUiState
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * 主模式三区块 UI 交互测试。
 */
@OptIn(ExperimentalPermissionsApi::class)
@RunWith(RobolectricTestRunner::class)
class MainModeUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun speedMode_showsDescriptionOnly_withoutCradleButtons() {
        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeScreenUiState(mainMode = MainMode.SPEED),
                onUiEvent = {}
            )
        }
        composeTestRule.onNodeWithTag("ModeDescription").assertIsDisplayed()
        composeTestRule.onNodeWithText("当前模式：速度控制。点击 Stream 下发控制指令。")
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("CradleControlPanel").assertDoesNotExist()
    }

    @Test
    fun cradleMode_streamClosed_allFourButtonsDisabled() {
        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeScreenUiState(
                    mainMode = MainMode.CRADLE,
                    isStreaming = false
                ),
                onUiEvent = {}
            )
        }
        CradleCommand.entries.forEach { command ->
            composeTestRule.onNodeWithTag("CradleButton_${command.name}")
                .assertIsNotEnabled()
        }
    }

    @Test
    fun cradleMode_streamOpen_buttonsEnabled_clickEmitsCommandDirectly() {
        val events = mutableListOf<HomeScreenEvent>()
        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeScreenUiState(
                    mainMode = MainMode.CRADLE,
                    isStreaming = true
                ),
                onUiEvent = { events.add(it) }
            )
        }
        CradleCommand.entries.forEach { command ->
            composeTestRule.onNodeWithTag("CradleButton_${command.name}")
                .assertIsEnabled()
                .performClick()
            assertEquals(HomeScreenEvent.OnCradleCommand(command), events.last())
        }
    }

    @Test
    fun tabClick_emitsModeSelectedEvent() {
        val events = mutableListOf<HomeScreenEvent>()
        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeScreenUiState(),
                onUiEvent = { events.add(it) }
            )
        }
        composeTestRule.onNodeWithTag("MainModeTab_CRADLE").performClick()
        assertEquals(HomeScreenEvent.OnModeSelected(MainMode.CRADLE), events.last())
    }
}
