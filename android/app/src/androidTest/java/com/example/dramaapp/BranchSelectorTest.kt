package com.example.dramaapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.dramaapp.domain.model.Branch
import com.example.dramaapp.domain.model.BranchOption
import com.example.dramaapp.ui.screen.player.components.BranchSelector
import org.junit.Rule
import org.junit.Test

class BranchSelectorTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun branchSelector_displaysBranchTitle() {
        // Given
        val testBranch = Branch(
            id = 1L,
            videoId = 1L,
            timestamp = 1000L,
            title = "Choose Your Path",
            type = "choice",
            options = listOf(
                BranchOption(
                    id = 1L,
                    optionText = "Path A - Happy Ending",
                    contentUrl = "https://example.com/pathA.mp4",
                    sortOrder = 1
                ),
                BranchOption(
                    id = 2L,
                    optionText = "Path B - Dramatic Ending",
                    contentUrl = "https://example.com/pathB.mp4",
                    sortOrder = 2
                )
            )
        )

        // When
        composeTestRule.setContent {
            BranchSelector(
                branch = testBranch,
                onOptionSelected = {},
                onDismiss = {},
                onCustomInputRequested = {}
            )
        }

        // Then
        composeTestRule.onNodeWithText("Choose Your Path").assertIsDisplayed()
    }

    @Test
    fun branchSelector_displaysAllOptions() {
        // Given
        val testBranch = Branch(
            id = 1L,
            videoId = 1L,
            timestamp = 1000L,
            title = "Choose Your Path",
            type = "choice",
            options = listOf(
                BranchOption(
                    id = 1L,
                    optionText = "Path A - Happy Ending",
                    contentUrl = "https://example.com/pathA.mp4",
                    sortOrder = 1
                ),
                BranchOption(
                    id = 2L,
                    optionText = "Path B - Dramatic Ending",
                    contentUrl = "https://example.com/pathB.mp4",
                    sortOrder = 2
                )
            )
        )

        // When
        composeTestRule.setContent {
            BranchSelector(
                branch = testBranch,
                onOptionSelected = {},
                onDismiss = {},
                onCustomInputRequested = {}
            )
        }

        // Then
        composeTestRule.onNodeWithText("Path A - Happy Ending").assertIsDisplayed()
        composeTestRule.onNodeWithText("Path B - Dramatic Ending").assertIsDisplayed()
    }

    @Test
    fun branchSelector_clickOption_triggersCallback() {
        // Given
        var selectedOptionId: Long? = null
        val testBranch = Branch(
            id = 1L,
            videoId = 1L,
            timestamp = 1000L,
            title = "Choose Your Path",
            type = "choice",
            options = listOf(
                BranchOption(
                    id = 1L,
                    optionText = "Path A - Happy Ending",
                    contentUrl = "https://example.com/pathA.mp4",
                    sortOrder = 1
                )
            )
        )

        // When
        composeTestRule.setContent {
            BranchSelector(
                branch = testBranch,
                onOptionSelected = { optionId -> selectedOptionId = optionId },
                onDismiss = {},
                onCustomInputRequested = {}
            )
        }

        // Then
        composeTestRule.onNodeWithText("Path A - Happy Ending").performClick()
        assert(selectedOptionId == 1L)
    }

    @Test
    fun branchSelector_displaysCustomInputForAiGeneratedBranch() {
        // Given
        val testBranch = Branch(
            id = 1L,
            videoId = 1L,
            timestamp = 1000L,
            title = "Create Your Story",
            type = "ai_generated",
            options = listOf(
                BranchOption(
                    id = 1L,
                    optionText = "Use predefined story",
                    contentUrl = "https://example.com/story.mp4",
                    sortOrder = 1
                )
            )
        )

        // When
        composeTestRule.setContent {
            BranchSelector(
                branch = testBranch,
                onOptionSelected = {},
                onDismiss = {},
                onCustomInputRequested = {}
            )
        }

        // Then
        composeTestRule.onNodeWithText("Custom Input").assertIsDisplayed()
    }

    @Test
    fun branchSelector_clickCustomInput_triggersCallback() {
        // Given
        var customInputRequested = false
        val testBranch = Branch(
            id = 1L,
            videoId = 1L,
            timestamp = 1000L,
            title = "Create Your Story",
            type = "ai_generated",
            options = listOf(
                BranchOption(
                    id = 1L,
                    optionText = "Option 1",
                    contentUrl = "https://example.com/story.mp4",
                    sortOrder = 1
                )
            )
        )

        // When
        composeTestRule.setContent {
            BranchSelector(
                branch = testBranch,
                onOptionSelected = {},
                onDismiss = {},
                onCustomInputRequested = { customInputRequested = true }
            )
        }

        // Then
        composeTestRule.onNodeWithText("Custom Input").performClick()
        assert(customInputRequested)
    }
}
