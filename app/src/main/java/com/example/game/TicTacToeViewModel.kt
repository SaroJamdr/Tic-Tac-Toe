package com.example.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TicTacToeViewModel(
    private val computerMoveDelayMs: Long = COMPUTER_MOVE_DELAY_MS,
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var computerMoveJob: Job? = null

    fun onCellTapped(index: Int) {
        val current = _uiState.value
        if (current.isComputerThinking || current.isComputerTurn) return
        applyMoveInternal(index)
        maybeScheduleComputerMove()
    }

    fun onSelectMode(mode: GameMode) {
        if (_uiState.value.gameMode == mode) return
        cancelComputerMove()
        _uiState.update { state ->
            val starter = if (mode == GameMode.VS_COMPUTER) state.humanPlayer else Player.X
            state.copy(
                gameMode = mode,
                board = List(GameUiState.BOARD_CELL_COUNT) { null },
                currentPlayer = starter,
                roundStarter = starter,
                status = GameStatus.Playing,
                lastMoveIndex = null,
                isComputerThinking = false,
            )
        }
        maybeScheduleComputerMove()
    }

    fun onSelectDifficulty(difficulty: Difficulty) {
        if (_uiState.value.difficulty == difficulty) return
        cancelComputerMove()
        _uiState.update { state ->
            if (state.gameMode != GameMode.VS_COMPUTER) {
                state.copy(difficulty = difficulty)
            } else {
                state.copy(
                    difficulty = difficulty,
                    board = List(GameUiState.BOARD_CELL_COUNT) { null },
                    currentPlayer = state.roundStarter,
                    status = GameStatus.Playing,
                    lastMoveIndex = null,
                    isComputerThinking = false,
                )
            }
        }
        maybeScheduleComputerMove()
    }

    fun onPlayAgain() {
        cancelComputerMove()
        _uiState.update { state ->
            val nextStarter = state.roundStarter.other()
            val updatedRounds = state.roundNumberByMode + (state.gameMode to (state.roundNumber + 1))
            state.copy(
                board = List(GameUiState.BOARD_CELL_COUNT) { null },
                currentPlayer = nextStarter,
                roundStarter = nextStarter,
                status = GameStatus.Playing,
                roundNumberByMode = updatedRounds,
                lastMoveIndex = null,
                isComputerThinking = false,
            )
        }
        maybeScheduleComputerMove()
    }

    fun onClearBoard() {
        cancelComputerMove()
        _uiState.update { state ->
            state.copy(
                board = List(GameUiState.BOARD_CELL_COUNT) { null },
                currentPlayer = state.roundStarter,
                status = GameStatus.Playing,
                lastMoveIndex = null,
                isComputerThinking = false,
            )
        }
        maybeScheduleComputerMove()
    }

    fun onSelectStarter(player: Player) {
        val current = _uiState.value
        if (!current.isBoardEmpty || current.status !is GameStatus.Playing) return
        cancelComputerMove()
        _uiState.update { state ->
            if (state.gameMode == GameMode.VS_COMPUTER) {
                // In computer mode, choosing X or O sets which mark you play as.
                // X still goes first if the board is fresh.
                state.copy(
                    humanPlayer = player,
                    roundStarter = Player.X,
                    currentPlayer = Player.X,
                    isComputerThinking = false,
                )
            } else {
                state.copy(
                    currentPlayer = player,
                    roundStarter = player,
                    isComputerThinking = false,
                )
            }
        }
        maybeScheduleComputerMove()
    }

    fun onRequestResetScores() {
        _uiState.update { it.copy(showResetDialog = true) }
    }

    fun onDismissResetDialog() {
        _uiState.update { it.copy(showResetDialog = false) }
    }

    fun onConfirmResetScores() {
        cancelComputerMove()
        _uiState.update { state ->
            val updatedScores = state.scoresByMode + (state.gameMode to Scoreboard())
            val updatedRounds = state.roundNumberByMode + (state.gameMode to 1)
            val starter = if (state.gameMode == GameMode.VS_COMPUTER) Player.X else Player.X
            state.copy(
                board = List(GameUiState.BOARD_CELL_COUNT) { null },
                currentPlayer = starter,
                roundStarter = starter,
                status = GameStatus.Playing,
                scoresByMode = updatedScores,
                roundNumberByMode = updatedRounds,
                lastMoveIndex = null,
                isComputerThinking = false,
                showResetDialog = false,
            )
        }
        maybeScheduleComputerMove()
    }

    fun onOpenRules() {
        _uiState.update { it.copy(showRulesSheet = true) }
    }

    fun onDismissRules() {
        _uiState.update { it.copy(showRulesSheet = false) }
    }

    fun onToggleTheme(currentlyDark: Boolean) {
        _uiState.update { it.copy(isDarkThemeOverride = !currentlyDark) }
    }

    private fun applyMoveInternal(index: Int) {
        _uiState.update { state ->
            if (state.status !is GameStatus.Playing) return@update state
            val updatedBoard = TicTacToeEngine.applyMove(
                board = state.board,
                index = index,
                player = state.currentPlayer,
            ) ?: return@update state

            val outcome = TicTacToeEngine.evaluateBoard(updatedBoard)
            val currentScores = state.scores
            val updatedModeScores = when (outcome) {
                is GameStatus.Won -> when (outcome.winner) {
                    Player.X -> currentScores.copy(xWins = currentScores.xWins + 1)
                    Player.O -> currentScores.copy(oWins = currentScores.oWins + 1)
                }
                GameStatus.Draw -> currentScores.copy(draws = currentScores.draws + 1)
                GameStatus.Playing -> currentScores
            }

            state.copy(
                board = updatedBoard,
                currentPlayer = if (outcome is GameStatus.Playing) {
                    state.currentPlayer.other()
                } else {
                    state.currentPlayer
                },
                status = outcome,
                scoresByMode = state.scoresByMode + (state.gameMode to updatedModeScores),
                lastMoveIndex = index,
                isComputerThinking = false,
            )
        }
    }

    private fun maybeScheduleComputerMove() {
        val state = _uiState.value
        if (!state.isComputerTurn) return

        cancelComputerMove()
        _uiState.update { it.copy(isComputerThinking = true) }

        val snapshotBoard = state.board
        val cpuPlayer = state.computerPlayer
        val difficulty = state.difficulty

        computerMoveJob = viewModelScope.launch {
            if (computerMoveDelayMs > 0L) {
                delay(computerMoveDelayMs)
            }
            val moveIndex = TicTacToeEngine.chooseComputerMove(
                board = snapshotBoard,
                computerPlayer = cpuPlayer,
                difficulty = difficulty,
            )
            if (moveIndex != null) {
                applyMoveInternal(moveIndex)
            } else {
                _uiState.update { it.copy(isComputerThinking = false) }
            }
        }
    }

    private fun cancelComputerMove() {
        computerMoveJob?.cancel()
        computerMoveJob = null
    }

    override fun onCleared() {
        cancelComputerMove()
        super.onCleared()
    }

    companion object {
        const val COMPUTER_MOVE_DELAY_MS = 380L
    }
}
