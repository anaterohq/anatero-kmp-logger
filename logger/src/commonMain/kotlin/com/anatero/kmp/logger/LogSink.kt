package com.anatero.kmp.logger

/**
 * Receives every log that a [Logger] keeps, after the platform log has it.
 * Crash reporters pass one for breadcrumbs, dev tools to stream logs, support builds to write a file.
 *
 * It runs on the thread that logged, so it must be quick and must not log itself.
 */
public fun interface LogSink {
    /** Called for each kept log. [throwable] is what caused it, if the caller passed one. */
    public fun log(level: LogLevel, tag: String, message: String, throwable: Throwable?)
}
