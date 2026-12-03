package com.github.umer0586.sensagram.data.repository

import com.github.umer0586.sensagram.data.model.MainMode
import com.github.umer0586.sensagram.data.model.Setting
import kotlinx.coroutines.flow.Flow


interface SettingsRepository {
    suspend fun saveSetting(setting: Setting)
    // 只写主模式键，避免“读出整个 Setting 再整体写回”与其他写入并发时丢失其他字段（如已选传感器）
    suspend fun saveMainMode(mainMode: MainMode)
    val setting : Flow<Setting>
}

