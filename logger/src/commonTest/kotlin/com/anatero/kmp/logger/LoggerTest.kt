package com.anatero.kmp.logger

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class LoggerTest {

    private data class Entry(val level: LogLevel, val tag: String, val message: String, val throwable: Throwable?)

    private class RecordingSink : LogSink {
        val entries = mutableListOf<Entry>()

        override fun log(level: LogLevel, tag: String, message: String, throwable: Throwable?) {
            entries += Entry(level, tag, message, throwable)
        }
    }

    private val sink = RecordingSink()
    private val logger = Logger(sinks = listOf(sink))

    @Test
    fun aRecordingSinkReceivesWhatWasLogged() {
        val error = IllegalStateException("boom")

        logger.d("Notes", "Loaded 3 notes")
        logger.w("Notes", "Slow sync")
        logger.e("Notes", "Sync failed", error)

        assertEquals(
            listOf(
                Entry(LogLevel.Debug, "Notes", "Loaded 3 notes", null),
                Entry(LogLevel.Warn, "Notes", "Slow sync", null),
                Entry(LogLevel.Error, "Notes", "Sync failed", error),
            ),
            sink.entries,
        )
        assertSame(error, sink.entries.last().throwable)
    }

    @Test
    fun debugLogsAreDroppedBelowTheMinimumLevel() {
        val logger = Logger(minLevel = LogLevel.Warn, sinks = listOf(sink))
        var built = false

        logger.d("Notes", "Dropped")
        logger.d("Notes") { built = true; "Dropped too" }
        logger.e("Notes", "Kept")

        assertFalse(built)
        assertFalse(logger.isLoggable(LogLevel.Debug))
        assertEquals(listOf(Entry(LogLevel.Error, "Notes", "Kept", null)), sink.entries)
    }

    @Test
    fun aLazyDebugMessageIsBuiltWhenDebugIsKept() {
        logger.d("Notes") { "Built" }

        assertTrue(logger.isLoggable(LogLevel.Debug))
        assertEquals(listOf(Entry(LogLevel.Debug, "Notes", "Built", null)), sink.entries)
    }

    @Test
    fun infoSitsBetweenDebugAndWarn() {
        val logger = Logger(minLevel = LogLevel.Info, sinks = listOf(sink))
        val error = IllegalStateException("slow")

        logger.d("Sync", "Dropped")
        logger.i("Sync", "Synced 4 notes")
        logger.d("Sync", "Dropped too", error)
        logger.w("Sync", "Slow", error)

        assertEquals(
            listOf(Entry(LogLevel.Info, "Sync", "Synced 4 notes", null), Entry(LogLevel.Warn, "Sync", "Slow", error)),
            sink.entries,
        )
    }

    @Test
    fun aSinkThatThrowsKeepsTheCallerAndTheOtherSinksGoing() {
        val after = RecordingSink()
        val logger = Logger(sinks = listOf(LogSink { _, _, _, _ -> error("broken sink") }, sink, after))

        logger.e("Notes", "Sync failed")

        assertEquals(listOf(Entry(LogLevel.Error, "Notes", "Sync failed", null)), sink.entries)
        assertEquals(sink.entries, after.entries)
    }

    @Test
    fun aMessageWithFormatCharactersIsLoggedAsIs() {
        logger.e("Upload", "100% done, %s %@ %d")

        assertEquals(listOf(Entry(LogLevel.Error, "Upload", "100% done, %s %@ %d", null)), sink.entries)
    }
}
