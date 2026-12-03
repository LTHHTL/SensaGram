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

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.github.umer0586.sensagram.data.model.MainMode
import com.github.umer0586.sensagram.ui.theme.SensaGramTheme

/**
 * 区块 1：顶层主模式 Tab，4 选 1 互斥单选（策略选择，不是开关）。
 * 未开始控制时可预选并持久化，开始控制后生效；
 * 推流中切换时先下发停止报文，500ms 后再下发新模式的模式报文。
 */
@Composable
fun MainModeTabs(
    selectedMode: MainMode,
    onModeSelected: (MainMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val modes = MainMode.entries

    TabRow(
        selectedTabIndex = modes.indexOf(selectedMode).coerceAtLeast(0),
        modifier = modifier
            .fillMaxWidth()
            .testTag("MainModeTabs")
    ) {
        modes.forEach { mode ->
            Tab(
                modifier = Modifier.testTag("MainModeTab_${mode.name}"),
                selected = mode == selectedMode,
                onClick = { onModeSelected(mode) },
                text = {
                    Text(
                        text = mode.label(),
                        maxLines = 1,
                        fontSize = 13.sp,
                        fontWeight = if (mode == selectedMode) FontWeight.SemiBold else FontWeight.Normal,
                        textAlign = TextAlign.Center
                    )
                }
            )
        }
    }
}

internal fun MainMode.label(): String = when (this) {
    MainMode.SPEED -> "速度控制"
    MainMode.POSITION -> "位置控制"
    MainMode.PUSH_PULL -> "推拉模式"
    MainMode.CRADLE -> "摇篮复现"
}

@Preview(showBackground = true)
@Composable
private fun MainModeTabsPreview() {
    SensaGramTheme {
        MainModeTabs(
            selectedMode = MainMode.SPEED,
            onModeSelected = {}
        )
    }
}
