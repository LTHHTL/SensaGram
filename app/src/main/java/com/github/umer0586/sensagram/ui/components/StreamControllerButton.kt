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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.umer0586.sensagram.ui.theme.onStopButtonBlue
import com.github.umer0586.sensagram.ui.theme.stopButtonBlue

@Composable
fun StreamControllerButton(
    isStreaming: Boolean,
    modifier: Modifier = Modifier,
    buttonSize: Dp = 100.dp,
    wide: Boolean = false,
    onStartSubmit: () -> Unit,
    onStopSubmit: () -> Unit
) {

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    // 按下时轻微缩放，增强“实体按键”的反馈
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "streamButtonScale"
    )

    Box(modifier = modifier) {

        Button(
            modifier = Modifier
                .then(
                    if (wide) Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                    else Modifier.size(buttonSize)
                )
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .align(alignment = Alignment.Center),
            shape = if (wide) RoundedCornerShape(22.dp) else CircleShape,
            interactionSource = interactionSource,
            colors = if (wide && isStreaming) {
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            } else if (isStreaming) {
                ButtonDefaults.buttonColors(
                    containerColor = stopButtonBlue,
                    contentColor = onStopButtonBlue
                )
            } else {
                ButtonDefaults.buttonColors()
            },
            contentPadding = if (wide) PaddingValues(horizontal = 18.dp, vertical = 8.dp)
            else PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = if (wide) 2.dp else 10.dp,
                pressedElevation = if (wide) 0.dp else 3.dp
            ),
            onClick = {

                if (!isStreaming)
                    onStartSubmit()
                else
                    onStopSubmit()
            }

        ) {
            if (wide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = if (isStreaming) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (isStreaming) "停止" else "开始推送",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isStreaming) "传感器数据正在发送" else "向目标设备发送传感器数据",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isStreaming) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        )
                    }
                    if (isStreaming) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp).testTag("CircularProgressIndicator"),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    }
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = if (isStreaming) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(25.dp)
                    )
                    Text(
                        text = if (isStreaming) "停止" else "开始推送",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        if (isStreaming && !wide)
            CircularProgressIndicator(
                modifier = Modifier
                    .size(buttonSize + 14.dp)
                    .align(alignment = Alignment.Center)
                    .testTag("CircularProgressIndicator"),
                color = onStopButtonBlue,
                strokeWidth = 3.dp
            )

    }

}

@Composable
@Preview
fun StreamControllerButtonPreview() {

    var isStreaming by remember {
        mutableStateOf(false)
    }

    StreamControllerButton(
        isStreaming = isStreaming,
        onStartSubmit = {
            isStreaming = true
        },
        onStopSubmit = {
            isStreaming = false
        }
    )


}
