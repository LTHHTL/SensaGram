package com.github.umer0586.sensagram.screentests


import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNode
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.umer0586.sensagram.ui.screens.settings.SettingsScreenContent
import com.github.umer0586.sensagram.ui.screens.settings.SettingsScreenUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsScreenContentTest {


    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun initialState_displaysPreferences() {
        composeTestRule.setContent {
            SettingsScreenContent(
                uiState = SettingsScreenUiState(),
                onUIEvent = {}
            )
        }

        composeTestRule.onNodeWithText("接收设备地址").assertIsDisplayed()
        composeTestRule.onNodeWithText("UDP 目标端口").assertIsDisplayed()
        composeTestRule.onNodeWithText("传感器采样间隔").assertIsDisplayed()
        composeTestRule.onNodeWithText("开机后自动推送").assertIsDisplayed()
    }

    @Test
    fun savedValuesDisplay_test() {

        val uiState = SettingsScreenUiState(
            ipAddress = "192.168.1.18",
            isIpAddressValid = true,
            savedIpAddress = "192.168.1.1",
            portNo = 8080,
            isPortNoValid = true,
            savedPortNo = 8085,
            samplingRate = 200000,
            savedSamplingRate = 100000,
            isSamplingRateValid = true,
            streamOnBoot = false
        )

        composeTestRule.setContent {
            SettingsScreenContent(
                uiState = uiState,
                onUIEvent = {}
            )
        }

        // check if saved ipAddress is displayed
        composeTestRule.onNodeWithText("192.168.1.1").assertIsDisplayed()
        composeTestRule.onNodeWithText("8085").assertIsDisplayed()
        composeTestRule.onNodeWithText("100000 微秒").assertIsDisplayed()


    }


    @Test
    fun streamOnBootChecked_displaysTargetAddress() {
        val uiState =
            SettingsScreenUiState(
                streamOnBoot = true,
                savedIpAddress = "192.168.1.10",
                savedPortNo = 8080
            )


        composeTestRule.setContent {

            SettingsScreenContent(
                uiState = uiState,
                onUIEvent = {}
            )

        }
        composeTestRule.onNodeWithText("目标设备：192.168.1.10:8080").assertIsDisplayed()
    }

    @Test
    fun streamOnBootNotChecked_displaysNothing() {
        val uiState =
            SettingsScreenUiState(
                streamOnBoot = false, // Set streamOnBoot to true
                savedIpAddress = "192.168.1.10",
                savedPortNo = 8080
            )


        composeTestRule.setContent {

            SettingsScreenContent(
                uiState = uiState,
                onUIEvent = {}
            )

        }
        composeTestRule.onNodeWithText("目标设备：192.168.1.10:8080").assertIsNotDisplayed()
    }

    @Test
    fun samplingRateDetailShown_WhenEditMode() {

        composeTestRule.setContent {
            SettingsScreenContent(
                uiState = SettingsScreenUiState(),
                onUIEvent = {}
            )
        }

        composeTestRule.onNode(
            hasContentDescription("编辑") and
                hasClickAction() and
                hasAnyAncestor(hasTestTag("SamplingRate"))
        )
            .performClick()

        composeTestRule.onNodeWithTag("SamplingRateDetail")
            .assertIsDisplayed()

        composeTestRule.onNode(
            hasText("取消") and
                hasClickAction() and
                hasAnyAncestor(hasTestTag("SamplingRate"))
        )
            .performClick()

        composeTestRule.onNodeWithTag("SamplingRateDetail")
            .assertIsNotDisplayed()

    }

}