package com.example

import com.example.game.Difficulty
import com.example.game.GameMode
import com.example.game.GameStatus
import com.example.game.Player
import com.example.game.TicTacToeEngine
import com.example.game.TicTacToeViewModel
import com.example.game.WinLineType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class TicTacToeEngineTest {

    @Test
    fun horizontalRowWinDetected() {
        val board = listOf(
            Player.X, Player.X, Player.X,
            Player.O, Player.O, null,
            null, null, null,
        )
        val status = TicTacToeEngine.evaluateBoard(board) as GameStatus.Won
        assertEquals(Player.X, status.winner)
        assertEquals(WinLineType.ROW, status.line.type)
        assertEquals(listOf(0, 1, 2), status.line.indices)
    }

    @Test
    fun verticalColumnWinDetected() {
        val board = listOf(
            Player.X, Player.O, null,
            Player.X, Player.O, null,
            null, Player.O, Player.X,
        )
        val status = TicTacToeEngine.evaluateBoard(board) as GameStatus.Won
        assertEquals(Player.O, status.winner)
        assertEquals(WinLineType.COLUMN, status.line.type)
        assertEquals(listOf(1, 4, 7), status.line.indices)
    }

    @Test
    fun diagonalWinOnFinalMoveTakesPriorityOverDraw() {
        val board = listOf(
            Player.X, Player.O, Player.X,
            Player.O, Player.X, Player.O,
            Player.O, Player.X, Player.X,
        )
        val status = TicTacToeEngine.evaluateBoard(board) as GameStatus.Won
        assertEquals(Player.X, status.winner)
        assertEquals(WinLineType.DIAGONAL, status.line.type)
        assertEquals(listOf(0, 4, 8), status.line.indices)
    }

    @Test
    fun fullBoardWithNoLineIsDraw() {
        val board = listOf(
            Player.X, Player.O, Player.X,
            Player.X, Player.O, Player.O,
            Player.O, Player.X, Player.X,
        )
        assertEquals(GameStatus.Draw, TicTacToeEngine.evaluateBoard(board))
    }

    @Test
    fun applyMoveRejectsOccupiedCell() {
        val board = listOf(
            Player.X, null, null,
            null, null, null,
            null, null, null,
        )
        assertNull(TicTacToeEngine.applyMove(board, 0, Player.O))
    }

    @Test
    fun hardAiTakesWinningMoveImmediately() {
        val board = listOf(
            Player.O, Player.O, null,
            Player.X, Player.X, null,
            null, null, null,
        )
        val move = TicTacToeEngine.chooseComputerMove(board, Player.O, Difficulty.HARD, Random(1))
        assertEquals(2, move)
    }

    @Test
    fun hardAiBlocksOpponentImmediateWin() {
        val board = listOf(
            Player.X, Player.X, null,
            null, Player.O, null,
            null, null, null,
        )
        val move = TicTacToeEngine.chooseComputerMove(board, Player.O, Difficulty.HARD, Random(1))
        assertEquals(2, move)
    }

    @Test
    fun easyAiPicksValidEmptySquare() {
        val board = listOf(
            Player.X, Player.O, Player.X,
            Player.O, null, Player.X,
            Player.X, Player.O, Player.O,
        )
        val move = TicTacToeEngine.chooseComputerMove(board, Player.O, Difficulty.EASY, Random(42))
        assertEquals(4, move)
    }

    @Test
    fun viewModelAlternatesStarterAndTracksScores() {
        val vm = TicTacToeViewModel(computerMoveDelayMs = 0L)
        vm.onCellTapped(0)
        vm.onCellTapped(3)
        vm.onCellTapped(1)
        vm.onCellTapped(4)
        vm.onCellTapped(2)

        assertTrue(vm.uiState.value.status is GameStatus.Won)
        assertEquals(1, vm.uiState.value.scores.xWins)
        assertEquals(0, vm.uiState.value.scores.oWins)

        vm.onCellTapped(5)
        assertNull(vm.uiState.value.board[5])

        vm.onPlayAgain()
        assertEquals(2, vm.uiState.value.roundNumber)
        assertEquals(Player.O, vm.uiState.value.currentPlayer)
        assertEquals(Player.O, vm.uiState.value.roundStarter)
    }

    @Test
    fun computerModePlaysResponseAndSeparatesScores() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val vm = TicTacToeViewModel(computerMoveDelayMs = 0L)
            // Win a local 2-player game first to verify mode score separation
            vm.onCellTapped(0)
            vm.onCellTapped(3)
            vm.onCellTapped(1)
            vm.onCellTapped(4)
            vm.onCellTapped(2)
            assertEquals(1, vm.uiState.value.scores.xWins)

            vm.onSelectMode(GameMode.VS_COMPUTER)
            vm.onSelectDifficulty(Difficulty.HARD)
            assertEquals(0, vm.uiState.value.scores.xWins)
            assertTrue(vm.uiState.value.isBoardEmpty)

            vm.onCellTapped(0)
            assertEquals(Player.X, vm.uiState.value.board[0])
            assertTrue(vm.uiState.value.isComputerThinking)

            // User tap during computer turn must be ignored
            vm.onCellTapped(1)
            assertNull(vm.uiState.value.board[1])

            advanceUntilIdle()
            val oIndex = vm.uiState.value.board.indexOfFirst { it == Player.O }
            assertNotNull(oIndex)
            assertTrue(oIndex >= 0)
            assertEquals(Player.X, vm.uiState.value.currentPlayer)

            // Switching back to 2 Players restores local scoreboard
            vm.onSelectMode(GameMode.LOCAL_TWO_PLAYER)
            assertEquals(1, vm.uiState.value.scores.xWins)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
