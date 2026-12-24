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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.github.umer0586.sensagram.ui.theme.SensaGramTheme


@Composable
fun EditTextPreference(
    title: String,
    summary: String,
    label: String,
    modifier: Modifier = Modifier,
    editMode: Boolean = false,
    isError: Boolean = false,
    errorText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    value: String,
    onValueChange: (String) -> Unit,
    onSavedPressed: ((String) -> Unit)? = null,
    onCancelledPressed: (() -> Unit)? = null,
    onEditPressed: (() -> Unit)? = null,


    ) {
    ElevatedCard(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        ListItem(
            colors = ListItemDefaults.colors(
                containerColor = Color.Transparent
            ),
            headlineContent = {
                if (editMode) {
                    OutlinedTextField(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("TextField"),
                        value = value,
                        onValueChange = onValueChange,
                        isError = isError,
                        label = { Text(label) },
                        trailingIcon = {
                            if (isError) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        },
                        supportingText = {
                            if (isError && errorText != null) Text(errorText)
                        },
                        keyboardOptions = keyboardOptions,
                        shape = RoundedCornerShape(14.dp)
                    )
                } else {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            },
            supportingContent = {
                if (!editMode) {
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AnimatedVisibility(editMode, enter = slideInVertically()) {
                    Row {
                        TextButton(
                            onClick = { onSavedPressed?.invoke(value) },
                            enabled = !isError
                        ) {
                            Text("保存")
                        }

                        TextButton(
                            modifier = Modifier.testTag("CancelButton-$title"),
                            onClick = { onCancelledPressed?.invoke() }
                        ) {
                            Text("取消")
                        }
                    }
                }
            },
            trailingContent = {
                if (!editMode) {
                    IconButton(onClick = { onEditPressed?.invoke() }) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "编辑",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EditTextPreferencePreview(){
    var text by remember { mutableStateOf("") }
    var editMode by remember { mutableStateOf(false) }
    SensaGramTheme {

        Column(modifier = Modifier.fillMaxSize()) {
            EditTextPreference(
                title = "设置项",
                summary = "当前值",
                label = "输入内容",
                isError = text == "error",
                value = text,
                onValueChange = { text = it },
                editMode = false,

            )

            EditTextPreference(
                title = "设置项",
                summary = "当前值",
                label = "输入内容",
                value = text,
                onValueChange = { text = it },
                editMode = true,

                )

            EditTextPreference(
                title = "设置项",
                summary = "当前值",
                label = "输入内容",
                isError = true,
                errorText = "输入内容无效",
                value = text,
                onValueChange = { text = it },
                editMode = true,

                )
        }

    }
}