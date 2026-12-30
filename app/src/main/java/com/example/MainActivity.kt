package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.TicTacToeViewModel
import com.example.ui.TicTacToeScreen
import com.example.ui.theme.TicTacToeTheme

class MainActivity : ComponentActivity() {

    private val viewModel: TicTacToeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = uiState.isDarkThemeOverride ?: systemDark

            val view = LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val window = (view.context as Activity).window
                    WindowCompat.getInsetsController(window, view).apply {
                        isAppearanceLightStatusBars = !isDark
                        isAppearanceLightNavigationBars = !isDark
                    }
                }
            }

            TicTacToeTheme(darkTheme = isDark) {
                TicTacToeScreen(
                    uiState = uiState,
                    isDarkTheme = isDark,
                    onCellTapped = viewModel::onCellTapped,
                    onSelectMode = viewModel::onSelectMode,
                    onSelectDifficulty = viewModel::onSelectDifficulty,
                    onPlayAgain = viewModel::onPlayAgain,
                    onClearBoard = viewModel::onClearBoard,
                    onSelectStarter = viewModel::onSelectStarter,
                    onRequestResetScores = viewModel::onRequestResetScores,
                    onConfirmResetScores = viewModel::onConfirmResetScores,
                    onDismissResetDialog = viewModel::onDismissResetDialog,
                    onOpenRules = viewModel::onOpenRules,
                    onDismissRules = viewModel::onDismissRules,
                    onToggleTheme = { viewModel.onToggleTheme(isDark) },
                )
            }
        }
    }
}
