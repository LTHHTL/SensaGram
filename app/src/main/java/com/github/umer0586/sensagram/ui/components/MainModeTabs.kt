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

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.umer0586.sensagram.data.model.MainMode
import com.github.umer0586.sensagram.ui.theme.SensaGramTheme

/**
 * 区块 1：顶层主模式 Tab，4 选 1 互斥单选（策略选择，不是开关）。
 * 未开始控制时可预选并持久化，开始控制后生效；
 * 推流中切换时先下发停止报文，500ms 后再下发新模式的模式报文。
 *
 * 视觉：整宽胶囊分段控件，选中项实心主色、白字，切换时颜色柔和过渡。
 */
@Composable
fun MainModeTabs(
    selectedMode: MainMode,
    onModeSelected: (MainMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val modes = MainMode.entries

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(4.dp)
            .testTag("MainModeTabs"),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        modes.forEach { mode ->
            val selected = mode == selectedMode
            val containerColor by animateColorAsState(
                targetValue = if (selected) MaterialTheme.colorScheme.primary
                else Color.Transparent,
                animationSpec = tween(durationMillis = 200),
                label = "modeTabContainerColor"
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(durationMillis = 200),
                label = "modeTabContentColor"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(containerColor)
                    .selectable(
                        selected = selected,
                        onClick = { onModeSelected(mode) },
                        role = Role.Tab
                    )
                    .padding(vertical = 9.dp)
                    .testTag("MainModeTab_${mode.name}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mode.label(),
                    maxLines = 1,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = contentColor,
                    textAlign = TextAlign.Center
                )
            }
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
