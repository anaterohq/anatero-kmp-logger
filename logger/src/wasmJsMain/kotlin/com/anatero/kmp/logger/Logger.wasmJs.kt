@file:OptIn(ExperimentalWasmJsInterop::class)

package com.anatero.kmp.logger

import kotlin.js.ExperimentalWasmJsInterop

internal actual fun platformLog(level: LogLevel, tag: String, message: String, throwable: Throwable?) {
    val text = buildString {
        append('[').append(tag).append("] ").append(message)
        if (throwable != null) append('\n').append(throwable.stackTraceToString())
    }
    when (level) {
        LogLevel.Debug -> consoleLog(text)
        LogLevel.Info -> consoleInfo(text)
        LogLevel.Warn -> consoleWarn(text)
        LogLevel.Error -> consoleError(text)
    }
}

private fun consoleLog(text: String): Unit = js("console.log(text)")

private fun consoleInfo(text: String): Unit = js("console.info(text)")

private fun consoleWarn(text: String): Unit = js("console.warn(text)")

private fun consoleError(text: String): Unit = js("console.error(text)")
