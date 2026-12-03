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

package com.github.umer0586.sensagram.ui.screens.home

import android.Manifest
import android.content.res.Configuration
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.umer0586.sensagram.data.model.MainMode
import com.github.umer0586.sensagram.data.streamer.StreamingInfo
import com.github.umer0586.sensagram.ui.components.CradleControlPanel
import com.github.umer0586.sensagram.ui.components.MainModeTabs
import com.github.umer0586.sensagram.ui.components.ModeGuideCard
import com.github.umer0586.sensagram.ui.components.StreamControllerButton
import com.github.umer0586.sensagram.ui.components.label
import com.github.umer0586.sensagram.ui.theme.SensaGramTheme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.rememberPermissionState


@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeScreenViewModel = viewModel(),
    onStreamingError: (() -> Unit)? = null
) {

    viewModel.onError {
        onStreamingError?.invoke()
    }

    val uiState by viewModel.uiState.collectAsState()

    HomeScreenContent(
        uiState = uiState,
        landscapeMode = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE,
        onUiEvent = viewModel::onUiEvent,
        postNotificationPermissionState = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) rememberPermissionState(
            Manifest.permission.POST_NOTIFICATIONS
        ) else null
    )


}


@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun HomeScreenContent(
    uiState: HomeScreenUiState,
    landscapeMode: Boolean = false,
    onUiEvent: (HomeScreenEvent) -> Unit,
    // PermissionState cannot be used within a Composable function that is being rendered in @Preview mode.
    postNotificationPermissionState: PermissionState? = null
) {

    // 区块 3：总开关，唯一启停入口（开始 / 停止控制）。
    val streamButton: @Composable (Modifier) -> Unit = { buttonModifier ->
        StreamControllerButton(
            modifier = buttonModifier,
            isStreaming = uiState.isStreaming,
            onStartSubmit = {

                // Android 13 introduced a runtime permission for posting notifications,
                // requiring that apps ask for this permission and users have to explicitly grant it, otherwise notifications will not be visible.
                //
                // Whether user grant this permission or not we will start service anyway
                // If permission is not granted foreground notification will not be shown
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    postNotificationPermissionState?.launchPermissionRequest()
                }

                onUiEvent(HomeScreenEvent.OnStartSubmit)
            },
            onStopSubmit = { onUiEvent(HomeScreenEvent.OnStopSubmit) }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {

        // 区块 1：顶层主模式 Tab（4 选 1，互斥）
        MainModeTabs(
            selectedMode = uiState.mainMode,
            onModeSelected = { onUiEvent(HomeScreenEvent.OnModeSelected(it)) }
        )

        AnimatedVisibility(
            visible = uiState.isStreaming,
            enter = slideInVertically(
                initialOffsetY = { it / 2 }
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                uiState.streamingInfo?.let {
                    val count = uiState.selectedSensorsCount
                    InfoCard(
                        modifier = Modifier.testTag("InfoCard"),
                        text = "sending data to\n${it.address}:${it.portNo}",
                        warningText = if (count == 0) "No Sensor Selected" else null,
                        successText = if (count != 0) "$count sensor${if (count > 1) "s" else ""} selected" else null
                    )
                }
            }
        }

        if (landscapeMode) {
            // 横屏：动态面板在左，Stream 按钮在右
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    ModePanel(uiState = uiState, onUiEvent = onUiEvent)
                }
                streamButton(Modifier.padding(end = 40.dp))
            }
        } else {
            // 竖屏：动态面板居中，Stream 按钮在底部
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                ModePanel(uiState = uiState, onUiEvent = onUiEvent)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 30.dp),
                contentAlignment = Alignment.Center
            ) {
                streamButton(Modifier)
            }
        }
    }


}

/**
 * 区块 2：动态面板。
 * 速度 / 位置 / 推拉：状态徽标 + 可收起的模式说明（默认展开，点击收起）；
 * 摇篮复现：2x2 动作按钮 + 简短说明，未开始控制时按钮置灰并给出提示。
 */
@Composable
private fun ModePanel(
    uiState: HomeScreenUiState,
    onUiEvent: (HomeScreenEvent) -> Unit
) {
    if (uiState.mainMode == MainMode.CRADLE) {
        // 动作按钮优先展示，说明卡片放在下方，横屏空间紧张时不会把按钮挤出屏幕
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CradleControlPanel(
                streamOpen = uiState.isStreaming,
                onCommand = { onUiEvent(HomeScreenEvent.OnCradleCommand(it)) }
            )
            ModeGuideCard(
                modifier = Modifier.padding(horizontal = 24.dp),
                title = "${uiState.mainMode.label()} · 使用说明",
                steps = mainModeGuideSteps(uiState.mainMode)
            )
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ModeStatusPill(isStreaming = uiState.isStreaming)
            ModeGuideCard(
                title = "${uiState.mainMode.label()} · 使用说明",
                steps = mainModeGuideSteps(uiState.mainMode)
            )
        }
    }
}

@Composable
private fun ModeStatusPill(isStreaming: Boolean) {
    val containerColor =
        if (isStreaming) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHighest
    val contentColor =
        if (isStreaming) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .padding(horizontal = 14.dp, vertical = 7.dp)
            .testTag("ModeStatus"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = if (isStreaming) Icons.Filled.CheckCircle else Icons.Filled.Info,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = if (isStreaming) "控制中" else "未开始控制",
            style = MaterialTheme.typography.labelMedium,
            color = contentColor
        )
    }
}

