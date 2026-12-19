package com.anatero.kmp.logger

internal actual fun platformLog(level: LogLevel, tag: String, message: String, throwable: Throwable?) {
    val stream = if (level < LogLevel.Warn) System.out else System.err
    stream.println("${level.name} [$tag] $message")
    throwable?.printStackTrace(stream)
}
