package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.Difficulty
import com.example.game.GameMode
import com.example.game.GameUiState
import com.example.game.Player
import com.example.ui.components.ActionControlsRow
import com.example.ui.components.GameBoard
import com.example.ui.components.ModeAndDifficultySelector
import com.example.ui.components.PlayerMarkGlyph
import com.example.ui.components.ResetScoresDialog
import com.example.ui.components.RulesBottomSheet
import com.example.ui.components.ScoreboardBar
import com.example.ui.components.StatusBanner
import com.example.ui.theme.LocalGamePalette

@Composable
fun TicTacToeScreen(
    uiState: GameUiState,
    isDarkTheme: Boolean,
    onCellTapped: (Int) -> Unit,
    onSelectMode: (GameMode) -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onPlayAgain: () -> Unit,
    onClearBoard: () -> Unit,
    onSelectStarter: (Player) -> Unit,
    onRequestResetScores: () -> Unit,
    onConfirmResetScores: () -> Unit,
    onDismissResetDialog: () -> Unit,
    onOpenRules: () -> Unit,
    onDismissRules: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    val palette = LocalGamePalette.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Subtle architectural dot-grid canvas backdrop for tabletop texture
            Canvas(modifier = Modifier.fillMaxSize()) {
                val spacing = 26.dp.toPx()
                val radius = 1.4.dp.toPx()
                val dotColor = palette.subtleDot
                var y = spacing / 2f
                while (y < size.height) {
                    var x = spacing / 2f
                    while (x < size.width) {
                        drawCircle(color = dotColor, radius = radius, center = Offset(x, y))
                        x += spacing
                    }
                    y += spacing
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                val isWideLayout = maxWidth >= 600.dp && maxWidth > maxHeight

                if (isWideLayout) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BoxWithConstraints(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center,
                        ) {
                            val boardSide = minOf(maxWidth, maxHeight, 460.dp)
                            GameBoard(
                                uiState = uiState,
                                onCellTapped = onCellTapped,
                                modifier = Modifier.size(boardSide),
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(max = 420.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            GameTopBar(
                                roundNumber = uiState.roundNumber,
                                isDarkTheme = isDarkTheme,
                                onOpenRules = onOpenRules,
                                onToggleTheme = onToggleTheme,
                            )
                            ModeAndDifficultySelector(
                                gameMode = uiState.gameMode,
                                difficulty = uiState.difficulty,
                                onSelectMode = onSelectMode,
                                onSelectDifficulty = onSelectDifficulty,
                            )
                            ScoreboardBar(uiState = uiState)
                            StatusBanner(
                                uiState = uiState,
                                onSelectStarter = onSelectStarter,
                            )
                            ActionControlsRow(
                                uiState = uiState,
                                onPlayAgain = onPlayAgain,
                                onClearBoard = onClearBoard,
                                onRequestResetScores = onRequestResetScores,
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 480.dp)
                            .align(Alignment.TopCenter),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        GameTopBar(
                            roundNumber = uiState.roundNumber,
                            isDarkTheme = isDarkTheme,
                            onOpenRules = onOpenRules,
                            onToggleTheme = onToggleTheme,
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        ModeAndDifficultySelector(
                            gameMode = uiState.gameMode,
                            difficulty = uiState.difficulty,
                            onSelectMode = onSelectMode,
                            onSelectDifficulty = onSelectDifficulty,
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        ScoreboardBar(uiState = uiState)

                        Spacer(modifier = Modifier.height(10.dp))

                        StatusBanner(
                            uiState = uiState,
                            onSelectStarter = onSelectStarter,
                        )

                        BoxWithConstraints(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            val boardSide = minOf(maxWidth, maxHeight, 420.dp)
                            GameBoard(
                                uiState = uiState,
                                onCellTapped = onCellTapped,
                                modifier = Modifier.size(boardSide),
                            )
                        }

                        ActionControlsRow(
                            uiState = uiState,
                            onPlayAgain = onPlayAgain,
                            onClearBoard = onClearBoard,
                            onRequestResetScores = onRequestResetScores,
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }
    }

    if (uiState.showResetDialog) {
        ResetScoresDialog(
            onConfirm = onConfirmResetScores,
            onDismiss = onDismissResetDialog,
        )
    }

    if (uiState.showRulesSheet) {
        RulesBottomSheet(onDismiss = onDismissRules)
    }
}

@Composable
private fun GameTopBar(
    roundNumber: Int,
    isDarkTheme: Boolean,
    onOpenRules: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    val palette = LocalGamePalette.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PlayerMarkGlyph(
                        player = Player.X,
                        color = palette.playerX,
                        modifier = Modifier.size(13.dp),
                    )
                    PlayerMarkGlyph(
                        player = Player.O,
                        color = palette.playerO,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }

            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.round_label, roundNumber),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("round_label"),
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onOpenRules,
                modifier = Modifier.testTag("rules_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.HelpOutline,
                    contentDescription = stringResource(R.string.cd_rules_button),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }

            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("theme_toggle_button"),
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    contentDescription = stringResource(R.string.cd_toggle_theme),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
