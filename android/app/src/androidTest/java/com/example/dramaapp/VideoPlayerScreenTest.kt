package com.example.dramaapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.dramaapp.domain.model.Highlight
import com.example.dramaapp.domain.model.Video
import com.example.dramaapp.ui.screen.player.VideoPlayerScreen
import com.example.dramaapp.ui.screen.player.VideoPlayerViewModel
import com.example.dramaapp.ui.screen.player.InteractionViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Rule
import org.junit.Test

class VideoPlayerScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val mockViewModel = mockk<VideoPlayerViewModel>(relaxed = true)
    private val mockInteractionViewModel = mockk<InteractionViewModel>(relaxed = true)

    @Test
    fun playerScreen_displaysLoadingIndicator_whenLoading() {
        // Given
        val loadingState = MutableStateFlow(
            VideoPlayerViewModel.UiState(isLoading = true)
        )
        every { mockViewModel.uiState } returns loadingState
        every { mockInteractionViewModel.interactionStats } returns MutableStateFlow(emptyMap())
        every { mockViewModel.generatedContent } returns MutableStateFlow(null)
        every { mockViewModel.isGenerating } returns MutableStateFlow(false)

        // When
        composeTestRule.setContent {
            VideoPlayerScreen(
                videoId = 1L,
                viewModel = mockViewModel,
                interactionViewModel = mockInteractionViewModel
            )
        }

        // Then
        composeTestRule.onNodeWithText("Loading...").assertIsDisplayed()
    }

    @Test
    fun playerScreen_displaysVideoTitle_whenLoaded() {
        // Given
        val testVideo = Video(
            id = 1L,
            seriesId = 1L,
            episode = 1,
            title = "Test Episode",
            videoUrl = "https://example.com/test.mp4",
            duration = 5000L,
            status = "active",
            createdAt = "2024-01-01"
        )
        val successState = MutableStateFlow(
            VideoPlayerViewModel.UiState(
                video = testVideo,
                isLoading = false,
                error = null
            )
        )
        every { mockViewModel.uiState } returns successState
        every { mockInteractionViewModel.interactionStats } returns MutableStateFlow(emptyMap())
        every { mockViewModel.generatedContent } returns MutableStateFlow(null)
        every { mockViewModel.isGenerating } returns MutableStateFlow(false)

        // When
        composeTestRule.setContent {
            VideoPlayerScreen(
                videoId = 1L,
                viewModel = mockViewModel,
                interactionViewModel = mockInteractionViewModel
            )
        }

        // Then
        composeTestRule.onNodeWithText("Test Episode").assertIsDisplayed()
    }

    @Test
    fun playerScreen_displaysErrorMessage_whenError() {
        // Given
        val errorState = MutableStateFlow(
            VideoPlayerViewModel.UiState(
                isLoading = false,
                error = "Failed to load video"
            )
        )
        every { mockViewModel.uiState } returns errorState
        every { mockInteractionViewModel.interactionStats } returns MutableStateFlow(emptyMap())
        every { mockViewModel.generatedContent } returns MutableStateFlow(null)
        every { mockViewModel.isGenerating } returns MutableStateFlow(false)

        // When
        composeTestRule.setContent {
            VideoPlayerScreen(
                videoId = 1L,
                viewModel = mockViewModel,
                interactionViewModel = mockInteractionViewModel
            )
        }

        // Then
        composeTestRule.onNodeWithText("Failed to load video").assertIsDisplayed()
    }

    @Test
    fun playerScreen_displaysRetryButton_whenError() {
        // Given
        val errorState = MutableStateFlow(
            VideoPlayerViewModel.UiState(
                isLoading = false,
                error = "Failed to load video"
            )
        )
        every { mockViewModel.uiState } returns errorState
        every { mockInteractionViewModel.interactionStats } returns MutableStateFlow(emptyMap())
        every { mockViewModel.generatedContent } returns MutableStateFlow(null)
        every { mockViewModel.isGenerating } returns MutableStateFlow(false)

        // When
        composeTestRule.setContent {
            VideoPlayerScreen(
                videoId = 1L,
                viewModel = mockViewModel,
                interactionViewModel = mockInteractionViewModel
            )
        }

        // Then
        composeTestRule.onNodeWithText("Retry").assertIsDisplayed()
    }
}
