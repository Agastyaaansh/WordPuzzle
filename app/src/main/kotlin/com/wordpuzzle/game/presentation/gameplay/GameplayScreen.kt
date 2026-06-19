package com.wordpuzzle.game.presentation.gameplay

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wordpuzzle.game.domain.model.WordResult
import com.wordpuzzle.game.presentation.pause.PauseDialog
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameplayScreen(
    levelId: Int,
    onExitToLevelSelect: () -> Unit,
    onNextLevel: (Int) -> Unit,
    viewModel: GameplayViewModel = hiltViewModel()
) {
    val uiState by viewModel.gameState.collectAsStateWithLifecycle()
    var showConfetti by remember { mutableStateOf(false) }
    var showBonusBanner by remember { mutableStateOf(false) }
    var bonusBannerWord by remember { mutableStateOf("") }

    // Handle back press → pause
    BackHandler {
        when (val state = uiState) {
            is GameUiState.Playing -> {
                if (state.gameState.isPaused) {
                    viewModel.resumeGame()
                } else {
                    viewModel.pauseGame()
                }
            }
            else -> onExitToLevelSelect()
        }
    }

    // React to word results
    LaunchedEffect(uiState) {
        val state = (uiState as? GameUiState.Playing)?.gameState ?: return@LaunchedEffect
        when (val result = state.lastWordResult) {
            is WordResult.Valid -> {
                delay(600)
                viewModel.clearLastWordResult()
            }
            is WordResult.Bonus -> {
                bonusBannerWord = result.word
                showBonusBanner = true
                delay(1500)
                showBonusBanner = false
                viewModel.clearLastWordResult()
            }
            is WordResult.Invalid, is WordResult.AlreadyFound -> {
                delay(500)
                viewModel.clearLastWordResult()
            }
            null -> {}
        }
    }

    // Trigger confetti on level complete
    LaunchedEffect(uiState) {
        val state = (uiState as? GameUiState.Playing)?.gameState ?: return@LaunchedEffect
        if (state.isCompleted) {
            showConfetti = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                when (val state = uiState) {
                    is GameUiState.Playing -> {
                        TopAppBar(
                            title = {
                                Text(
                                    "Level ${state.gameState.level.id} — ${
                                        state.gameState.level.difficulty.name
                                            .take(1) + state.gameState.level.difficulty.name.drop(1).lowercase()
                                    }",
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            actions = {
                                Text(
                                    text = "⭐ ${state.gameState.score}",
                                    modifier = Modifier.padding(end = 8.dp),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { viewModel.pauseGame() }) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = "Pause",
                                        tint = Color.White
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                titleContentColor = Color.White
                            )
                        )
                    }
                    else -> {
                        TopAppBar(
                            title = { Text("Word Puzzle", fontWeight = FontWeight.Bold) },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                titleContentColor = Color.White
                            )
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                when (val state = uiState) {
                    is GameUiState.Loading -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }

                    is GameUiState.Error -> {
                        Text(
                            text = state.message,
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    is GameUiState.Playing -> {
                        GameplayContent(
                            gameState = state.gameState,
                            onSelectionChanged = { indices, word ->
                                viewModel.onLetterSelected(indices, word)
                            },
                            onSelectionComplete = {
                                viewModel.onWordSubmitted()
                            }
                        )

                        // Bonus word banner overlay
                        AnimatedVisibility(
                            visible = showBonusBanner,
                            enter = fadeIn(tween(200)),
                            exit = fadeOut(tween(200)),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 16.dp)
                        ) {
                            BonusWordBanner(
                                word = bonusBannerWord,
                                isVisible = showBonusBanner
                            )
                        }

                        // Pause dialog
                        if (state.gameState.isPaused) {
                            PauseDialog(
                                levelId = state.gameState.level.id,
                                onResume = { viewModel.resumeGame() },
                                onRestart = { viewModel.restartLevel() },
                                onExitToLevelSelect = onExitToLevelSelect
                            )
                        }

                        // Level complete dialog
                        if (state.gameState.isCompleted) {
                            LevelCompleteDialog(
                                levelId = state.gameState.level.id,
                                score = state.gameState.score,
                                bonusWordsFound = state.gameState.foundBonusWords.size,
                                hasNextLevel = state.gameState.level.id < 20,
                                onNextLevel = { onNextLevel(state.gameState.level.id + 1) },
                                onExitToLevelSelect = onExitToLevelSelect
                            )
                        }
                    }
                }
            }
        }

        // Confetti overlay (above everything)
        ConfettiEffect(
            isActive = showConfetti,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun GameplayContent(
    gameState: com.wordpuzzle.game.domain.model.GameState,
    onSelectionChanged: (List<Int>, String) -> Unit,
    onSelectionComplete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Word progress row
        WordProgressRow(
            words = gameState.level.words,
            foundWords = gameState.foundWords,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )

        // Crossword grid - takes up the majority of space
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            CrosswordGrid(
                crosswordWords = gameState.crosswordWords,
                foundWords = gameState.foundWords,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Word preview
        WordPreview(
            word = gameState.currentWord,
            wordResult = gameState.lastWordResult,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Letter wheel
        LetterWheel(
            letters = gameState.level.letters,
            selectedIndices = gameState.selectedLetterIndices,
            onSelectionChanged = onSelectionChanged,
            onSelectionComplete = onSelectionComplete,
            primaryColor = MaterialTheme.colorScheme.primary,
            onPrimaryColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(bottom = 16.dp),
            size = 260.dp
        )
    }
}

@Composable
fun WordProgressRow(
    words: List<String>,
    foundWords: Set<String>,
    modifier: Modifier = Modifier
) {
    val found = words.count { it in foundWords }
    val total = words.size

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$found/$total",
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(words) { word ->
                val isFound = word in foundWords
                Surface(
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                    color = if (isFound) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.wrapContentHeight()
                ) {
                    Text(
                        text = if (isFound) word else "•".repeat(word.length),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        ),
                        color = if (isFound) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
