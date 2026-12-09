package com.wivernz.itera.feature.exercise.runner

import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DraftAutosaveTest {
    @Test fun aFlushDuringAnInFlightSaveNeverDropsTheLatestDraft() = runTest {
        val saved = mutableListOf<String>()
        val autosave = DraftAutosave<String>(this) {
            delay(100)
            saved += it
        }
        autosave.schedule("first")
        autosave.flush()
        delay(50) // "first" is being written
        autosave.schedule("second")
        autosave.flush()
        advanceUntilIdle()
        assertEquals(listOf("first", "second"), saved)
    }

    @Test fun aSupersededDebounceIsNotWritten() = runTest {
        val saved = mutableListOf<String>()
        val autosave = DraftAutosave<String>(this) { saved += it }
        autosave.schedule("a")
        autosave.schedule("b")
        advanceUntilIdle()
        assertEquals(listOf("b"), saved)
    }
}
