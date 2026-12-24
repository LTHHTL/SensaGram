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

package com.github.umer0586.sensagram.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.umer0586.sensagram.data.model.CradleCommand
import com.github.umer0586.sensagram.data.model.CradleState
import com.github.umer0586.sensagram.ui.theme.SensaGramTheme

/**
 * 区块 2（摇篮复现）：状态栏 + 动作按钮。
 *
 * - 状态栏展示「手动摇篮 / 录制中 / 录制完成 / 重播中 / 暂停」，初始为手动摇篮；
 * - 「录制」按钮为主操作（实心），点击后变色并显示「录制中」，20s 后由 ViewModel
 *   切到「录制完成」，按钮恢复为「录制」；录制中不允许重播 / 手动摇篮；
 * - 「手动摇篮」为次级操作（描边）；「重播 / 停止重播」合并为一个随状态切换的按钮；
 *   重播中仅允许按「停止重播」；
 * - 「停止重播」后进入「暂停」，提示用户按「手动摇篮」或「录制」继续；
 * - 未开始控制（streamOpen = false）时按钮置灰不可点击，并显示提示（仅 UI 层面禁用）。
 */
@Composable
fun CradleControlPanel(
    streamOpen: Boolean,
    cradleState: CradleState,
    onCommand: (CradleCommand) -> Unit,
    modifier: Modifier = Modifier
) {
    val recording = cradleState == CradleState.RECORDING
    val replaying = cradleState == CradleState.REPLAYING
    val paused = cradleState == CradleState.PAUSED

    // 录制中锁定重播 / 手动摇篮；重播中仅保留停止按钮可操作
    val recordEnabled = streamOpen && !replaying
    val manualEnabled = streamOpen && !recording && !replaying
    val replayToggleEnabled = streamOpen && !recording

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(16.dp)
            .testTag("CradleControlPanel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CradleStatusBar(state = cradleState)

        if (!streamOpen) {
            CradleHintBar(
                modifier = Modifier.testTag("CradleHint"),
                text = "未开始控制：开始控制后自动进入手动摇篮",
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (paused) {
            CradleHintBar(
                modifier = Modifier.testTag("CradlePausedHint"),
                text = "已暂停：请按「手动摇篮」或「录制」继续",
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }

        // 第一行：录制（主操作，双态） / 手动摇篮（次级操作）
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("CradleButton_RECORD"),
                enabled = recordEnabled,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (recording) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.primary,
                    contentColor = if (recording) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onPrimary
                ),
                onClick = { onCommand(CradleCommand.RECORD) }
            ) {
                if (recording) {
                    RecordingDot()
                }
                Text(
                    text = if (recording) "录制中" else "录制",
                    modifier = if (recording) Modifier.padding(start = 8.dp) else Modifier,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            OutlinedButton(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("CradleButton_MANUAL"),
                enabled = manualEnabled,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                onClick = { onCommand(CradleCommand.MANUAL) }
            ) {
                Text(
                    text = "手动摇篮",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // 第二行：重播 / 停止重播 合并的双态切换按钮
        FilledTonalButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("CradleButton_REPLAY"),
            enabled = replayToggleEnabled,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = if (replaying) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.secondaryContainer,
                contentColor = if (replaying) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSecondaryContainer
            ),
            onClick = {
                onCommand(if (replaying) CradleCommand.STOP_REPLAY else CradleCommand.REPLAY)
            }
        ) {
            Icon(
                imageVector = if (replaying) Icons.Filled.Close else Icons.Filled.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = if (replaying) "停止重播" else "重播",
                modifier = Modifier.padding(start = 6.dp),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

/**
 * 摇篮状态栏：左侧指示灯 + 状态名称，右侧当前状态文字。
 * 容器与文字颜色随状态柔和过渡，状态内容带淡入/上滑切换动画。
 */
@Composable
private fun CradleStatusBar(state: CradleState, modifier: Modifier = Modifier) {
    val containerColor by animateColorAsState(
        targetValue = state.containerColor(),
        animationSpec = tween(durationMillis = 250),
        label = "cradleStatusContainerColor"
    )
    val contentColor by animateColorAsState(
        targetValue = state.contentColor(),
        animationSpec = tween(durationMillis = 250),
        label = "cradleStatusContentColor"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("CradleStatus"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AnimatedContent(
            targetState = state,
            modifier = Modifier.fillMaxWidth(),
            transitionSpec = {
                (fadeIn(tween(durationMillis = 200)) +
                    slideInVertically(tween(durationMillis = 200)) { it / 3 })
                    .togetherWith(fadeOut(tween(durationMillis = 120)))
            },
            label = "cradleStatusContent"
        ) { targetState ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (targetState == CradleState.RECORDING) {
                    // 录制中使用实心圆点作为指示灯
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(contentColor)
                    )
                } else {
                    Icon(
                        imageVector = targetState.icon(),
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "摇篮状态",
                    modifier = Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor.copy(alpha = 0.75f)
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = targetState.label(),
                    modifier = Modifier.testTag("CradleStatusText"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor
                )
            }
        }
    }
}

/** 带背景与图标的提示条，用于「未开始控制」「暂停」等状态说明。 */
@Composable
private fun CradleHintBar(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Info,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            modifier = Modifier
                .padding(start = 8.dp)
                .weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = contentColor
        )
    }
}

/** 录制中的脉冲指示点：透明度呼吸，强化「正在录制」的感知。 */
@Composable
private fun RecordingDot(modifier: Modifier = Modifier) {
    val alpha by rememberInfiniteTransition(label = "recordingPulse")
        .animateFloat(
            initialValue = 1f,
            targetValue = 0.3f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 700),
                repeatMode = RepeatMode.Reverse
            ),
            label = "recordingDotAlpha"
        )
    Box(
        modifier = modifier
            .size(9.dp)
            .clip(CircleShape)
            .background(LocalContentColor.current.copy(alpha = alpha))
    )
}

internal fun CradleState.label(): String = when (this) {
    CradleState.MANUAL -> "手动摇篮"
    CradleState.RECORDING -> "录制中"
    CradleState.RECORDED -> "录制完成"
    CradleState.REPLAYING -> "重播中"
    CradleState.PAUSED -> "暂停"
}

private fun CradleState.icon(): ImageVector = when (this) {
    CradleState.MANUAL -> Icons.Filled.Info
    CradleState.RECORDING -> Icons.Filled.Info // 录制中使用圆点，此分支仅保证 when 穷尽
    CradleState.RECORDED -> Icons.Filled.CheckCircle
    CradleState.REPLAYING -> Icons.Filled.PlayArrow
    CradleState.PAUSED -> Icons.Filled.Info
}

@Composable
private fun CradleState.containerColor(): Color = when (this) {
    CradleState.MANUAL -> MaterialTheme.colorScheme.surfaceContainerHighest
    CradleState.RECORDING -> MaterialTheme.colorScheme.primaryContainer
    CradleState.RECORDED -> MaterialTheme.colorScheme.secondaryContainer
    CradleState.REPLAYING -> MaterialTheme.colorScheme.primaryContainer
    CradleState.PAUSED -> MaterialTheme.colorScheme.tertiaryContainer
}

@Composable
private fun CradleState.contentColor(): Color = when (this) {
    CradleState.MANUAL -> MaterialTheme.colorScheme.onSurfaceVariant
    CradleState.RECORDING -> MaterialTheme.colorScheme.onPrimaryContainer
    CradleState.RECORDED -> MaterialTheme.colorScheme.onSecondaryContainer
    CradleState.REPLAYING -> MaterialTheme.colorScheme.onPrimaryContainer
    CradleState.PAUSED -> MaterialTheme.colorScheme.onTertiaryContainer
}

@Preview(showBackground = true)
@Composable
private fun CradleControlPanelPreview() {
    SensaGramTheme {
        CradleControlPanel(
            streamOpen = true,
            cradleState = CradleState.MANUAL,
            onCommand = {}
        )
    }
}
