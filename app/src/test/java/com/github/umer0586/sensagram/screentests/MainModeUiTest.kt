package com.github.umer0586.sensagram.screentests

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.github.umer0586.sensagram.data.model.CradleCommand
import com.github.umer0586.sensagram.data.model.CradleState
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
        composeTestRule.onNodeWithTag("ModeGuideSteps").assertDoesNotExist()
        composeTestRule.onNodeWithText("通过手机俯仰角调节运动速度").assertIsDisplayed()

        composeTestRule.onNodeWithTag("ModeGuideHeader").performClick()
        composeTestRule.mainClock.advanceTimeBy(300)
        composeTestRule.onNodeWithTag("ModeGuideSteps").assertIsDisplayed()
        composeTestRule.onNodeWithText("选择一个合适的手机握持姿势作为起始点").assertIsDisplayed()
        composeTestRule.onNodeWithText("点击下方按钮开启功能")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("改变手机俯仰角控制座椅运动速度，偏角越大速度越快")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("CradleControlPanel").assertDoesNotExist()
    }

    @Test
    fun modes_switchGuideTitle_andStartsCollapsed() {
        val mode = mutableStateOf(MainMode.SPEED)
        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeScreenUiState(mainMode = mode.value),
                onUiEvent = {}
            )
        }
        composeTestRule.onNodeWithText("速度控制 · 使用说明").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ModeGuideSteps").assertDoesNotExist()

        composeTestRule.runOnIdle { mode.value = MainMode.PUSH_PULL }

        composeTestRule.onNodeWithText("推拉模式 · 使用说明").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ModeGuideSteps").assertDoesNotExist()
        composeTestRule.onNodeWithText("通过手机前后动作控制推拉").assertIsDisplayed()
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
    fun cradleMode_streamClosed_buttonsDisabled_andStatusShowsManual() {
        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeScreenUiState(
                    mainMode = MainMode.CRADLE,
                    isStreaming = false
                ),
                onUiEvent = {}
            )
        }
        listOf(
            "CradleButton_RECORD",
            "CradleButton_MANUAL",
            "CradleButton_REPLAY"
        ).forEach { tag ->
            composeTestRule.onNodeWithTag(tag).assertIsNotEnabled()
        }
        composeTestRule.onNodeWithTag("CradleHint").assertIsDisplayed()
        // 初始状态栏为手动摇篮
        composeTestRule.onNodeWithTag("CradleStatusText").assertTextEquals("手动摇篮")
    }

    @Test
    fun cradleMode_streamOpen_clickEmitsCommands() {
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
        composeTestRule.onNodeWithTag("CradleButton_RECORD")
            .assertIsEnabled()
            .performClick()
        assertEquals(HomeScreenEvent.OnCradleCommand(CradleCommand.RECORD), events.last())

        composeTestRule.onNodeWithTag("CradleButton_MANUAL")
            .assertIsEnabled()
            .performClick()
        assertEquals(HomeScreenEvent.OnCradleCommand(CradleCommand.MANUAL), events.last())

        composeTestRule.onNodeWithTag("CradleButton_REPLAY")
            .assertIsEnabled()
            .performClick()
        assertEquals(HomeScreenEvent.OnCradleCommand(CradleCommand.REPLAY), events.last())
    }

    @Test
    fun cradleMode_recordButton_showsRecordingThenCompleted() {
        val cradleState = mutableStateOf(CradleState.MANUAL)
        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeScreenUiState(
                    mainMode = MainMode.CRADLE,
                    isStreaming = true,
                    cradleState = cradleState.value
                ),
                onUiEvent = { event ->
                    if (event == HomeScreenEvent.OnCradleCommand(CradleCommand.RECORD)) {
                        cradleState.value = CradleState.RECORDING
                    }
                }
            )
        }
        composeTestRule.onNodeWithTag("CradleButton_RECORD").assertTextEquals("录制")
        composeTestRule.onNodeWithTag("CradleStatusText").assertTextEquals("手动摇篮")

        composeTestRule.onNodeWithTag("CradleButton_RECORD").performClick()
        // 点击后按钮与状态栏均显示录制中
        composeTestRule.onNodeWithTag("CradleStatusText").assertTextEquals("录制中")
        composeTestRule.onNodeWithTag("CradleButton_RECORD").assertTextEquals("录制中")

        // ViewModel 在 20s 后切到录制完成，按钮恢复为录制
        composeTestRule.runOnIdle { cradleState.value = CradleState.RECORDED }
        composeTestRule.onNodeWithTag("CradleStatusText").assertTextEquals("录制完成")
        composeTestRule.onNodeWithTag("CradleButton_RECORD").assertTextEquals("录制")
    }

    @Test
    fun cradleMode_replayButton_togglesBetweenReplayAndStopReplay() {
        val cradleState = mutableStateOf(CradleState.MANUAL)
        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeScreenUiState(
                    mainMode = MainMode.CRADLE,
                    isStreaming = true,
                    cradleState = cradleState.value
                ),
                onUiEvent = { event ->
                    // 模拟 ViewModel 的状态流转
                    when ((event as? HomeScreenEvent.OnCradleCommand)?.command) {
                        CradleCommand.REPLAY -> cradleState.value = CradleState.REPLAYING
                        CradleCommand.STOP_REPLAY -> cradleState.value = CradleState.PAUSED
                        else -> Unit
                    }
                }
            )
        }
        composeTestRule.onNodeWithTag("CradleButton_REPLAY").assertTextEquals("重播")

        composeTestRule.onNodeWithTag("CradleButton_REPLAY").performClick()
        composeTestRule.onNodeWithTag("CradleStatusText").assertTextEquals("重播中")
        composeTestRule.onNodeWithTag("CradleButton_REPLAY").assertTextEquals("停止重播")

        composeTestRule.onNodeWithTag("CradleButton_REPLAY").performClick()
        // 停止重播后进入暂停状态，并提示继续操作
        composeTestRule.onNodeWithTag("CradleStatusText").assertTextEquals("暂停")
        composeTestRule.onNodeWithTag("CradleButton_REPLAY").assertTextEquals("重播")
        composeTestRule.onNodeWithTag("CradlePausedHint").assertIsDisplayed()
    }

    @Test
    fun cradleMode_recording_disablesReplayAndManualButtons() {
        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeScreenUiState(
                    mainMode = MainMode.CRADLE,
                    isStreaming = true,
                    cradleState = CradleState.RECORDING
                ),
                onUiEvent = {}
            )
        }
        // 录制中：重播 / 手动摇篮不可按下，录制按钮保留显示状态
        composeTestRule.onNodeWithTag("CradleButton_MANUAL").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("CradleButton_REPLAY").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("CradleButton_RECORD").assertIsEnabled()
        composeTestRule.onNodeWithTag("CradleStatusText").assertTextEquals("录制中")
    }

    @Test
    fun cradleMode_replaying_onlyStopReplayButtonEnabled() {
        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeScreenUiState(
                    mainMode = MainMode.CRADLE,
                    isStreaming = true,
                    cradleState = CradleState.REPLAYING
                ),
                onUiEvent = {}
            )
        }
        // 重播中：仅允许「停止重播」
        composeTestRule.onNodeWithTag("CradleButton_RECORD").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("CradleButton_MANUAL").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("CradleButton_REPLAY")
            .assertIsEnabled()
            .assertTextEquals("停止重播")
    }

    @Test
    fun cradleMode_paused_showsHintAndAllowsContinue() {
        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeScreenUiState(
                    mainMode = MainMode.CRADLE,
                    isStreaming = true,
                    cradleState = CradleState.PAUSED
                ),
                onUiEvent = {}
            )
        }
        composeTestRule.onNodeWithTag("CradleStatusText").assertTextEquals("暂停")
        composeTestRule.onNodeWithTag("CradlePausedHint").assertIsDisplayed()
        // 暂停后录制 / 手动摇篮 / 重播均可操作
        composeTestRule.onNodeWithTag("CradleButton_RECORD").assertIsEnabled()
        composeTestRule.onNodeWithTag("CradleButton_MANUAL").assertIsEnabled()
        composeTestRule.onNodeWithTag("CradleButton_REPLAY").assertIsEnabled()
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
        composeTestRule.onNodeWithTag("ModeGuideHeader").performClick()
        composeTestRule.mainClock.advanceTimeBy(300)
        composeTestRule.onNodeWithText("点击下方按钮开始控制，自动进入手动摇篮")
            .performScrollTo()
            .assertIsDisplayed()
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
