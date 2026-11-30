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

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.github.umer0586.sensagram.data.model.ControlCommand
import com.github.umer0586.sensagram.data.model.CradleCommand
import com.github.umer0586.sensagram.data.model.MainMode
import com.github.umer0586.sensagram.data.repository.SettingsRepositoryImp
import com.github.umer0586.sensagram.data.service.SensorStreamingService
import com.github.umer0586.sensagram.data.service.StreamingServiceBindHelper
import com.github.umer0586.sensagram.data.streamer.StreamingInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class HomeScreenUiState(
    val isStreaming: Boolean = false,
    val streamingInfo: StreamingInfo? = null,
    val selectedSensorsCount : Int = 0,
    val mainMode: MainMode = MainMode.SPEED
)

sealed interface HomeScreenEvent {
    data object OnStartSubmit : HomeScreenEvent
    data object OnStopSubmit : HomeScreenEvent
    data class OnModeSelected(val mode: MainMode) : HomeScreenEvent
    data class OnCradleCommand(val command: CradleCommand) : HomeScreenEvent
}


class HomeScreenViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(HomeScreenUiState())
    val uiState = _uiState.asStateFlow()


    private val appContext: Context
        get() = getApplication<Application>().applicationContext


    private val streamingServiceBindHelper = StreamingServiceBindHelper(appContext)
    private val settingsRepository = SettingsRepositoryImp(appContext)

    @SuppressLint("StaticFieldLeak")
    private lateinit var sensorStreamingService: SensorStreamingService


    init {


        viewModelScope.launch {
            settingsRepository.setting.collect{ settings ->
                val selectedSensorsCount = settings.selectedSensors.count() + if (settings.gpsStreaming) 1 else 0
                _uiState.update {
                    it.copy(
                        selectedSensorsCount = selectedSensorsCount,
                        mainMode = settings.mainMode
                    )
                }
            }
        }

        streamingServiceBindHelper.onStreamingServiceConnected { service : SensorStreamingService ->
            Log.d(TAG, "onServiceConnected()")
            sensorStreamingService = service

            _uiState.update {
                it.copy(
                    isStreaming = sensorStreamingService.isStreaming,
                    streamingInfo = sensorStreamingService.streamingInfo
                )
            }

            sensorStreamingService.streamingStateListener(
                onStart = { info ->
                    Log.d(TAG, "onStreamingStarted()")

                    _uiState.update {
                        it.copy(
                            isStreaming = true,
                            streamingInfo = info
                        )
                    }

                },
                onStop = {
                    Log.d(TAG, "onStreamingStopped()")
                    _uiState.update {
                        it.copy(
                            isStreaming = false,
                            streamingInfo = null
                        )
                    }
                },

                onError = {
                    Log.d(TAG, "onStreamingError()")

                    _uiState.update {
                        it.copy(
                            isStreaming = false,
                            streamingInfo = null
                        )
                    }

                    onError?.invoke(it)
                }

            )

        }



        streamingServiceBindHelper.bindToService()

    }

    fun onUiEvent(event : HomeScreenEvent){
        when(event){
            is HomeScreenEvent.OnStartSubmit -> {
                Log.d(TAG, "starting foreground service")
                val intent = Intent(appContext, SensorStreamingService::class.java)
                ContextCompat.startForegroundService(appContext, intent)
            }
            HomeScreenEvent.OnStopSubmit -> {
                Log.d(TAG, "stopping foreground service")
                sensorStreamingService.stopStreaming()
                //applicationContext.stopService(Intent(applicationContext, StreamingService::class.java))
            }
            is HomeScreenEvent.OnModeSelected -> {
                // 顶层模式互斥切换：正在推流时先下发停止报文，终止设备正在执行的动作；
                // Stream 关闭时不发报文（socket 已关闭），仅更新并持久化模式。
                if (event.mode != _uiState.value.mainMode) {
                    if (_uiState.value.isStreaming && ::sensorStreamingService.isInitialized) {
                        sensorStreamingService.sendCommand(ControlCommand.stop())
                    }
                    viewModelScope.launch {
                        val current = settingsRepository.setting.first()
                        settingsRepository.saveSetting(current.copy(mainMode = event.mode))
                    }
                }
            }
            is HomeScreenEvent.OnCradleCommand -> {
                // 点击 = 直接下发报文，不做互斥 / 状态校验，设备端负责冲突与状态管理。
                // UI 层已保证 Stream 关闭时按钮不可点击；此处仅防服务未绑定。
                if (::sensorStreamingService.isInitialized) {
                    sensorStreamingService.sendCommand(ControlCommand.cradle(event.command))
                }
            }
        }
    }

    override fun onCleared() {
        Log.d(TAG, "onCleared()")
        sensorStreamingService.streamingStateListener(onStart = null, onStop = null, onError = null)
        streamingServiceBindHelper.unBindFromService()
    }

    private var onError : ((Exception) -> Unit)? = null
    fun onError(callBack: ((Exception) -> Unit)?){
        onError = callBack
    }

    companion object {
        private val TAG = HomeScreenViewModel::class.java.simpleName
    }
}

