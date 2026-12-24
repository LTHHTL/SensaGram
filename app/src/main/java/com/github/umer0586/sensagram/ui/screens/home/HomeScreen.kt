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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
            wide = !landscapeMode,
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceContainerLow
                    )
                )
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        Color.Transparent
                    )
                )
            )
    ) {

        // 区块 1：顶层主模式 Tab（4 选 1，互斥）
        MainModeTabs(
            selectedMode = uiState.mainMode,
            onModeSelected = { onUiEvent(HomeScreenEvent.OnModeSelected(it)) }
        )

        // 未选择传感器时提示用户检查数据源。
        AnimatedVisibility(
            visible = uiState.isStreaming && uiState.selectedSensorsCount == 0,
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
                WarningText(text = "尚未选择传感器，当前不会发送传感器数据")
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
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                streamButton(Modifier)
            }
        }
    }


}

/**
 * 区块 2：动态面板。
 * 速度 / 位置 / 推拉：模式摘要 + 默认收起的使用说明；
 * 摇篮复现：状态栏 + 录制 / 手动摇篮 / 重播切换按钮 + 简短说明，未开始控制时按钮置灰并给出提示。
 * 切换主模式时用淡入淡出过渡，避免内容瞬间替换。
 */
@Composable
private fun ModePanel(
    uiState: HomeScreenUiState,
    onUiEvent: (HomeScreenEvent) -> Unit
) {
    AnimatedContent(
        targetState = uiState.mainMode,
        transitionSpec = {
            fadeIn(tween(durationMillis = 200))
                .togetherWith(fadeOut(tween(durationMillis = 120)))
        },
        label = "modePanelSwitch"
    ) { mode ->
        if (mode == MainMode.CRADLE) {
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
                    cradleState = uiState.cradleState,
                    onCommand = { onUiEvent(HomeScreenEvent.OnCradleCommand(it)) }
                )
                ModeGuideCard(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    title = "${mode.label()} · 使用说明",
                    steps = mainModeGuideSteps(mode),
                    initiallyExpanded = false
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ModeHeroCard(
                    mode = mode,
                    isStreaming = uiState.isStreaming
                )
                ModeGuideCard(
                    title = "${mode.label()} · 使用说明",
                    steps = mainModeGuideSteps(mode),
                    initiallyExpanded = false
                )
            }
        }
    }
}

@Composable
private fun ModeHeroCard(
    mode: MainMode,
    isStreaming: Boolean
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                RoundedCornerShape(26.dp)
            ),
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = mode.heroIcon(),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = mode.label(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = mode.summary(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ModeStatusPill(isStreaming = isStreaming)
            }
        }
    }
}

private fun MainMode.heroIcon() = when (this) {
    MainMode.SPEED -> Icons.Filled.Speed
    MainMode.POSITION -> Icons.Filled.LocationOn
    MainMode.PUSH_PULL -> Icons.Filled.SwapHoriz
    MainMode.CRADLE -> Icons.Filled.Replay
}

private fun MainMode.summary(): String = when (this) {
    MainMode.SPEED -> "通过手机俯仰角调节运动速度"
    MainMode.POSITION -> "通过手机俯仰角调节运动位置"
    MainMode.PUSH_PULL -> "通过手机前后动作控制推拉"
    MainMode.CRADLE -> "录制、手动控制或重播摇篮动作"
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
        "点击「录制」开始录制，录制 20 秒后自动完成",
        "点击「重播」回放，重播过程中仅可点「停止重播」",
        "停止重播后进入暂停，按「手动摇篮」或「录制」继续"
    )
}

@Composable
private fun WarningText(
    modifier: Modifier = Modifier,
    text: String
){
    Row(
        modifier = modifier
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(color = MaterialTheme.colorScheme.tertiaryContainer)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            modifier = Modifier.size(18.dp),
            imageVector = Icons.Filled.Warning,
            contentDescription = "警告",
            tint = MaterialTheme.colorScheme.onTertiaryContainer
            )
        Text(
            text = text,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            style = MaterialTheme.typography.bodyMedium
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


