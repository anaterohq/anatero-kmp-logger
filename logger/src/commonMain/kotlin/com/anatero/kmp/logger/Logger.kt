package com.anatero.kmp.logger

/**
 * The logger of an app, on every platform. The app makes one with [Logger] at startup and injects it where it
 * logs, so a test passes its own.
 *
 * ```
 * logger.d("Notes", "Loaded ${notes.size} notes")
 * logger.e("Notes", "Sync failed", error)
 * ```
 *
 * Use one constant tag per file, such as the feature or the class name. Never log tokens, emails, names or
 * response bodies: ids alone are fine.
 */
public interface Logger {
    /** The least serious level that is logged. Anything below it is dropped. */
    public val minLevel: LogLevel

    /** Logs [message] under [tag] at [level], with the [throwable] that caused it if there is one. */
    public fun log(level: LogLevel, tag: String, message: String, throwable: Throwable?)
}

/**
 * A [Logger] that writes each log at [minLevel] or above to the platform's own log (Logcat on Android, `NSLog` on
 * iOS, the standard output and error streams on the JVM, the browser console on the web), then to each of [sinks].
 * A sink that throws is reported to the platform log and skipped for that log; the other sinks still get it.
 *
 * A release build passes [LogLevel.Warn]: `Logger(minLevel = if (debug) LogLevel.Debug else LogLevel.Warn)`.
 */
public fun Logger(minLevel: LogLevel = LogLevel.Debug, sinks: List<LogSink> = emptyList()): Logger =
    PlatformLogger(minLevel, sinks.toList())

/** Whether a log at [level] would be kept under [Logger.minLevel]. */
public fun Logger.isLoggable(level: LogLevel): Boolean = level >= minLevel

/** Logs [message] under [tag] at [LogLevel.Debug], with the [throwable] that caused it if there is one. */
public fun Logger.d(tag: String, message: String, throwable: Throwable? = null) {
    log(LogLevel.Debug, tag, message, throwable)
}

/**
 * Logs the result of [message] under [tag] at [LogLevel.Debug]. [message] is not called when debug logs are
 * dropped, so building an expensive message costs nothing in release.
 */
public inline fun Logger.d(tag: String, message: () -> String) {
    if (isLoggable(LogLevel.Debug)) d(tag, message())
}

/** Logs [message] under [tag] at [LogLevel.Info], with the [throwable] that caused it if there is one. */
public fun Logger.i(tag: String, message: String, throwable: Throwable? = null) {
    log(LogLevel.Info, tag, message, throwable)
}

/** Logs [message] under [tag] at [LogLevel.Warn], with the [throwable] that caused it if there is one. */
public fun Logger.w(tag: String, message: String, throwable: Throwable? = null) {
    log(LogLevel.Warn, tag, message, throwable)
}

/** Logs [message] under [tag] at [LogLevel.Error], with the [throwable] that caused it if there is one. */
public fun Logger.e(tag: String, message: String, throwable: Throwable? = null) {
    log(LogLevel.Error, tag, message, throwable)
}

private class PlatformLogger(override val minLevel: LogLevel, private val sinks: List<LogSink>) : Logger {
    override fun log(level: LogLevel, tag: String, message: String, throwable: Throwable?) {
        if (!isLoggable(level)) return
        platformLog(level, tag, message, throwable)
        for (sink in sinks) {
            try {
                sink.log(level, tag, message, throwable)
            } catch (e: Exception) {
                platformLog(LogLevel.Error, SINK_FAILED_TAG, "A LogSink failed on a log tagged $tag", e)
            }
        }
    }
}

private const val SINK_FAILED_TAG = "Logger"

internal expect fun platformLog(level: LogLevel, tag: String, message: String, throwable: Throwable?)
