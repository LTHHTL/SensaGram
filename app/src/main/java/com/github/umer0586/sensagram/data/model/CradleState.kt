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

/**
 * 摇篮复现 App 侧交互状态（仅用于界面展示，不等同于设备端真实状态）。
 *
 * 流转：手动摇篮 →（录制）→ 录制中 →（20s 后自动）→ 录制完成
 *      录制完成 / 手动摇篮 →（重播）→ 重播中 →（停止重播）→ 暂停
 *      暂停 →（手动摇篮 / 录制）→ 手动摇篮 / 录制中
 * 切换主模式、断开连接或重新连接时统一回到 [MANUAL]。
 */
enum class CradleState {
    MANUAL,
    RECORDING,
    RECORDED,
    REPLAYING,
    PAUSED
}
