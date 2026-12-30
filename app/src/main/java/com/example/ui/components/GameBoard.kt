package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GameStatus
import com.example.game.GameUiState
import com.example.game.Player
import com.example.game.WinLine
import com.example.ui.theme.LocalGamePalette
import kotlin.math.hypot

@Composable
fun GameBoard(
    uiState: GameUiState,
    onCellTapped: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGamePalette.current
    val haptic = LocalHapticFeedback.current
    val cellSpacing = 10.dp
    val trayPadding = 12.dp
    val wonStatus = uiState.status as? GameStatus.Won
    val isPlaying = uiState.status is GameStatus.Playing

    LaunchedEffect(uiState.status) {
        if (uiState.status is GameStatus.Won) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    Surface(
        modifier = modifier.aspectRatio(1f),
        shape = RoundedCornerShape(28.dp),
        color = palette.boardTray,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(trayPadding),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(cellSpacing),
            ) {
                for (row in 0 until GameUiState.BOARD_SIZE) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(cellSpacing),
                    ) {
                        for (col in 0 until GameUiState.BOARD_SIZE) {
                            val index = row * GameUiState.BOARD_SIZE + col
                            val occupant = uiState.board[index]
                            val isWinningCell = index in uiState.winningIndices
                            val isLastMove = index == uiState.lastMoveIndex && isPlaying
                            val shouldDim = wonStatus != null && !isWinningCell

                            BoardCell(
                                index = index,
                                row = row,
                                col = col,
                                occupant = occupant,
                                currentPlayer = uiState.currentPlayer,
                                isInteractive = isPlaying &&
                                    occupant == null &&
                                    !uiState.isComputerThinking &&
                                    !uiState.isComputerTurn,
                                isWinningCell = isWinningCell,
                                isLastMove = isLastMove,
                                isDimmed = shouldDim,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onCellTapped(index)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f),
                            )
                        }
                    }
                }
            }

            if (wonStatus != null) {
                WinningStrikeOverlay(
                    line = wonStatus.line,
                    lineColor = palette.winAccent,
                    cellSpacingDp = cellSpacing,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun BoardCell(
    index: Int,
    row: Int,
    col: Int,
    occupant: Player?,
    currentPlayer: Player,
    isInteractive: Boolean,
    isWinningCell: Boolean,
    isLastMove: Boolean,
    isDimmed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGamePalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val targetScale = when {
        isPressed && isInteractive -> 0.93f
        isWinningCell -> 1.02f
        else -> 1f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "cell_scale",
    )

    val tileColor by animateColorAsState(
        targetValue = when {
            isWinningCell && occupant == Player.X -> palette.playerXWinTile
            isWinningCell && occupant == Player.O -> palette.playerOWinTile
            else -> palette.tileSurface
        },
        animationSpec = tween(durationMillis = 220),
        label = "cell_color",
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isWinningCell && occupant == Player.X -> palette.playerX
            isWinningCell && occupant == Player.O -> palette.playerO
            isLastMove && occupant == Player.X -> palette.playerX.copy(alpha = 0.45f)
            isLastMove && occupant == Player.O -> palette.playerO.copy(alpha = 0.45f)
            else -> palette.tileBorder.copy(alpha = 0.65f)
        },
        animationSpec = tween(durationMillis = 220),
        label = "cell_border",
    )

    val borderWidth by animateDpAsState(
        targetValue = when {
            isWinningCell -> 2.dp
            isLastMove -> 1.5.dp
            else -> 1.dp
        },
        animationSpec = tween(durationMillis = 180),
        label = "cell_border_width",
    )

    val contentAlpha by animateFloatAsState(
        targetValue = if (isDimmed) 0.48f else 1f,
        animationSpec = tween(durationMillis = 260),
        label = "cell_alpha",
    )

    val elevation by animateDpAsState(
        targetValue = if (isWinningCell) 5.dp else 1.5.dp,
        animationSpec = tween(durationMillis = 220),
        label = "cell_elevation",
    )

    val cellDescription = if (occupant == null) {
        stringResource(R.string.cd_cell_empty, row + 1, col + 1)
    } else {
        stringResource(R.string.cd_cell_occupied, row + 1, col + 1, occupant.symbol)
    }

    val rippleColor = if (currentPlayer == Player.X) palette.playerX else palette.playerO

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .testTag("cell_$index")
            .semantics {
                contentDescription = cellDescription
            },
        shape = RoundedCornerShape(18.dp),
        color = tileColor,
        shadowElevation = elevation,
        border = BorderStroke(borderWidth, borderColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true, color = rippleColor),
                    enabled = isInteractive,
                    role = Role.Button,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (occupant != null) {
                AnimatedMark(
                    player = occupant,
                    color = if (occupant == Player.X) palette.playerX else palette.playerO,
                    alpha = contentAlpha,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                )
            }
        }
    }
}

