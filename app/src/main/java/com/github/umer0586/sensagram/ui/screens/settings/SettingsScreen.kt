/*
 *     This file is a part of SensaGram (https://www.github.com/UmerCodez/SensaGram)
 *     Copyright (C) 2024 Umer Farooq (umerfarooq2383@gmail.com)
 *
 *     SensaGram is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     SensaGram is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with SensaGram.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.github.umer0586.sensagram.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.umer0586.sensagram.ui.components.EditTextPreference
import com.github.umer0586.sensagram.ui.components.SwitchPreference
import com.github.umer0586.sensagram.ui.theme.SensaGramTheme


@Composable
fun SettingsScreen(viewModel: SettingsScreenViewModel) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsScreenContent(
        uiState = uiState,
        onUIEvent = viewModel::onUiEvent
    )

}

@Composable
fun SettingsScreenContent(
    uiState: SettingsScreenUiState,
    onUIEvent : (SettingScreenEvent) -> Unit,
 ){

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "网络与数据",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "配置接收设备地址和传感器数据的发送方式",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        var ipAddressEditMode by remember { mutableStateOf(false) }

        EditTextPreference(
            modifier = Modifier.testTag("RemoteAddress"),
            title = "接收设备地址",
            label = "IPv4 地址",
            summary = uiState.savedIpAddress,
            value = uiState.ipAddress,
            onValueChange = {
                onUIEvent(SettingScreenEvent.OnIpAddressChange(it))
            },
            isError = !uiState.isIpAddressValid,
            errorText = "请输入有效的 IPv4 地址",
            editMode = ipAddressEditMode,
            onEditPressed = { ipAddressEditMode = true },
            onCancelledPressed = { ipAddressEditMode = false },
            onSavedPressed = {
                // Important : Never pass readable state directly to viewModel's event handler
                // i-e onUIEvent(SettingScreenEvent.OnSaveIpAddress(uiState.ipAddress))
                // it caused unnecessary recomposition for all other EditTextPreference in SettingsScreenContent
                onUIEvent(SettingScreenEvent.OnSaveIpAddress(it))
                ipAddressEditMode = false
            }

        )

        var portNoEditMode by remember { mutableStateOf(false) }

        EditTextPreference(
            modifier = Modifier.testTag("PortNo"),
            title = "UDP 目标端口",
            label = "端口号",
            summary = uiState.savedPortNo.toString(),
            value = uiState.portNo.toString(),
            onValueChange = {
                try {
                    onUIEvent(SettingScreenEvent.OnPortNoChange(it.toInt()))
                } catch (e: NumberFormatException) {

                }
            },
            isError = !uiState.isPortNoValid,
            errorText = "端口号超出有效范围",
            editMode = portNoEditMode,
            onEditPressed = { portNoEditMode = true },
            onCancelledPressed = { portNoEditMode = false },
            onSavedPressed = {
                onUIEvent(SettingScreenEvent.OnSavePortNo(it.toInt()))
                portNoEditMode = false
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            )

        )


        var samplingRateEditMode by remember { mutableStateOf(false) }

        // sampling rate preference

        AnimatedVisibility(visible = samplingRateEditMode) {
            SamplingRateDetailText(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("SamplingRateDetail")
            )
        }
        EditTextPreference(
            modifier = Modifier.testTag("SamplingRate"),
            title = "传感器采样间隔",
            label = "间隔（微秒）",
            summary = "${uiState.savedSamplingRate} 微秒",
            value = uiState.samplingRate.toString(),
            onValueChange = {
                try {
                    onUIEvent(SettingScreenEvent.OnSamplingRateChange(it.toInt()))
                } catch (e: NumberFormatException) {

                }
            },
            isError = !uiState.isSamplingRateValid,
            errorText = "采样间隔需在 0 至 200000 微秒之间",
            editMode = samplingRateEditMode,
            onEditPressed = { samplingRateEditMode = true },
            onCancelledPressed = { samplingRateEditMode = false },
            onSavedPressed = {
                onUIEvent(SettingScreenEvent.OnSaveSamplingRate(it.toInt()))
                samplingRateEditMode = false
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            )

        )

        SwitchPreference(
            title = "开机后自动推送",
            subtitle = if (uiState.streamOnBoot) {
                "目标设备：${uiState.savedIpAddress}:${uiState.savedPortNo}"
            } else {
                "开启后，设备启动时自动开始传感器数据推送"
            },
            checked = uiState.streamOnBoot,
            onCheckedChange = {
                onUIEvent(SettingScreenEvent.OnStreamOnBootChange(it))
                onUIEvent(SettingScreenEvent.OnSaveStreamOnBoot(it))
            }
        )


    }

}


@Composable
private fun SamplingRateDetailText(modifier: Modifier = Modifier) {
    val detail = buildAnnotatedString {
        append("采样间隔决定传感器数据发送的频率。此数值仅为建议值，Android 系统和其他应用可能会影响实际采样间隔。\n\n")
        append("常规间隔：")
        withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.primary)) {
            append("200000 微秒\n")
        }
        append("最快间隔：")
        withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.primary)) {
            append("0 微秒")
        }

    }
    Text(
        modifier = modifier,
        text = detail
    )
}


@Preview
@Composable
fun SettingsScreenContentPreview(){
    SensaGramTheme {
        SettingsScreenContent(
            uiState = SettingsScreenUiState(
                ipAddress = "192.168.1.1",
                isIpAddressValid = true,
                savedIpAddress = "192.168.1.1",
                portNo = 8080,
                isPortNoValid = true,
                savedPortNo = 8080,
                samplingRate = 200000,
                savedSamplingRate = 200000,
                isSamplingRateValid = true
            ),
            onUIEvent = {}
        )
    }
}










