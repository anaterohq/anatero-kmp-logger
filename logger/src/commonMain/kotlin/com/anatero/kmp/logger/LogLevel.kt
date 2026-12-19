package com.anatero.kmp.logger

/** How serious a log is, from the least to the most. */
public enum class LogLevel {
    /** Detail for whoever is debugging. Usually dropped in release, see [Logger.minLevel]. */
    Debug,

    /** A step worth seeing in release too, such as a sync that finished or a screen that opened. */
    Info,

    /** Something unexpected that the app recovered from. */
    Warn,

    /** Something failed. */
    Error,
}