@Composable
private fun AnimatedMark(
    player: Player,
    color: Color,
    alpha: Float,
    modifier: Modifier = Modifier,
) {
    val progress = remember(player) { Animatable(0f) }
    LaunchedEffect(player) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = if (player == Player.X) 240 else 270,
                easing = FastOutSlowInEasing,
            ),
        )
    }

    val shadowColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f * alpha)

    Canvas(modifier = modifier) {
        val strokeWidth = (size.minDimension * 0.19f).coerceAtLeast(8f)
        val p = progress.value
        val drawColor = color.copy(alpha = alpha)

        if (player == Player.X) {
            val inset = strokeWidth * 0.55f
            val left = inset
            val top = inset
            val right = size.width - inset
            val bottom = size.height - inset

            val firstStroke = (p / 0.5f).coerceIn(0f, 1f)
            val secondStroke = ((p - 0.5f) / 0.5f).coerceIn(0f, 1f)

            val shadowOffset = Offset(0f, strokeWidth * 0.18f)

            if (firstStroke > 0f) {
                val endX = left + (right - left) * firstStroke
                val endY = top + (bottom - top) * firstStroke
                drawLine(
                    color = shadowColor,
                    start = Offset(left, top) + shadowOffset,
                    end = Offset(endX, endY) + shadowOffset,
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = drawColor,
                    start = Offset(left, top),
                    end = Offset(endX, endY),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
            }

            if (secondStroke > 0f) {
                val endX = right - (right - left) * secondStroke
                val endY = top + (bottom - top) * secondStroke
                drawLine(
                    color = shadowColor,
                    start = Offset(right, top) + shadowOffset,
                    end = Offset(endX, endY) + shadowOffset,
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = drawColor,
                    start = Offset(right, top),
                    end = Offset(endX, endY),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
            }
        } else {
            val inset = strokeWidth * 0.55f
            val diameter = size.minDimension - inset * 2f
            val topLeft = Offset(
                x = (size.width - diameter) / 2f,
                y = (size.height - diameter) / 2f,
            )
            val arcSize = Size(diameter, diameter)
            val sweep = 360f * p

            drawArc(
                color = shadowColor,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft + Offset(0f, strokeWidth * 0.18f),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            drawArc(
                color = drawColor,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        }
    }
}

@Composable
private fun WinningStrikeOverlay(
    line: WinLine,
    lineColor: Color,
    cellSpacingDp: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    val progress = remember(line) { Animatable(0f) }
    LaunchedEffect(line) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 360,
                delayMillis = 120,
                easing = FastOutSlowInEasing,
            ),
        )
    }

    Canvas(modifier = modifier) {
        val spacingPx = cellSpacingDp.toPx()
        val cellSize = (size.width - spacingPx * (GameUiState.BOARD_SIZE - 1)) / GameUiState.BOARD_SIZE

        fun centerOf(index: Int): Offset {
            val row = index / GameUiState.BOARD_SIZE
            val col = index % GameUiState.BOARD_SIZE
            return Offset(
                x = col * (cellSize + spacingPx) + cellSize / 2f,
                y = row * (cellSize + spacingPx) + cellSize / 2f,
            )
        }

        val rawStart = centerOf(line.indices.first())
        val rawEnd = centerOf(line.indices.last())
        val dx = rawEnd.x - rawStart.x
        val dy = rawEnd.y - rawStart.y
        val dist = hypot(dx, dy).coerceAtLeast(1f)
        val overhang = cellSize * 0.24f
        val unitX = dx / dist
        val unitY = dy / dist

        val start = Offset(rawStart.x - unitX * overhang, rawStart.y - unitY * overhang)
        val end = Offset(rawEnd.x + unitX * overhang, rawEnd.y + unitY * overhang)
        val currentEnd = Offset(
            x = start.x + (end.x - start.x) * progress.value,
            y = start.y + (end.y - start.y) * progress.value,
        )

        val coreWidth = (cellSize * 0.085f).coerceAtLeast(8f)
        drawLine(
            color = lineColor.copy(alpha = 0.28f),
            start = start,
            end = currentEnd,
            strokeWidth = coreWidth * 2.2f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = lineColor,
            start = start,
            end = currentEnd,
            strokeWidth = coreWidth,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun PlayerMarkGlyph(
    player: Player,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val strokeWidth = (size.minDimension * 0.22f).coerceAtLeast(2.5f)
        val inset = strokeWidth * 0.55f
        if (player == Player.X) {
            drawLine(
                color = color,
                start = Offset(inset, inset),
                end = Offset(size.width - inset, size.height - inset),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = color,
                start = Offset(size.width - inset, inset),
                end = Offset(inset, size.height - inset),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )
        } else {
            val diameter = size.minDimension - inset * 2f
            drawArc(
                color = color,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f),
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        }
    }
}
