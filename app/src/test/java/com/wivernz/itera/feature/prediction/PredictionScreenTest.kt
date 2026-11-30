@file:Suppress("ktlint:standard:max-line-length")

package com.wivernz.itera.feature.prediction

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.wivernz.itera.core.designsystem.theme.IteraTheme
import com.wivernz.itera.domain.model.PredictionExperiment
import com.wivernz.itera.feature.reduceMotion
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PredictionScreenTest {
    @get:Rule val compose = createComposeRule()

    @Before fun motion() = reduceMotion()

    @Test fun outcomeControlsAreEqualAndOptionalFieldsDoNotBlockReview() {
        var state by mutableStateOf(
            PredictionUiState(
                PredictionExperiment(
                    id = 1,
                    prediction = "It may take a while",
                    action = "Try briefly",
                    evidence = "Time used",
                    preparedAt = 1,
                    outcome = "It took five minutes"
                ),
                loading = false,
                reviewing = true
            )
        )
        var finished = 0
        compose.setContent {
            IteraTheme {
                PredictionScreen(state, {
                    state = state.copy(record = it)
                }, {}, {}, { finished++ }, {}, {}, {})
            }
        }
        compose.onNodeWithText("Save review").assertIsNotEnabled()
        listOf(
            "Confirmed this time",
            "Contradicted this time",
            "Mixed evidence",
            "Inconclusive"
        ).forEachIndexed {
                index,
                text
            ->
            compose.onNodeWithText(text).performScrollTo().performClick().assertIsSelected()
            compose.onNodeWithText("Save review").assertIsEnabled().performClick()
            assertEquals(index, state.record.comparison)
            assertEquals(-1, state.record.confidenceAfter)
            assertEquals("", state.record.lesson)
        }
        assertEquals(4, finished)
    }

    @Test fun readyStateCannotEditPredictionAndHasNoCompletionAction() {
        val record =
            PredictionExperiment(
                id = 1,
                prediction = "Original prediction",
                action = "Try briefly",
                evidence = "Observe",
                preparedAt = 1
            )
        var review = 0
        var edits = 0
        compose.setContent {
            IteraTheme {
                PredictionScreen(PredictionUiState(record, loading = false), {
                    edits++
                }, {}, { review++ }, {}, {}, {}, {})
            }
        }
        compose.onNodeWithText("Save review").assertDoesNotExist()
        compose.onNodeWithText("Record what happened").performClick()
        assertEquals(1, review)
        assertEquals(0, edits)
    }
}
