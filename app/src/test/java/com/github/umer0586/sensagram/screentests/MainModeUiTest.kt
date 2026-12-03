package com.github.umer0586.sensagram.screentests

import androidx.compose.runtime.mutableStateOf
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
    fun speedMode_guideCollapsedByDefault_andExpandsOnClick() {
        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeScreenUiState(mainMode = MainMode.SPEED),
                onUiEvent = {}
            )
        }
        composeTestRule.onNodeWithTag("ModeGuide").assertIsDisplayed()
        composeTestRule.onNodeWithText("速度控制 · 使用说明").assertIsDisplayed()
        // 默认收纳：步骤内容不可见
        composeTestRule.onNodeWithTag("ModeGuideSteps").assertDoesNotExist()

        composeTestRule.onNodeWithTag("ModeGuideHeader").performClick()

        composeTestRule.onNodeWithTag("ModeGuideSteps").assertIsDisplayed()
        composeTestRule.onNodeWithText("选择一个合适的手机握持姿势作为起始点").assertIsDisplayed()
        composeTestRule.onNodeWithText("点击下方按钮开启功能").assertIsDisplayed()
        composeTestRule.onNodeWithText("改变手机俯仰角控制座椅运动速度，偏角越大速度越快")
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("CradleControlPanel").assertDoesNotExist()
    }

    @Test
    fun modes_switchGuideTitle_andResetToCollapsed() {
        val mode = mutableStateOf(MainMode.SPEED)
        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeScreenUiState(mainMode = mode.value),
                onUiEvent = {}
            )
        }
        composeTestRule.onNodeWithText("速度控制 · 使用说明").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ModeGuideHeader").performClick()
        composeTestRule.onNodeWithText("点击下方按钮开启功能").assertIsDisplayed()

        composeTestRule.runOnIdle { mode.value = MainMode.PUSH_PULL }

        composeTestRule.onNodeWithText("推拉模式 · 使用说明").assertIsDisplayed()
        // 切换模式后回到收纳状态
        composeTestRule.onNodeWithText("竖直握持手机，屏幕面向自己").assertDoesNotExist()
    }

    @Test
    fun speedMode_streaming_showsRunningStatus() {
        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeScreenUiState(mainMode = MainMode.SPEED, isStreaming = true),
                onUiEvent = {}
            )
        }
        composeTestRule.onNodeWithText("控制中").assertIsDisplayed()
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
        composeTestRule.onNodeWithTag("CradleHint").assertIsDisplayed()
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
