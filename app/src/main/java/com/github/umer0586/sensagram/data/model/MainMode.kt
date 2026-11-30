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
 * 顶层主模式（4 选 1，互斥）。
 * wireName 用于组装下发给设备的报文以及 DataStore 持久化。
 */
enum class MainMode(val wireName: String) {
    SPEED("speed"),
    POSITION("position"),
    PUSH_PULL("push_pull"),
    CRADLE("cradle");

    companion object {
        fun fromWireName(name: String?): MainMode =
            entries.firstOrNull { it.wireName == name } ?: SPEED
    }
}
