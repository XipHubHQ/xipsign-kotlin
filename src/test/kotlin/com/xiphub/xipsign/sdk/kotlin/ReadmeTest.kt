package com.xiphub.xipsign.sdk.kotlin

import java.io.File
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * The README's code is the samples' own: each of its kotlin blocks is, character for character, a
 * file under examples/readme, which the build compiles with the specs, so that the README shows only
 * code that compiles against the SDK.
 */
class ReadmeTest {

    @Test
    fun eachKotlinBlockOfTheReadmeIsASampleTheBuildCompiles() {
        val samples = File("examples", "readme")
        val names = samples.listFiles().orEmpty().map { it.name }.sorted()
        val blocks = Regex("```kotlin\n(.*?)```\n", RegexOption.DOT_MATCHES_ALL)
            .findAll(File("README.md").readText())
            .map { it.groupValues[1] }
            .toList()

        assertEquals(listOf("Receiver.kt", "SendADocument.kt"), names)
        assertEquals(
            listOf(File(samples, "SendADocument.kt").readText(), File(samples, "Receiver.kt").readText()),
            blocks,
        )
    }
}
