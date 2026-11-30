package com.wivernz.itera.feature.prediction

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.wivernz.itera.core.designsystem.theme.IteraTheme
import com.wivernz.itera.feature.focus.BreathingPauseRoute
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BreathingPauseTest {
    @get:Rule val compose = createComposeRule()

    @Test fun leavingForegroundStopsAndReturningDoesNotRestart() {
        val owner = object : LifecycleOwner {
            val registry = LifecycleRegistry.createUnsafe(this)
            override val lifecycle: Lifecycle = registry
        }
        owner.registry.currentState = Lifecycle.State.RESUMED
        compose.setContent {
            CompositionLocalProvider(LocalLifecycleOwner provides owner) {
                IteraTheme { BreathingPauseRoute {} }
            }
        }
        compose.onNodeWithText("Start pause").performClick()
        compose.onNodeWithText("Stop").assertExists()
        compose.runOnIdle { owner.registry.currentState = Lifecycle.State.STARTED }
        compose.onNodeWithText("Start pause").assertExists()
        compose.onNodeWithText("Stop").assertDoesNotExist()
        compose.runOnIdle { owner.registry.currentState = Lifecycle.State.RESUMED }
        compose.onNodeWithText("Start pause").assertExists()
        compose.onNodeWithText("Start pause").performClick()
        compose.onNodeWithText("Stop").performClick()
        compose.onNodeWithText("Start pause").assertExists()
    }
}
