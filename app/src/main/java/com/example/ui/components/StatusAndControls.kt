package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.Difficulty
import com.example.game.GameMode
import com.example.game.GameStatus
import com.example.game.GameUiState
import com.example.game.Player
import com.example.game.WinLineType
import com.example.ui.theme.LocalGamePalette

@Composable
fun ModeAndDifficultySelector(
    gameMode: GameMode,
    difficulty: Difficulty,
    onSelectMode: (GameMode) -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGamePalette.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth(),
        ) {
            SegmentedButton(
                selected = gameMode == GameMode.LOCAL_TWO_PLAYER,
                onClick = { onSelectMode(GameMode.LOCAL_TWO_PLAYER) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Group,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                },
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.onSurface,
                    activeContentColor = MaterialTheme.colorScheme.surface,
                    activeBorderColor = MaterialTheme.colorScheme.onSurface,
                    inactiveContainerColor = MaterialTheme.colorScheme.surface,
                    inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    inactiveBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier.testTag("mode_two_players_button"),
                label = {
                    Text(
                        text = stringResource(R.string.mode_two_players),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                },
            )

            SegmentedButton(
                selected = gameMode == GameMode.VS_COMPUTER,
                onClick = { onSelectMode(GameMode.VS_COMPUTER) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.SmartToy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                },
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.onSurface,
                    activeContentColor = MaterialTheme.colorScheme.surface,
                    activeBorderColor = MaterialTheme.colorScheme.onSurface,
                    inactiveContainerColor = MaterialTheme.colorScheme.surface,
                    inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    inactiveBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier.testTag("mode_computer_button"),
                label = {
                    Text(
                        text = stringResource(R.string.mode_computer),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                },
            )
        }

        AnimatedVisibility(
            visible = gameMode == GameMode.VS_COMPUTER,
            enter = expandVertically(tween(200)) + fadeIn(tween(180)),
            exit = shrinkVertically(tween(160)) + fadeOut(tween(120)),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Difficulty.entries.forEach { level ->
                    val selected = difficulty == level
                    val labelRes = when (level) {
                        Difficulty.EASY -> R.string.difficulty_easy
                        Difficulty.MEDIUM -> R.string.difficulty_medium
                        Difficulty.HARD -> R.string.difficulty_hard
                    }
                    val accent = when (level) {
                        Difficulty.EASY -> palette.playerO
                        Difficulty.MEDIUM -> palette.winAccent
                        Difficulty.HARD -> palette.playerX
                    }

                    FilterChip(
                        selected = selected,
                        onClick = { onSelectDifficulty(level) },
                        label = {
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedContainerColor = accent.copy(alpha = 0.16f),
                            selectedLabelColor = accent,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                            selectedBorderColor = accent,
                            selectedBorderWidth = 1.5.dp,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("difficulty_${level.name.lowercase()}_chip"),
                    )
                }
            }
        }
    }
}

@Composable
fun StatusBanner(
    uiState: GameUiState,
    onSelectStarter: (Player) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGamePalette.current
    val isVsCpu = uiState.gameMode == GameMode.VS_COMPUTER

    AnimatedContent(
        targetState = uiState.status,
        transitionSpec = {
            (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220))) togetherWith
                fadeOut(tween(150))
        },
        modifier = modifier.fillMaxWidth(),
        label = "status_banner",
    ) { status ->
        when (status) {
            is GameStatus.Playing -> {
                val isX = uiState.currentPlayer == Player.X
                val accent = if (isX) palette.playerX else palette.playerO
                val container = if (isX) palette.playerXContainer else palette.playerOContainer
                val isCpuTurn = isVsCpu && (uiState.isComputerTurn || uiState.isComputerThinking)
                val turnText = when {
                    isCpuTurn -> stringResource(R.string.turn_computer)
                    isVsCpu -> stringResource(R.string.turn_you, uiState.currentPlayer.symbol)
                    isX -> stringResource(R.string.turn_x)
                    else -> stringResource(R.string.turn_o)
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = container,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("status_banner_playing"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 1.dp,
                            ) {
                                if (isCpuTurn) {
                                    CircularProgressIndicator(
                                        color = accent,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier
                                            .padding(8.dp)
                                            .size(18.dp),
                                    )
                                } else {
                                    PlayerMarkGlyph(
                                        player = uiState.currentPlayer,
                                        color = accent,
                                        modifier = Modifier
                                            .padding(8.dp)
                                            .size(18.dp),
                                    )
                                }
                            }
                            Text(
                                text = turnText,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                        }

                        if (uiState.isBoardEmpty && !isCpuTurn) {
                            Spacer(modifier = Modifier.width(8.dp))
                            StarterSelector(
                                selected = if (isVsCpu) uiState.humanPlayer else uiState.roundStarter,
                                onSelect = onSelectStarter,
                            )
                        }
                    }
                }
            }

            is GameStatus.Won -> {
                val isX = status.winner == Player.X
                val accent = if (isX) palette.playerX else palette.playerO
                val container = if (isX) palette.playerXContainer else palette.playerOContainer
                val title = if (isVsCpu) {
                    if (status.winner == uiState.humanPlayer) {
                        stringResource(R.string.winner_you)
                    } else {
                        stringResource(R.string.winner_computer)
                    }
                } else {
                    stringResource(if (isX) R.string.winner_x else R.string.winner_o)
                }
                val subtitle = when (status.line.type) {
                    WinLineType.ROW -> stringResource(R.string.winner_subtitle_row, status.line.number)
                    WinLineType.COLUMN -> stringResource(R.string.winner_subtitle_col, status.line.number)
                    WinLineType.DIAGONAL -> stringResource(R.string.winner_subtitle_diag)
                }
                val nextStarterText = if (isVsCpu) {
                    if (uiState.nextRoundStarter == uiState.humanPlayer) {
                        stringResource(R.string.next_starter_you)
                    } else {
                        stringResource(R.string.next_starter_cpu)
                    }
                } else {
                    stringResource(
                        if (uiState.nextRoundStarter == Player.X) {
                            R.string.next_starter_x
                        } else {
                            R.string.next_starter_o
                        },
                    )
                }

                ResultBannerCard(
                    title = title,
                    subtitle = subtitle,
                    nextStarterText = nextStarterText,
                    accentColor = accent,
                    containerColor = container,
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.EmojiEvents,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(26.dp),
                        )
                    },
                    modifier = Modifier.testTag("status_banner_won"),
                )
            }

            GameStatus.Draw -> {
                val nextStarterText = if (isVsCpu) {
                    if (uiState.nextRoundStarter == uiState.humanPlayer) {
                        stringResource(R.string.next_starter_you)
                    } else {
                        stringResource(R.string.next_starter_cpu)
                    }
                } else {
                    stringResource(
                        if (uiState.nextRoundStarter == Player.X) {
                            R.string.next_starter_x
                        } else {
                            R.string.next_starter_o
                        },
                    )
                }

                ResultBannerCard(
                    title = stringResource(R.string.draw_result),
                    subtitle = stringResource(R.string.draw_subtitle),
                    nextStarterText = nextStarterText,
                    accentColor = palette.winAccent,
                    containerColor = palette.winAccentContainer,
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Balance,
                            contentDescription = null,
                            tint = palette.winAccent,
                            modifier = Modifier.size(26.dp),
                        )
                    },
                    modifier = Modifier.testTag("status_banner_draw"),
                )
            }
        }
    }
}

