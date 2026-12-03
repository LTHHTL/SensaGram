package com.github.umer0586.sensagram.screentests

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
    fun speedMode_guideExpandedByDefault_andCollapsesOnClick() {
        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeScreenUiState(mainMode = MainMode.SPEED),
                onUiEvent = {}
            )
        }
        composeTestRule.onNodeWithTag("ModeGuide").assertIsDisplayed()
        composeTestRule.onNodeWithText("速度控制 · 使用说明").assertIsDisplayed()
        // 默认展开：步骤内容直接可见
        composeTestRule.onNodeWithTag("ModeGuideSteps").assertIsDisplayed()
        composeTestRule.onNodeWithText("选择一个合适的手机握持姿势作为起始点").assertIsDisplayed()
        composeTestRule.onNodeWithText("点击下方按钮开启功能").assertIsDisplayed()
        composeTestRule.onNodeWithText("改变手机俯仰角控制座椅运动速度，偏角越大速度越快")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("CradleControlPanel").assertDoesNotExist()

        // 点击标题栏收起
        composeTestRule.onNodeWithTag("ModeGuideHeader").performClick()
        composeTestRule.onNodeWithTag("ModeGuideSteps").assertDoesNotExist()
    }

    @Test
    fun modes_switchGuideTitle_andStaysExpanded() {
        val mode = mutableStateOf(MainMode.SPEED)
        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeScreenUiState(mainMode = mode.value),
                onUiEvent = {}
            )
        }
        composeTestRule.onNodeWithText("速度控制 · 使用说明").assertIsDisplayed()
        composeTestRule.onNodeWithText("点击下方按钮开启功能").assertIsDisplayed()

        // 先收起，再切换模式
        composeTestRule.onNodeWithTag("ModeGuideHeader").performClick()
        composeTestRule.onNodeWithTag("ModeGuideSteps").assertDoesNotExist()

        composeTestRule.runOnIdle { mode.value = MainMode.PUSH_PULL }

        composeTestRule.onNodeWithText("推拉模式 · 使用说明").assertIsDisplayed()
        // 切换模式后回到展开状态，步骤无需点击即可见
        composeTestRule.onNodeWithText("竖直握持手机，屏幕面向自己").assertIsDisplayed()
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
    fun cradleMode_showsBriefGuide() {
        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeScreenUiState(mainMode = MainMode.CRADLE),
                onUiEvent = {}
            )
        }
        // 说明在按钮下方，窄屏下可能需要滚动才可见
        composeTestRule.onNodeWithTag("ModeGuide").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("摇篮复现 · 使用说明").assertIsDisplayed()
        composeTestRule.onNodeWithText("点击下方按钮开始控制，自动进入手动摇篮").assertIsDisplayed()
        composeTestRule.onNodeWithTag("CradleControlPanel").assertExists()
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
