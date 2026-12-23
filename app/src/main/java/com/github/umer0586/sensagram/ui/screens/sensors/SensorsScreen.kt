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

package com.github.umer0586.sensagram.ui.screens.sensors


import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.umer0586.sensagram.data.model.DeviceSensor
import com.github.umer0586.sensagram.data.model.fakeSensors
import com.github.umer0586.sensagram.ui.components.SensorsList
import com.github.umer0586.sensagram.ui.theme.SensaGramTheme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import kotlinx.coroutines.launch


@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun SensorsScreen(viewModel: SensorsScreenViewModel) {

    val uiState by viewModel.uiState.collectAsState()

    SensorScreenContent(
        sensors = viewModel.availableSensors,
        uiState = uiState,
        onUiEvent = viewModel::onUiEvent,
        locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    )

}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
private fun SensorScreenContent(
    sensors : List<DeviceSensor>,
    uiState: SensorScreenUiState,
    onUiEvent: (SensorScreenEvent) -> Unit,
    // Don't declare PermissionState as local variable as we can't use it in preview
    locationPermissionState: PermissionState? = null
){

    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    // Reference to sensor that was tapped by user
    var tappedSensor by remember { mutableStateOf<DeviceSensor?>(null) }
    var showPermissionAlert by remember { mutableStateOf(false) }



    SensorsList(
        modifier = Modifier.padding(10.dp),
        sensors = sensors,
        selectedSensors = uiState.selectedSensors,
        onItemCheckedChange = { sensor, checkState ->
            if(checkState)
                onUiEvent(SensorScreenEvent.OnSensorSelected(sensor))
            else
                onUiEvent(SensorScreenEvent.OnSensorDeselected(sensor))
        },
        onSensorItemTap = {
            tappedSensor = it

            scope.launch {
                showBottomSheet = true
                sheetState.show()
            }
        },
        gpsChecked = uiState.gpsChecked,
        onGPSCheckedChange = { checked ->
            locationPermissionState?.let { permissionState ->
                if(checked){

                    if(permissionState.status.isGranted)
                        onUiEvent(SensorScreenEvent.OnGPSCheckedChange(checked))
                    // If the user has denied the permission previously
                    // but did not select "Don't ask again,"
                    // we can request the permission again
                    else if (permissionState.status.shouldShowRationale)
                        permissionState.launchPermissionRequest()
                    // Permission has been denied permanently
                    else if (!permissionState.status.isGranted)
                        showPermissionAlert = true

                    permissionState.launchPermissionRequest()

                }else{
                    onUiEvent(SensorScreenEvent.OnGPSCheckedChange(checked))
                }

            }

        }
    )


    if (showPermissionAlert) {
        val context = LocalContext.current
        AlertDialog(
            title = { Text("需要位置权限") },
            text = { Text("请授予位置权限，以启用 GPS 数据推送。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val intent =
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", context.packageName, null)
                            }
                        context.startActivity(intent)
                    }
                ) { Text("打开系统设置") }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionAlert = false }) {
                    Text("取消")
                }
            },
            onDismissRequest = {
                showPermissionAlert = false
            },
        )
    }


    if (showBottomSheet) {
        ModalBottomSheet(
            sheetState = sheetState,
            onDismissRequest = {
                showBottomSheet = false
            }
        ) {
            tappedSensor?.let { sensor ->
                LazyColumn(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    item {
                        Text(
                            text = "传感器详情",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = sensor.name,
                            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(items = sensor.detail().toList()) { detail ->
                        ListItem(
                            headlineContent = {
                                Text(
                                    text = detail.first,
                                    style = MaterialTheme.typography.titleSmall
                                )
                            },
                            supportingContent = {
                                Text(
                                    text = detail.second.toString(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )
                    }
                }
            }
        }
    }

}



private fun DeviceSensor.detail() = mapOf(
    "最大量程" to maximumRange,
    "上报模式" to when (reportingMode) {
        0 -> "连续"
        1 -> "变化时触发"
        3 -> "特殊触发"
        else -> "未知"
    },
    "最大延迟" to "${maxDelay} 微秒",
    "最小延迟" to "${minDelay} 微秒",
    "厂商" to vendor,
    "功耗" to "${power} 毫安",
    "唤醒传感器" to if (isWakeUpSensor) "是" else "否"
)

@OptIn(ExperimentalPermissionsApi::class)
@SuppressLint("UnrememberedMutableState")
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SensorScreenContentPreview(){
    SensaGramTheme {
        SensorScreenContent(
            sensors = fakeSensors,
            uiState = SensorScreenUiState(
                selectedSensors = mutableStateListOf(fakeSensors[3])
            ),
            onUiEvent = {}
        )
    }
}


