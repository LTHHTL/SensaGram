package com.github.umer0586.sensagram.screentests

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.github.umer0586.sensagram.data.streamer.StreamingInfo
import com.github.umer0586.sensagram.ui.screens.home.HomeScreenContent
import com.github.umer0586.sensagram.ui.screens.home.HomeScreenUiState
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner


@OptIn(ExperimentalPermissionsApi::class)
@RunWith(RobolectricTestRunner::class)
class HomeScreenContentTest {

    private val streamingInfo = StreamingInfo(
        address = "192.168.1.1",
        portNo = 8080,
        samplingRate = 1000,
        sensors = emptyList()
    )
    private var uiState = HomeScreenUiState(
        isStreaming = false,
        streamingInfo = streamingInfo,
        selectedSensorsCount = 0
    )


    private val infoCardMessageSendingDataTo
        get() = "sending data to\n${streamingInfo.address}:${streamingInfo.portNo}"
    private val infoCardWarningNoSensorSelected = "尚未选择传感器，当前不会发送传感器数据"


    @get:Rule
    val composeTestRule = createComposeRule()


    @Test
    fun initialState_displaysStreamControllerButton() {

        composeTestRule.setContent {
            HomeScreenContent(
                uiState = uiState,
                onUiEvent = {}
            )
        }
        composeTestRule.onNodeWithText("开始推送")
            .assertIsDisplayed() // Start button should be visible
        composeTestRule.onNodeWithText(infoCardMessageSendingDataTo).assertDoesNotExist()
    }


    @Test
    fun streamingState_doesNotShowSendingDataWindow() {

        this.uiState = uiState.copy(isStreaming = true)

        composeTestRule.setContent {
            HomeScreenContent(
                uiState = uiState,
                onUiEvent = {}
            )
        }
        // 页面不再展示 "sending data to xxx" 窗口
        composeTestRule.onNodeWithText(infoCardMessageSendingDataTo).assertDoesNotExist()
        composeTestRule.onNodeWithText(infoCardWarningNoSensorSelected).assertIsDisplayed()
    }

    @Test
    fun streamingState_displaysWarningWhenNoSensorsSelected() {

        this.uiState = uiState.copy(isStreaming = true, selectedSensorsCount = 0)

        composeTestRule.setContent {
            HomeScreenContent(
                uiState = uiState,
                onUiEvent = {}
            )
        }
        composeTestRule.onNodeWithText(infoCardWarningNoSensorSelected)
            .assertIsDisplayed() // Warning should be visible
        composeTestRule.onNodeWithText("停止")
            .assertIsDisplayed() // stream controller button should show text "停止"
    }


    @Test
    fun streamingState_hidesSensorSelectedCount() {
        this.uiState = uiState.copy(isStreaming = true, selectedSensorsCount = 2)

        composeTestRule.setContent {
            HomeScreenContent(
                uiState = uiState,
                onUiEvent = {}
            )
        }

        // 页面不再展示 "sending data to xxx" 窗口
        composeTestRule.onNodeWithText(infoCardMessageSendingDataTo).assertDoesNotExist()
        // 页面不再展示 "X sensors selected" 组件
        composeTestRule.onNodeWithText("2 sensors selected").assertDoesNotExist()
        composeTestRule.onNodeWithText("停止").assertIsDisplayed()

    }


}