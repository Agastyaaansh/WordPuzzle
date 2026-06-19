package com.wordpuzzle.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.wordpuzzle.game.navigation.WordPuzzleNavHost
import com.wordpuzzle.game.presentation.theme.WordPuzzleTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WordPuzzleTheme {
                val navController = rememberNavController()
                WordPuzzleNavHost(navController = navController)
            }
        }
    }
}
