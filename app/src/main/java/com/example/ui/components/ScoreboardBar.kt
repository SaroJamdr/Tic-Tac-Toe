package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GameMode
import com.example.game.GameStatus
import com.example.game.GameUiState
import com.example.game.Player
import com.example.ui.theme.LocalGamePalette

@Composable
fun ScoreboardBar(
    uiState: GameUiState,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGamePalette.current
    val highlightX = when (val status = uiState.status) {
        is GameStatus.Playing -> uiState.currentPlayer == Player.X
        is GameStatus.Won -> status.winner == Player.X
        GameStatus.Draw -> false
    }
    val highlightO = when (val status = uiState.status) {
        is GameStatus.Playing -> uiState.currentPlayer == Player.O
        is GameStatus.Won -> status.winner == Player.O
        GameStatus.Draw -> false
    }
    val highlightDraw = uiState.status is GameStatus.Draw

    val labelX = if (uiState.gameMode == GameMode.VS_COMPUTER) {
        if (uiState.humanPlayer == Player.X) {
            stringResource(R.string.score_you_symbol, Player.X.symbol)
        } else {
            stringResource(R.string.score_cpu_symbol, Player.X.symbol)
        }
    } else {
        stringResource(R.string.score_player_x)
    }

    val labelO = if (uiState.gameMode == GameMode.VS_COMPUTER) {
        if (uiState.humanPlayer == Player.O) {
            stringResource(R.string.score_you_symbol, Player.O.symbol)
        } else {
            stringResource(R.string.score_cpu_symbol, Player.O.symbol)
        }
    } else {
        stringResource(R.string.score_player_o)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ScoreCard(
            label = labelX,
            score = uiState.scores.xWins,
            accentColor = palette.playerX,
            activeContainer = palette.playerXContainer,
            isActive = highlightX,
            icon = {
                PlayerMarkGlyph(
                    player = Player.X,
                    color = palette.playerX,
                    modifier = Modifier.size(16.dp),
                )
            },
            modifier = Modifier
                .weight(1f)
                .testTag("score_card_x"),
        )

        ScoreCard(
            label = stringResource(R.string.score_draws),
            score = uiState.scores.draws,
            accentColor = palette.winAccent,
            activeContainer = palette.winAccentContainer,
            isActive = highlightDraw,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Balance,
                    contentDescription = null,
                    tint = palette.winAccent,
                    modifier = Modifier.size(18.dp),
                )
            },
            modifier = Modifier
                .weight(1f)
                .testTag("score_card_draws"),
        )

        ScoreCard(
            label = labelO,
            score = uiState.scores.oWins,
            accentColor = palette.playerO,
            activeContainer = palette.playerOContainer,
            isActive = highlightO,
            icon = {
                PlayerMarkGlyph(
                    player = Player.O,
                    color = palette.playerO,
                    modifier = Modifier.size(16.dp),
                )
            },
            modifier = Modifier
                .weight(1f)
                .testTag("score_card_o"),
        )
    }
}

@Composable
private fun ScoreCard(
    label: String,
    score: Int,
    accentColor: Color,
    activeContainer: Color,
    isActive: Boolean,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isActive) activeContainer else MaterialTheme.colorScheme.surface,
        animationSpec = tween(durationMillis = 220),
        label = "score_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActive) accentColor else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(durationMillis = 220),
        label = "score_border",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isActive) 1.75.dp else 1.dp,
        animationSpec = tween(durationMillis = 200),
        label = "score_border_w",
    )
    val scale by animateFloatAsState(
        targetValue = if (isActive) 1.03f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "score_scale",
    )

    Surface(
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        shape = RoundedCornerShape(20.dp),
        color = backgroundColor,
        border = BorderStroke(borderWidth, borderColor),
        shadowElevation = if (isActive) 3.dp else 0.5.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                icon()
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            AnimatedContent(
                targetState = score,
                transitionSpec = {
                    (slideInVertically { -it / 2 } + fadeIn(tween(180))) togetherWith
                        (slideOutVertically { it / 2 } + fadeOut(tween(140)))
                },
                label = "score_count",
            ) { value ->
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.Bold,
                    ),
                    color = if (isActive) accentColor else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
