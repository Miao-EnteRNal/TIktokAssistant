package com.example.dramaapp.ui.screen.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.dramaapp.ui.components.VideoCard
import com.example.dramaapp.ui.navigation.navigateToFullPlayer
import com.example.dramaapp.ui.navigation.navigateToProfile
import com.example.dramaapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isSearchMode by viewModel.isSearchMode.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    Scaffold(
        containerColor = AppleBackground,
        topBar = {
            TopAppBar(
                title = {
                    if (isSearchMode) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.updateSearchQuery(it) },
                            placeholder = { Text("搜索视频...", color = AppleTextSecondary) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { viewModel.search() }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AppleBlue,
                                unfocusedBorderColor = AppleTextSecondary,
                                cursorColor = AppleBlue
                            )
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = AppleBlue,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Logo",
                                    tint = Color.White,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                            Text(
                                text = "剧说",
                                style = MaterialTheme.typography.titleLarge,
                                color = AppleTextPrimary
                            )
                        }
                    }
                },
                actions = {
                    if (isSearchMode) {
                        IconButton(onClick = { viewModel.toggleSearchMode() }) {
                            Icon(Icons.Filled.Close, "Close Search", tint = AppleTextSecondary)
                        }
                    } else {
                        IconButton(onClick = { viewModel.toggleSearchMode() }) {
                            Icon(Icons.Filled.Search, "Search", tint = AppleTextSecondary)
                        }
                        IconButton(onClick = { navigateToProfile(navController) }) {
                            Icon(Icons.Filled.Person, "Profile", tint = AppleTextSecondary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppleCardBackground)
            )
        }
    ) { paddingValues ->
        when (val state = uiState) {
            is HomeViewModel.UiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AppleBlue)
                }
            }
            is HomeViewModel.UiState.Success -> {
                val videos = state.videos
                if (videos.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                        Text(
                            if (isSearchMode && searchQuery.isNotEmpty()) "未找到相关视频"
                            else "暂无视频",
                            style = MaterialTheme.typography.bodyLarge,
                            color = AppleTextSecondary
                        )
                    }
                } else {
                    LazyColumn(
                        Modifier.fillMaxSize().padding(paddingValues),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(videos, key = { it.id }) { video ->
                            VideoCard(video = video, onClick = { navigateToFullPlayer(navController, video.id) })
                        }
                    }
                }
            }
            is HomeViewModel.UiState.Error -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(state.message, style = MaterialTheme.typography.bodyLarge, color = AppleRed)
                        Button(onClick = { viewModel.retry() }, colors = ButtonDefaults.buttonColors(containerColor = AppleBlue)) {
                            Text("重试")
                        }
                    }
                }
            }
        }
    }
}
