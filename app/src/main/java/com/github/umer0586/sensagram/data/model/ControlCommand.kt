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

package com.github.umer0586.sensagram.data.model

import com.github.umer0586.sensagram.data.util.JsonUtil

/**
 * 摇篮复现的 4 个子指令。点击按钮直接下发对应报文，
 * App 不做互斥 / 状态流转，冲突与状态管理由设备端负责。
 */
enum class CradleCommand(val cmd: String) {
    RECORD("cradle_record"),
    MANUAL("cradle_manual"),
    REPLAY("cradle_replay"),
    STOP_REPLAY("cradle_stop_replay")
}

/**
 * 控制报文组装。JSON 格式，经现有 UDP socket 发往与传感器数据相同的目标地址。
 * 速度 / 位置 / 推拉模式不带预设参数，报文只含 type 与 cmd 两个字段。
 *
 * 示例：
 * {"type":"command","cmd":"stop"}
 * {"type":"command","cmd":"speed"}
 * {"type":"command","cmd":"cradle_record"}
 */
object ControlCommand {

    fun stop(): String = build("stop")

    fun mainMode(mode: MainMode): String = build(mode.wireName)

    fun cradle(command: CradleCommand): String = build(command.cmd)

    private fun build(cmd: String): String =
        JsonUtil.toJSON(
            mapOf(
                "type" to "command",
                "cmd" to cmd
            )
        )
}
