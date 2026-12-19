package com.anatero.kmp.logger

import kotlin.test.Test

class IosLogTest {

    @Test
    fun formatCharactersReachNSLogAsText() {
        platformLog(LogLevel.Error, "Upload", "100% done, %s %@ %d", IllegalStateException("%@ in a stack trace"))
    }
}