@Composable
private fun StarterSelector(
    selected: Player,
    onSelect: (Player) -> Unit,
) {
    val palette = LocalGamePalette.current
    SingleChoiceSegmentedButtonRow {
        Player.entries.forEachIndexed { index, player ->
            val isSelected = selected == player
            val accent = if (player == Player.X) palette.playerX else palette.playerO
            SegmentedButton(
                selected = isSelected,
                onClick = { onSelect(player) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = Player.entries.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = accent,
                    activeContentColor = Color.White,
                    activeBorderColor = accent,
                    inactiveContainerColor = MaterialTheme.colorScheme.surface,
                    inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    inactiveBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier.testTag("starter_${player.symbol.lowercase()}_button"),
                label = {
                    Text(
                        text = player.symbol,
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
            )
        }
    }
}

@Composable
private fun ResultBannerCard(
    title: String,
    subtitle: String,
    nextStarterText: String,
    accentColor: Color,
    containerColor: Color,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.7f)),
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp,
                modifier = Modifier.size(46.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    icon()
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = nextStarterText,
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor,
                )
            }
        }
    }
}

@Composable
fun ActionControlsRow(
    uiState: GameUiState,
    onPlayAgain: () -> Unit,
    onClearBoard: () -> Unit,
    onRequestResetScores: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGamePalette.current
    val isRoundOver = uiState.status !is GameStatus.Playing
    val hasScores = uiState.scores.xWins > 0 || uiState.scores.oWins > 0 || uiState.scores.draws > 0

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isRoundOver) {
            val ctaColor = when (val status = uiState.status) {
                is GameStatus.Won -> if (status.winner == Player.X) palette.playerX else palette.playerO
                else -> palette.winAccent
            }
            Button(
                onClick = onPlayAgain,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ctaColor,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("play_again_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_play_again),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        } else {
            OutlinedButton(
                onClick = onClearBoard,
                enabled = !uiState.isBoardEmpty,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(
                    1.dp,
                    if (!uiState.isBoardEmpty) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant,
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("clear_board_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_new_round),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        OutlinedButton(
            onClick = onRequestResetScores,
            enabled = hasScores || !uiState.isBoardEmpty || uiState.roundNumber > 1,
            shape = RoundedCornerShape(18.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("reset_scores_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.RestartAlt,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.action_reset_scores),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
fun ResetScoresDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = stringResource(R.string.dialog_reset_title),
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Text(
                text = stringResource(R.string.dialog_reset_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("confirm_reset_button"),
            ) {
                Text(text = stringResource(R.string.dialog_confirm_reset))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_reset_button"),
            ) {
                Text(text = stringResource(R.string.dialog_cancel))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesBottomSheet(
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val palette = LocalGamePalette.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(R.string.rules_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            RuleRow(number = "1", accent = palette.playerX, text = stringResource(R.string.rules_body_1))
            RuleRow(number = "2", accent = palette.playerO, text = stringResource(R.string.rules_body_2))
            RuleRow(number = "3", accent = palette.winAccent, text = stringResource(R.string.rules_body_3))
            RuleRow(number = "4", accent = MaterialTheme.colorScheme.onSurfaceVariant, text = stringResource(R.string.rules_body_4))
            RuleRow(number = "5", accent = palette.playerO, text = stringResource(R.string.rules_body_mode))

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("rules_got_it_button"),
            ) {
                Text(
                    text = stringResource(R.string.rules_got_it),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun RuleRow(
    number: String,
    accent: Color,
    text: String,
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = accent.copy(alpha = 0.14f),
            modifier = Modifier.size(28.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                )
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}
