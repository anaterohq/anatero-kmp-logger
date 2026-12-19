package com.anatero.kmp.logger

import platform.Foundation.NSLog

internal actual fun platformLog(level: LogLevel, tag: String, message: String, throwable: Throwable?) {
    val text = buildString {
        append(level.name).append(" [").append(tag).append("] ").append(message)
        if (throwable != null) append('\n').append(throwable.stackTraceToString())
    }
    NSLog(text.replace("%", "%%"))
}
