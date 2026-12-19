# anatero-kmp-logger

[![Maven Central](https://img.shields.io/maven-central/v/com.anatero.kmp/logger?label=Maven%20Central)](https://central.sonatype.com/artifact/com.anatero.kmp/logger)
[![CI](https://github.com/anaterohq/anatero-kmp-logger/actions/workflows/ci.yml/badge.svg)](https://github.com/anaterohq/anatero-kmp-logger/actions/workflows/ci.yml)
[![Kotlin](https://img.shields.io/badge/dynamic/toml?url=https://raw.githubusercontent.com/anaterohq/anatero-gradle-plugins/main/gradle/libs.versions.toml&query=%24.versions.kotlin&label=Kotlin&logo=kotlin&color=7F52FF)](https://kotlinlang.org)
[![Platforms](https://img.shields.io/badge/platforms-android%2024%2B%20%7C%20iOS%20%7C%20JVM%20%7C%20wasm%20%7C%20js-lightgrey)](#install)
[![API reference](https://javadoc.io/badge2/com.anatero.kmp/logger/API%20reference.svg)](https://javadoc.io/doc/com.anatero.kmp/logger)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue)](LICENSE)

One `Logger` per platform, with sinks that crash reporters and dev tools attach to.

Artifact: `com.anatero.kmp:logger`. Package: `com.anatero.kmp.logger`.

## Why it exists

Each platform logs differently: Logcat on Android, `NSLog` on iOS, standard output on desktop, the console in the browser. Every app also needs one place where crash reporters and dev tools can listen to those logs, and a way to drop debug logs in release.

Without a shared logger, each project, and each agent, writes its own `expect`/`actual` per platform, forgets the sink on one of them, and guards the sink list with a lock or not at all. This library is that work done once.

Don't use it for analytics events or user-facing errors. A log is for whoever is debugging.

## Install

```kotlin
kotlin.sourceSets.commonMain.dependencies {
    implementation("com.anatero.kmp:logger:1.0.0")
}
```

Targets: `android · iosArm64 · iosSimulatorArm64 · jvm · wasmJs · js`. No dependencies beyond the Kotlin standard library.

## Use

Make one logger at startup, with debug logs dropped in release and any sinks, for example crash-report
breadcrumbs, and give it to your dependency injection:

```kotlin
val logger = Logger(
    minLevel = if (BuildConfig.DEBUG) LogLevel.Debug else LogLevel.Warn,
    sinks = listOf(LogSink { level, tag, message, _ -> crashReporter.breadcrumb("$level [$tag] $message") }),
)
```

Then inject `Logger` where you log:

```kotlin
private const val TAG = "Notes"

class NotesRepository(private val logger: Logger) {
    fun loaded(notes: List<Note>) {
        logger.d(TAG, "Loaded ${notes.size} notes")
        logger.d(TAG) { "Expensive: ${notes.joinToString()}" }
    }
}
```

`logger.i(TAG, "Synced")`, `logger.w(TAG, "Slow sync, retrying")` and `logger.e(TAG, "Sync failed", error)` work the same way, and each takes an optional throwable. A sink that throws is reported to the platform log and never reaches the code that logged. A test
passes its own `Logger`, or `Logger(sinks = listOf(recorder))`.

Never log tokens, emails, names or response bodies. Ids alone are fine.

## Contribute

```bash
./gradlew check
```

See [CONTRIBUTING.md](CONTRIBUTING.md).
