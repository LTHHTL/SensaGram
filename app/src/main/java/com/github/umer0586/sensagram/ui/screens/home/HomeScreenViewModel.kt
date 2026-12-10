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
import com.github.umer0586.sensagram.data.model.CradleState
import com.github.umer0586.sensagram.data.model.MainMode
import com.github.umer0586.sensagram.data.repository.SettingsRepositoryImp
import com.github.umer0586.sensagram.data.service.SensorStreamingService
import com.github.umer0586.sensagram.data.service.StreamingServiceBindHelper
import com.github.umer0586.sensagram.data.streamer.StreamingInfo
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class HomeScreenUiState(
    val isStreaming: Boolean = false,
    val streamingInfo: StreamingInfo? = null,
    val selectedSensorsCount : Int = 0,
    val mainMode: MainMode = MainMode.SPEED,
    val cradleState: CradleState = CradleState.MANUAL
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

    // 用户最后一次点击的模式：同步判定重复点击 / 快速回切，
    // 避免依赖随着 DataStore 异步回流的 uiState.mainMode 产生竞态
    private var lastRequestedMode: MainMode? = null

    // 录制 20s 自动完成的计时任务，状态重置 / 切模式 / 停流时取消
    private var recordingTimerJob: Job? = null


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

            // 重连后照常回显推流状态，摇篮状态统一回到手动摇篮
            resetCradleState()
            _uiState.update {
                it.copy(
                    isStreaming = sensorStreamingService.isStreaming,
                    streamingInfo = sensorStreamingService.streamingInfo
                )
            }

            sensorStreamingService.streamingStateListener(
                onStart = { info ->
                    Log.d(TAG, "onStreamingStarted()")

                    resetCradleState()
                    _uiState.update {
                        it.copy(
                            isStreaming = true,
                            streamingInfo = info
                        )
                    }

                },
                onStop = {
                    Log.d(TAG, "onStreamingStopped()")
                    resetCradleState()
                    _uiState.update {
                        it.copy(
                            isStreaming = false,
                            streamingInfo = null
                        )
                    }
                },

                onError = {
                    Log.d(TAG, "onStreamingError()")

                    resetCradleState()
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
                // 顶层模式互斥切换：立即持久化新模式（进程被杀后，下次开流仍按该模式自动下发报文）；
                // 推流中的 stop → 缓冲 → 新模式报文时序由 Service 负责（见 switchMainMode）。
                val currentMode = lastRequestedMode ?: _uiState.value.mainMode
                if (event.mode == currentMode) return
                lastRequestedMode = event.mode

                // 切换模式后摇篮状态栏回到手动摇篮（录制计时一并取消）
                resetCradleState()

                viewModelScope.launch {
                    // 只写主模式键：不整体写回 Setting，避免与传感器选择等其他写入并发时
                    // 用旧值覆盖已选传感器列表（传感器列表为空会导致开流后只发命令、没有 IMU 数据）
                    settingsRepository.saveMainMode(event.mode)
                }

                if (::sensorStreamingService.isInitialized) {
                    sensorStreamingService.switchMainMode(event.mode)
                }
            }
            is HomeScreenEvent.OnCradleCommand -> {
                handleCradleCommand(event.command)
            }
        }
    }

    /**
     * 摇篮动作：先下发报文，再按 App 侧交互流程维护状态栏。
     * - 录制：进入「录制中」，20s 后自动切换为「录制完成」，期间限制其他操作；
     * - 重播：「重播中」，期间仅允许「停止重播」；
     * - 停止重播：进入「暂停」，提示用户按「手动摇篮」或「录制」继续；
     * - 手动摇篮：回到「手动摇篮」。
     * 报文本身不做互斥，冲突与真实动作由设备端负责，这里只约束 App 侧交互。
     */
    private fun handleCradleCommand(command: CradleCommand) {
        val current = _uiState.value.cradleState

        when {
            // 录制中：忽略重复录制，且不允许重播 / 手动摇篮 / 停止重播打断录制
            current == CradleState.RECORDING -> return
            // 重播中：仅允许「停止重播」
            current == CradleState.REPLAYING && command != CradleCommand.STOP_REPLAY -> return
        }

        // UI 层已保证 Stream 关闭时按钮不可点击；此处仅防服务未绑定
        if (::sensorStreamingService.isInitialized) {
            sensorStreamingService.sendCommand(ControlCommand.cradle(command))
        }

        when (command) {
            CradleCommand.RECORD -> {
                recordingTimerJob?.cancel()
                _uiState.update { it.copy(cradleState = CradleState.RECORDING) }
                recordingTimerJob = viewModelScope.launch {
                    delay(RECORDING_DURATION_MS)
                    _uiState.update { it.copy(cradleState = CradleState.RECORDED) }
                }
            }
            CradleCommand.MANUAL -> resetCradleState()
            CradleCommand.REPLAY -> {
                recordingTimerJob?.cancel()
                recordingTimerJob = null
                _uiState.update { it.copy(cradleState = CradleState.REPLAYING) }
            }
            // 停止重播后进入暂停状态，由用户选择「手动摇篮」或「录制」继续
            CradleCommand.STOP_REPLAY -> {
                recordingTimerJob?.cancel()
                recordingTimerJob = null
                _uiState.update { it.copy(cradleState = CradleState.PAUSED) }
            }
        }
    }

    private fun resetCradleState() {
        recordingTimerJob?.cancel()
        recordingTimerJob = null
        _uiState.update { it.copy(cradleState = CradleState.MANUAL) }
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

        // 录制固定时长：点击录制后 20s 自动视为录制完成
        private const val RECORDING_DURATION_MS = 20_000L
    }
}

