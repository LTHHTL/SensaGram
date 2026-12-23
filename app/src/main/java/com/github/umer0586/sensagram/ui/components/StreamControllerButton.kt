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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
                .size(buttonSize)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .align(alignment = Alignment.Center),
            shape = CircleShape,
            interactionSource = interactionSource,
            colors = if (isStreaming) {
                ButtonDefaults.buttonColors(
                    containerColor = stopButtonBlue,
                    contentColor = onStopButtonBlue
                )
            } else {
                ButtonDefaults.buttonColors()
            },
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 10.dp,
                pressedElevation = 3.dp
            ),
            onClick = {

                if (!isStreaming)
                    onStartSubmit()
                else
                    onStopSubmit()
            }

        ) {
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

        if (isStreaming)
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
