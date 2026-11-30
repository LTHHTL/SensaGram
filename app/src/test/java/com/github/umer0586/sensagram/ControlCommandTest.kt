package com.github.umer0586.sensagram

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.github.umer0586.sensagram.data.model.ControlCommand
import com.github.umer0586.sensagram.data.model.CradleCommand
import com.github.umer0586.sensagram.data.model.MainMode
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * 控制报文协议测试（纯 JVM，不依赖 Android 框架）。
 */
class ControlCommandTest {

    private val mapper = ObjectMapper()

    private fun parse(json: String): JsonNode = mapper.readTree(json)

    @Test
    fun stopCommand_hasCommandTypeAndStopCmd() {
        val node = parse(ControlCommand.stop())
        assertEquals("command", node["type"].asText())
        assertEquals("stop", node["cmd"].asText())
        assertEquals(2, node.size())
    }

    @Test
    fun mainModeCommands_carryNoPresetParameters() {
        listOf(
            MainMode.SPEED to "speed",
            MainMode.POSITION to "position",
            MainMode.PUSH_PULL to "push_pull"
        ).forEach { (mode, expectedCmd) ->
            val node = parse(ControlCommand.mainMode(mode))
            assertEquals("command", node["type"].asText())
            assertEquals(expectedCmd, node["cmd"].asText())
            // 不带预设参数：报文只含 type 与 cmd 两个字段
            assertEquals(2, node.size())
        }
    }

    @Test
    fun cradleCommands_mapToWireNames() {
        listOf(
            CradleCommand.RECORD to "cradle_record",
            CradleCommand.MANUAL to "cradle_manual",
            CradleCommand.REPLAY to "cradle_replay",
            CradleCommand.STOP_REPLAY to "cradle_stop_replay"
        ).forEach { (command, expectedCmd) ->
            val node = parse(ControlCommand.cradle(command))
            assertEquals("command", node["type"].asText())
            assertEquals(expectedCmd, node["cmd"].asText())
        }
    }

    @Test
    fun mainMode_wireNameRoundTrip_andUnknownFallbackToSpeed() {
        MainMode.entries.forEach { mode ->
            assertEquals(mode, MainMode.fromWireName(mode.wireName))
        }
        assertEquals(MainMode.SPEED, MainMode.fromWireName(null))
        assertEquals(MainMode.SPEED, MainMode.fromWireName("unknown"))
    }
}
