/*
 *     This file is a part of SensaGram (https://github.com/UmerCodez/SensaGram)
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

package com.github.umer0586.sensagram.data.service

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.github.umer0586.sensagram.MainActivity
import com.github.umer0586.sensagram.R
import com.github.umer0586.sensagram.data.model.ControlCommand
import com.github.umer0586.sensagram.data.model.CradleCommand
import com.github.umer0586.sensagram.data.model.MainMode
import com.github.umer0586.sensagram.data.model.toSensors
import com.github.umer0586.sensagram.data.repository.SettingsRepositoryImp
import com.github.umer0586.sensagram.data.streamer.SensorStreamer
import com.github.umer0586.sensagram.data.streamer.StreamingInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch


class SensorStreamingService : Service() {


    private var sensorStreamer: SensorStreamer? = null
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var sensorsSelectionJob: Job? = null
    private var modeSwitchJob: Job? = null

    private var streamingStartedCallBack: ((StreamingInfo) -> Unit)? = null
    private var streamingStoppedCallBack: (() -> Unit)? = null
    private var streamingErrorCallBack : ((Exception) -> Unit)? = null

    // —— 屏幕联动的休眠与推流策略 ——
    // 亮屏（无论 App 在前台还是后台）时持有 PARTIAL_WAKE_LOCK 持续推流；
    // 息屏时立即停止推流（发送 stop 报文、注销传感器、关闭 socket、移除通知）并释放唤醒锁，
    // 重新亮屏后保持停止，需用户手动点击「开始」恢复。屏幕监听仅在推流期间生效。
    private var streamingWakeLock: PowerManager.WakeLock? = null
    private var screenStateReceiver: BroadcastReceiver? = null
    private var screenReceiverRegistered = false

    var isStreaming: Boolean = false
        get() =  sensorStreamer?.isStreaming ?: false
        private set

    val streamingInfo : StreamingInfo?
        get() = sensorStreamer?.streamingInfo

    companion object {


        private val TAG: String = SensorStreamingService::class.java.getSimpleName()
        const val CHANNEL_ID = "SensGram-Notification-Channel"

        // cannot be zero
        const val ON_GOING_NOTIFICATION_ID = 332

        // 主模式切换时 stop 与 mode 报文之间的缓冲时间，等待设备停车
        private const val MODE_SWITCH_DELAY_MS = 500L


        // Broadcast intent action (published by other app's component) to stop server thread
        // TODO : Add broadcast listener
        // val ACTION_STOP_SERVER = "ACTION_STOP_SERVER_" + StreamingService::class.java.getName()
    }

    fun streamingStateListener(onStart: ((StreamingInfo) -> Unit)? = null, onStop: (() -> Unit)? = null, onError : ((Exception) -> Unit)? = null) {
        streamingStartedCallBack = onStart
        streamingStoppedCallBack = onStop
        streamingErrorCallBack = onError

    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate()")
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand()")
        handleAndroid8andAbove()

        scope.launch {
            startStreaming()
        }

        return START_NOT_STICKY
    }

    private suspend fun startStreaming() {

        sensorStreamer?.let {
            if(it.isStreaming) {
                Log.d(TAG, "startStreaming() : already streaming, returning without starting again")
                return
            }
        }

        val settingsRepository = SettingsRepositoryImp(applicationContext)
        val settings = settingsRepository.setting.first()

        sensorStreamer = SensorStreamer(
            context = applicationContext,
            address = settings.ipAddress,
            portNo = settings.portNo,
            samplingRate = settings.samplingRate,
            sensors = settings.selectedSensors.toSensors(applicationContext)
        )


        sensorsSelectionJob?.cancel()
        sensorsSelectionJob = scope.launch {

            launch {

                settingsRepository.setting.collect { settings ->
                    Log.d(TAG, "selected sensors ${settings.selectedSensors}")
                    sensorStreamer?.changeSensors(
                        settings.selectedSensors.toSensors(
                            applicationContext
                        )
                    )
                }
            }

            launch {
                settingsRepository.setting.collect { setting ->
                    Log.d(TAG, "GPS option enabled ${settings.gpsStreaming}")
                    if (setting.gpsStreaming) sensorStreamer?.enableGPSStreaming()
                    else sensorStreamer?.disableGPSStreaming()
                }
            }
        }

        sensorStreamer?.onStreamingStarted { info ->
            // 推流开始：按屏幕状态接管休眠策略（亮屏不休眠，息屏允许休眠）
            startKeepAwakeWhileScreenOn()
            streamingStartedCallBack?.invoke(info)
            val notificationIntent = Intent(applicationContext, MainActivity::class.java)
            val pendingIntent =
                PendingIntent.getActivity(
                    applicationContext,
                    0,
                    notificationIntent,
                    PendingIntent.FLAG_IMMUTABLE
                )

            val notificationBuilder = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
                .apply {
                    setSmallIcon(R.drawable.ic_launcher_foreground)
                    setContentTitle("Sending Sensor Data")
                    setContentText("Sending to ${info.address}:${info.portNo}")
                    setPriority(NotificationCompat.PRIORITY_DEFAULT) // Set the intent that will fire when the user taps the notification
                    setContentIntent(pendingIntent) // don't cancel notification when user taps it
                    setAutoCancel(false)
                }


            val notification = notificationBuilder.build()
            startForeground(ON_GOING_NOTIFICATION_ID, notification)
        }

        sensorStreamer?.onStreamingStopped {

            stopKeepAwake()
            streamingStoppedCallBack?.invoke()
            stopForeground()

        }
        sensorStreamer?.onError {
            streamingErrorCallBack?.invoke(it)
            stopForeground()
        }

        sensorStreamer?.startStreaming()

        // 开流成功后按当前主模式自动下发默认报文：
        // 速度 / 位置 / 推拉下发各自模式报文；摇篮复现下发 cradle_manual（手动摇篮），
        // 使设备端开流后立即进入手动跟随，而不是停在无指令的空闲状态。
        sensorStreamer?.sendCommand(defaultCommand(settings.mainMode))

    }

    /**
     * 各主模式的默认报文：
     * 摇篮复现没有独立的模式报文，默认进入手动摇篮（cradle_manual）。
     */
    private fun defaultCommand(mode: MainMode): String = when (mode) {
        MainMode.CRADLE -> ControlCommand.cradle(CradleCommand.MANUAL)
        else -> ControlCommand.mainMode(mode)
    }

    /**
     * 供绑定客户端（ViewModel）下发控制报文：停止 / 摇篮子指令等。
     * 流未开启时 SensorStreamer 内部会直接忽略。
     */
    fun sendCommand(jsonCommand: String) {
        sensorStreamer?.sendCommand(jsonCommand)
    }

    /**
     * 主模式切换：推流中先下发 stop 终止设备当前动作，
     * 缓冲 [MODE_SWITCH_DELAY_MS] 后再下发新模式的默认报文
     * （速度 / 位置 / 推拉 → 模式报文；摇篮复现 → cradle_manual）。
     * 快速连续切换时取消上一个延迟任务，保证最后一次选择生效。
     * 未推流时不发报文（socket 已关闭），开流时会按持久化的主模式自动下发。
     */
    fun switchMainMode(mode: MainMode) {
        modeSwitchJob?.cancel()

        if (!isStreaming) return

        sensorStreamer?.sendCommand(ControlCommand.stop())

        modeSwitchJob = scope.launch {
            delay(MODE_SWITCH_DELAY_MS)
            // 延迟期间可能已停流 / 服务销毁，发送前再校验一次
            if (isStreaming) {
                sensorStreamer?.sendCommand(defaultCommand(mode))
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy()")
        // 服务销毁（如 App 被划掉）时也尽力下发 stop，避免设备带着旧动作继续运行
        sensorStreamer?.stopStreaming(ControlCommand.stop())
        stopKeepAwake()
        stopForeground()
        scope.cancel()

    }

    /**
     * 开始监听屏幕状态并持有唤醒锁：
     * - 屏幕亮（App 在前台或后台）：持有 PARTIAL_WAKE_LOCK，传感器采集与 UDP 发送不被休眠中断；
     * - 屏幕灭（息屏）：立即停止推流并释放唤醒锁，允许设备进入休眠；
     *   重新亮屏后保持停止状态，由用户手动点击「开始」恢复推流。
     * 仅在推流期间生效，停流 / 服务销毁时统一注销与释放。
     */
    private fun startKeepAwakeWhileScreenOn() {
        if (screenReceiverRegistered) return

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    // 亮屏：仅在仍在推流（如息屏停流的边缘情况）时补持锁；
                    // 正常流程下息屏已停流，需用户手动点击「开始」才会重新推流
                    Intent.ACTION_SCREEN_ON -> if (isStreaming) acquireStreamingWakeLock()
                    // 息屏：立即停止推流并释放唤醒锁，设备与 App 都进入空闲状态，
                    // 避免 CPU 休眠后数据发不出去、UI 却仍显示推流中
                    Intent.ACTION_SCREEN_OFF -> {
                        releaseStreamingWakeLock()
                        if (isStreaming) stopStreaming()
                    }
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }
        ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        screenStateReceiver = receiver
        screenReceiverRegistered = true

        // 按当前屏幕状态初始化（推流开始时屏幕可能已经是亮的）
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        if (powerManager.isInteractive) acquireStreamingWakeLock()
    }

    /** 注销屏幕监听并释放唤醒锁，可重复调用。停流 / 服务销毁时调用。 */
    private fun stopKeepAwake() {
        if (screenReceiverRegistered) {
            screenStateReceiver?.let { unregisterReceiver(it) }
            screenStateReceiver = null
            screenReceiverRegistered = false
        }
        releaseStreamingWakeLock()
    }

    @SuppressLint("WakelockTimeout")
    private fun acquireStreamingWakeLock() {
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        val lock = streamingWakeLock ?: powerManager
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "SensaGram::SensorStreamingWakeLock")
            .apply { setReferenceCounted(false) }
            .also { streamingWakeLock = it }
        if (!lock.isHeld) lock.acquire()
    }

    private fun releaseStreamingWakeLock() {
        streamingWakeLock?.let { if (it.isHeld) it.release() }
    }

    // Binder given to clients
    private val binder: IBinder = LocalBinder()

    /*
    * For Android 8 and above there is a framework restriction which required service.startForeground()
    * method to be called within five seconds after call to Context.startForegroundService()
    * so make sure we call this method even if we are returning from service.onStartCommand() without calling
    * service.startForeground()
    *
    * */
    private fun handleAndroid8andAbove() {
        val TEMP_NOTIFICATION_ID = 421

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val tempNotification = NotificationCompat.Builder(
                applicationContext, CHANNEL_ID
            )
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("")
                .setContentText("").build()
            startForeground(TEMP_NOTIFICATION_ID, tempNotification)
            //stopForeground(true)
            stopForeground()
        }
    }

    private fun createNotificationChannel() {
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is new and not in the support library
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Log.d(TAG, "createNotificationChannel() called")
            val name: CharSequence = "Sensor-Streamer"
            val description = "Notifications from SensorStreamer"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, name, importance)
            channel.description = description
            // Register the channel with the system; you can't change the importance
            // or other notification behaviors after this
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    @Suppress("DEPRECATION")
    private fun stopForeground() {
        /*
        If the device is running an older version of Android,
        we fallback to stopForeground(true) to remove the service from the foreground and dismiss the ongoing notification.
        Although it shows as deprecated, it should still work as expected on API level 21 (Android 5).
         */

        // for Android 7 and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N)
            stopForeground(STOP_FOREGROUND_REMOVE)
        else
        // This method was deprecated in API level 33.
        // Ignore deprecation message as there is no other alternative method for Android 6 and lower
            stopForeground(true)
    }

    fun stopStreaming() {
        modeSwitchJob?.cancel()
        // 停止控制：先下发 stop（在关闭 socket 前于发送线程出队），再停止推流
        sensorStreamer?.stopStreaming(ControlCommand.stop())
        // 停流后不再需要保持唤醒
        stopKeepAwake()
        // We stop the service's foreground status but keep it running in the background.
        // In other words, we call stopForeground() but not stopSelf().
        stopForeground()

    }

    override fun onBind(intent: Intent) = binder

    /**
     * Class used for the client Binder.  Because we know this service always
     * runs in the same process as its clients, we don't need to deal with IPC.
     */
    inner class LocalBinder : Binder() {


        // Return this instance of LocalService so clients can call public methods
        val service: SensorStreamingService
            get() = this@SensorStreamingService // Return this instance of LocalService so clients can call public methods

    }
}