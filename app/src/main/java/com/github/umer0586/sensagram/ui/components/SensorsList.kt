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

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.umer0586.sensagram.data.model.DeviceSensor
import com.github.umer0586.sensagram.data.model.fakeSensors
import com.github.umer0586.sensagram.ui.theme.SensaGramTheme


@Composable
fun SensorsList(
    sensors: List<DeviceSensor>,
    modifier: Modifier = Modifier,
    selectedSensors: List<DeviceSensor>,
    onItemCheckedChange : ((DeviceSensor, Boolean) -> Unit)? = null,
    onSensorItemTap: ((DeviceSensor) -> Unit)? = null,
    gpsChecked : Boolean = false,
    onGPSCheckedChange : ((Boolean) -> Unit)? = null
) {

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)

    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "设备传感器",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "选择要实时发送的数据，点按条目查看详情",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "已选 ${selectedSensors.size + if (gpsChecked) 1 else 0}",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        sensors.forEach { sensorItem ->
            var checkState by remember(key1 = selectedSensors.contains(sensorItem)) {
                mutableStateOf(selectedSensors.contains(sensorItem))
            }
            SensorItem(
                sensor = sensorItem,
                checked = checkState,
                onCheckedChange = {
                    checkState = it
                    onItemCheckedChange?.invoke(sensorItem,it)

                },
                onTap = {
                    onSensorItemTap?.invoke(it)
                }
            )
        }

        GPSSensorSwitch(
            checked = gpsChecked,
            onCheckedChange = {
                onGPSCheckedChange?.invoke(it)
            }
        )

    }


}

@Composable
private fun GPSSensorSwitch(
    modifier: Modifier = Modifier,
    checked : Boolean,
    onCheckedChange : (Boolean) -> Unit
){
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (checked) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            headlineContent = {
                Text("位置服务（GPS）", style = MaterialTheme.typography.titleSmall)
            },
            supportingContent = {
                Text(
                    "定位数据 · android.gps",
                    fontWeight = if (checked) FontWeight.SemiBold else null,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingContent = {
                Switch(
                    checked = checked,
                    onCheckedChange = onCheckedChange
                )
            }
        )
    }
}

@Composable
private fun SensorItem(
    sensor: DeviceSensor,
    modifier: Modifier = Modifier,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onTap: ((DeviceSensor) -> Unit)? = null
) {


    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onTap?.invoke(sensor) },
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (checked) 4.dp else 1.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (checked) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            headlineContent = {
                AutoResizeText(
                    text = sensor.name,
                    maxLines = 1,
                    fontSizeRange = FontSizeRange(min = 13.sp, max = 16.sp)
                )
            },
            supportingContent = {
                AutoResizeText(
                    text = "类型 · ${sensor.stringType}",
                    fontWeight = if (checked) FontWeight.SemiBold else null,
                    maxLines = 1,
                    fontSizeRange = FontSizeRange(min = 10.sp, max = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingContent = {
                Switch(
                    checked = checked,
                    onCheckedChange = onCheckedChange
                )
            }
        )
    }


}
@Preview(showBackground = true)
@Composable
fun SensorsListPreview(){
    
    SensaGramTheme {
        SensorsList(
            sensors = fakeSensors,
            selectedSensors = listOf(fakeSensors[0], fakeSensors[2]),
            onItemCheckedChange = { _, _ -> },
            onSensorItemTap = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SensorItemPreview(){

    SensaGramTheme(dynamicColor = false) {
        SensorItem(
            sensor = fakeSensors[0],
            checked = true,
            onCheckedChange = {},
            onTap = {}
        )
    }
}

@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES)
@Composable
fun SensorItemPreviewNightMode(){

    SensaGramTheme(dynamicColor = false) {
        SensorItem(
            sensor = fakeSensors[0],
            checked = true,
            onCheckedChange = {},
            onTap = {}
        )
    }
}