private fun mainModeGuideSteps(mode: MainMode): List<String> = when (mode) {
    MainMode.SPEED -> listOf(
        "选择一个合适的手机握持姿势作为起始点",
        "点击下方按钮开启功能",
        "改变手机俯仰角控制座椅运动速度，偏角越大速度越快"
    )
    MainMode.POSITION -> listOf(
        "选择一个合适的手机握持姿势作为起始点",
        "点击下方按钮开启功能",
        "改变手机俯仰角控制座椅运动位置，偏角越大移动越远"
    )
    MainMode.PUSH_PULL -> listOf(
        "竖直握持手机，屏幕面向自己",
        "点击下方按钮开启功能",
        "将手机向前加速推动，座椅向前；手机向后加速回拉，座椅向后运动；缓慢移动手机则座椅不动"
    )
    MainMode.CRADLE -> listOf(
        "点击下方按钮开始控制，自动进入手动摇篮",
        "竖直握持手机，移动手机即可带动摇篮运动",
        "「录制」记录动作，「重播」回放，「停止重播」结束"
    )
}

@Composable
private fun WarningText(
    modifier: Modifier = Modifier,
    text: String
){
    Row(
        modifier = modifier
            .padding(5.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(color = MaterialTheme.colorScheme.errorContainer)
        ,
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        val contentPadding = 7.dp
        Icon(
            modifier = Modifier
                .padding(contentPadding)
                .size(20.dp),
            imageVector = Icons.Filled.Warning,
            contentDescription = "Warning",

            )
        Text(
            modifier = Modifier.padding(contentPadding),
            text = text,
            color = MaterialTheme.colorScheme.onErrorContainer,
            fontSize = 13.sp
        )
    }
}


@Composable
private fun SuccessText(
    modifier: Modifier = Modifier,
    text: String
){
    Row(
        modifier = modifier
            .padding(5.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(color = MaterialTheme.colorScheme.secondaryContainer)
        ,
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        val contentPadding = 7.dp
        Icon(
            modifier = Modifier
                .padding(contentPadding)
                .size(20.dp),
            imageVector = Icons.Filled.Check,
            contentDescription = "Warning",

            )
        Text(
            modifier = Modifier.padding(contentPadding),
            text = text,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            fontSize = 13.sp
        )
    }
}


@Composable
private fun InfoCard(
    modifier: Modifier = Modifier,
    text : String,
    warningText : String? = null,
    successText : String? = null
) {
    ElevatedCard(
        modifier = modifier,
        elevation = CardDefaults.elevatedCardElevation(10.dp)
    ) {

            warningText?.let {
                WarningText(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    text = it
                )
            }

            successText?.let{
                SuccessText(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    text = it
                )
            }
            Text(
                modifier = Modifier
                    .padding(top = 5.dp, start = 20.dp, end = 20.dp, bottom = 10.dp)
                    .align(Alignment.CenterHorizontally),
                text = text,
                textAlign = TextAlign.Center
            )


    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Preview(showBackground = true, showSystemUi = true, name = "Home screen streaming")
@Composable
fun HomeScreenContentPreview2(
    uiState: HomeScreenUiState = HomeScreenUiState(
        isStreaming = true,
        selectedSensorsCount = 3,
        streamingInfo = StreamingInfo(
            address = "192.168.1.1",
            portNo = 5000,
            samplingRate = 1000,
            sensors = emptyList()
        )
    )
) {

    SensaGramTheme {
        HomeScreenContent(
            uiState = uiState,
            onUiEvent = {}
        )
    }

}

@OptIn(ExperimentalPermissionsApi::class)
@Preview(
    showBackground = true,
    showSystemUi = true,
    device = "spec:width=411dp,height=891dp,orientation=landscape,dpi=420",
    name = "Landscape mode while streaming"
)
@Composable
fun HomeScreenContentLandScapePreview(
    uiState: HomeScreenUiState = HomeScreenUiState(
        isStreaming = true,
        streamingInfo = StreamingInfo(
            address = "192.168.1.1",
            portNo = 5000,
            samplingRate = 1000,
            sensors = emptyList()
        )
    )
) {

    SensaGramTheme {
        HomeScreenContent(
            uiState = uiState,
            landscapeMode = true,
            onUiEvent = {}
        )
    }

}

@OptIn(ExperimentalPermissionsApi::class)
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenContentPreview(
    uiState: HomeScreenUiState = HomeScreenUiState(
        isStreaming = false,
        streamingInfo = null
    )
) {

    SensaGramTheme {
        HomeScreenContent(
            uiState = uiState,
            onUiEvent = {}
        )
    }

}

@Preview(showBackground = true)
@Composable
private fun InfoCardPreview(){
    SensaGramTheme {
        Column (
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            InfoCard(
                text = "sending data to \n 192.168.1.1:5000",
                warningText = "No Sensor Selected"
            )

            InfoCard(
                text = "sending data to \n 192.168.1.1:5000",
                successText = "3 sensors selected"
            )

        }

    }
}


