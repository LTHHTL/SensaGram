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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.umer0586.sensagram.data.model.CradleCommand
import com.github.umer0586.sensagram.ui.theme.SensaGramTheme

/**
 * 区块 2（摇篮复现）：2x2 动作按钮。
 * 点击 = 直接下发对应报文，App 不做互斥、不锁按钮、不做状态流转。
 * 唯一约束：未开始控制（streamOpen = false）时置灰不可点击，并显示提示（仅 UI 层面禁用）。
 */
@Composable
fun CradleControlPanel(
    streamOpen: Boolean,
    onCommand: (CradleCommand) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .testTag("CradleControlPanel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!streamOpen) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("CradleHint"),
                text = "未开始控制：开始控制后自动进入手动摇篮",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        CradleCommand.entries.chunked(2).forEach { rowCommands ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowCommands.forEach { command ->
                    FilledTonalButton(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("CradleButton_${command.name}"),
                        enabled = streamOpen,
                        shape = RoundedCornerShape(14.dp),
                        colors = if (command == CradleCommand.STOP_REPLAY) {
                            ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            )
                        } else {
                            ButtonDefaults.filledTonalButtonColors()
                        },
                        onClick = { onCommand(command) }
                    ) {
                        Text(
                            text = command.label(),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

private fun CradleCommand.label(): String = when (this) {
    CradleCommand.RECORD -> "录制"
    CradleCommand.MANUAL -> "手动摇篮"
    CradleCommand.REPLAY -> "重播"
    CradleCommand.STOP_REPLAY -> "停止重播"
}

@Preview(showBackground = true)
@Composable
private fun CradleControlPanelPreview() {
    SensaGramTheme {
        CradleControlPanel(streamOpen = true, onCommand = {})
    }
}
