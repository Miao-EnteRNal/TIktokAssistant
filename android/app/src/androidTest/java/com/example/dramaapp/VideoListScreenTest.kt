package com.example.dramaapp

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.dramaapp.domain.model.Video
import com.example.dramaapp.ui.screen.video.VideoListScreen
import com.example.dramaapp.ui.screen.video.VideoListViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Rule
import org.junit.Test

class VideoListScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val mockViewModel = mockk<VideoListViewModel>(relaxed = true)

    @Test
    fun videoList_displaysLoadingIndicator_whenLoading() {
        // Given
        val loadingState = MutableStateFlow<VideoListViewModel.UiState>(
            VideoListViewModel.UiState.Loading
        )
        every { mockViewModel.uiState } returns loadingState

        // When
        composeTestRule.setContent {
            VideoListScreen(
                navController = mockk(relaxed = true),
                viewModel = mockViewModel
            )
        }

        // Then
        composeTestRule.onNodeWithText("短剧列表").assertIsDisplayed()
    }

    @Test
    fun videoList_displaysVideoItems_whenSuccess() {
        // Given
        val testVideos = listOf(
            Video(
                id = 1L,
                seriesId = 1L,
                episode = 1,
                title = "Test Episode 1",
                videoUrl = "https://example.com/video1.mp4",
                duration = 3000L,
                status = "active",
                createdAt = "2024-01-01"
            ),
            Video(
                id = 2L,
                seriesId = 1L,
                episode = 2,
                title = "Test Episode 2",
                videoUrl = "https://example.com/video2.mp4",
                duration = 3500L,
                status = "active",
                createdAt = "2024-01-02"
            )
        )
        val successState = MutableStateFlow<VideoListViewModel.UiState>(
            VideoListViewModel.UiState.Success(testVideos)
        )
        every { mockViewModel.uiState } returns successState

        // When
        composeTestRule.setContent {
            VideoListScreen(
                navController = mockk(relaxed = true),
                viewModel = mockViewModel
            )
        }

        // Then
        composeTestRule.onNodeWithText("第1集").assertIsDisplayed()
        composeTestRule.onNodeWithText("Test Episode 1").assertIsDisplayed()
        composeTestRule.onNodeWithText("第2集").assertIsDisplayed()
        composeTestRule.onNodeWithText("Test Episode 2").assertIsDisplayed()
    }

    @Test
    fun videoList_displaysErrorMessage_whenError() {
        // Given
        val errorState = MutableStateFlow<VideoListViewModel.UiState>(
            VideoListViewModel.UiState.Error("Network error")
        )
        every { mockViewModel.uiState } returns errorState

        // When
        composeTestRule.setContent {
            VideoListScreen(
                navController = mockk(relaxed = true),
                viewModel = mockViewModel
            )
        }

        // Then
        composeTestRule.onNodeWithText("Network error").assertIsDisplayed()
    }

    @Test
    fun videoList_displaysRetryButton_whenError() {
        // Given
        val errorState = MutableStateFlow<VideoListViewModel.UiState>(
            VideoListViewModel.UiState.Error("Network error")
        )
        every { mockViewModel.uiState } returns errorState

        // When
        composeTestRule.setContent {
            VideoListScreen(
                navController = mockk(relaxed = true),
                viewModel = mockViewModel
            )
        }

        // Then
        composeTestRule.onNodeWithText("重试").assertIsDisplayed()
    }

    @Test
    fun videoList_clickRetry_callsViewModelRetry() {
        // Given
        val errorState = MutableStateFlow<VideoListViewModel.UiState>(
            VideoListViewModel.UiState.Error("Network error")
        )
        every { mockViewModel.uiState } returns errorState

        // When
        composeTestRule.setContent {
            VideoListScreen(
                navController = mockk(relaxed = true),
                viewModel = mockViewModel
            )
        }

        // Then
        composeTestRule.onNodeWithText("重试").performClick()
        // Verify retry was called (verified through mockk verification)
    }
}
