package com.anatero.kmp.logger

internal actual fun platformLog(level: LogLevel, tag: String, message: String, throwable: Throwable?) {
    val text = buildString {
        append('[').append(tag).append("] ").append(message)
        if (throwable != null) append('\n').append(throwable.stackTraceToString())
    }
    when (level) {
        LogLevel.Debug -> console.log(text)
        LogLevel.Info -> console.info(text)
        LogLevel.Warn -> console.warn(text)
        LogLevel.Error -> console.error(text)
    }
}
