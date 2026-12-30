package com.example.game

import kotlin.random.Random

object TicTacToeEngine {

    val WIN_LINES: List<WinLine> = listOf(
        // Rows
        WinLine(indices = listOf(0, 1, 2), type = WinLineType.ROW, number = 1),
        WinLine(indices = listOf(3, 4, 5), type = WinLineType.ROW, number = 2),
        WinLine(indices = listOf(6, 7, 8), type = WinLineType.ROW, number = 3),
        // Columns
        WinLine(indices = listOf(0, 3, 6), type = WinLineType.COLUMN, number = 1),
        WinLine(indices = listOf(1, 4, 7), type = WinLineType.COLUMN, number = 2),
        WinLine(indices = listOf(2, 5, 8), type = WinLineType.COLUMN, number = 3),
        // Diagonals
        WinLine(indices = listOf(0, 4, 8), type = WinLineType.DIAGONAL, number = 1),
        WinLine(indices = listOf(2, 4, 6), type = WinLineType.DIAGONAL, number = 2),
    )

    fun evaluateBoard(board: List<Player?>): GameStatus {
        require(board.size == GameUiState.BOARD_CELL_COUNT) {
            "Board must contain exactly ${GameUiState.BOARD_CELL_COUNT} cells."
        }

        for (line in WIN_LINES) {
            val first = board[line.indices[0]] ?: continue
            if (board[line.indices[1]] == first && board[line.indices[2]] == first) {
                return GameStatus.Won(winner = first, line = line)
            }
        }

        return if (board.none { it == null }) {
            GameStatus.Draw
        } else {
            GameStatus.Playing
        }
    }

    fun applyMove(
        board: List<Player?>,
        index: Int,
        player: Player,
    ): List<Player?>? {
        if (index !in 0 until GameUiState.BOARD_CELL_COUNT) return null
        if (board[index] != null) return null
        return board.toMutableList().also { it[index] = player }
    }

    fun chooseComputerMove(
        board: List<Player?>,
        computerPlayer: Player,
        difficulty: Difficulty,
        random: Random = Random.Default,
    ): Int? {
        val emptyIndices = board.indices.filter { board[it] == null }
        if (emptyIndices.isEmpty()) return null

        return when (difficulty) {
            Difficulty.EASY -> emptyIndices.random(random)
            Difficulty.MEDIUM -> {
                // Always take an immediate winning move if available.
                val winningMove = findImmediateWinningMove(board, computerPlayer)
                if (winningMove != null) return winningMove

                // 65% of the time play optimally (blocks threats & strong lines); otherwise pick randomly.
                if (random.nextFloat() < 0.65f) {
                    findBestMoveMinimax(board, computerPlayer)
                } else {
                    emptyIndices.random(random)
                }
            }
            Difficulty.HARD -> {
                // Quick deterministic opening when board is empty to avoid redundant recursion.
                if (emptyIndices.size == GameUiState.BOARD_CELL_COUNT) {
                    listOf(0, 2, 4, 6, 8).random(random)
                } else {
                    findBestMoveMinimax(board, computerPlayer)
                }
            }
        }
    }

    private fun findImmediateWinningMove(board: List<Player?>, player: Player): Int? {
        for (index in board.indices) {
            if (board[index] != null) continue
            val candidate = board.toMutableList().also { it[index] = player }
            if (evaluateBoard(candidate) is GameStatus.Won) {
                return index
            }
        }
        return null
    }

    private fun findBestMoveMinimax(
        board: List<Player?>,
        maximizingPlayer: Player,
    ): Int {
        val working = board.toMutableList()
        var bestScore = Int.MIN_VALUE
        var bestMove = working.indexOfFirst { it == null }

        for (index in working.indices) {
            if (working[index] != null) continue
            working[index] = maximizingPlayer
            val score = minimax(
                board = working,
                depth = 0,
                isMaximizing = false,
                maximizingPlayer = maximizingPlayer,
                alpha = Int.MIN_VALUE,
                beta = Int.MAX_VALUE,
            )
            working[index] = null

            if (score > bestScore) {
                bestScore = score
                bestMove = index
            }
        }

        return bestMove
    }

    private fun minimax(
        board: MutableList<Player?>,
        depth: Int,
        isMaximizing: Boolean,
        maximizingPlayer: Player,
        alpha: Int,
        beta: Int,
    ): Int {
        when (val status = evaluateBoard(board)) {
            is GameStatus.Won -> {
                return if (status.winner == maximizingPlayer) 10 - depth else depth - 10
            }
            GameStatus.Draw -> return 0
            GameStatus.Playing -> Unit
        }

        var localAlpha = alpha
        var localBeta = beta

        if (isMaximizing) {
            var bestScore = Int.MIN_VALUE
            for (index in board.indices) {
                if (board[index] != null) continue
                board[index] = maximizingPlayer
                val score = minimax(
                    board = board,
                    depth = depth + 1,
                    isMaximizing = false,
                    maximizingPlayer = maximizingPlayer,
                    alpha = localAlpha,
                    beta = localBeta,
                )
                board[index] = null
                if (score > bestScore) bestScore = score
                if (score > localAlpha) localAlpha = score
                if (localBeta <= localAlpha) break
            }
            return bestScore
        } else {
            val opponent = maximizingPlayer.other()
            var bestScore = Int.MAX_VALUE
            for (index in board.indices) {
                if (board[index] != null) continue
                board[index] = opponent
                val score = minimax(
                    board = board,
                    depth = depth + 1,
                    isMaximizing = true,
                    maximizingPlayer = maximizingPlayer,
                    alpha = localAlpha,
                    beta = localBeta,
                )
                board[index] = null
                if (score < bestScore) bestScore = score
                if (score < localBeta) localBeta = score
                if (localBeta <= localAlpha) break
            }
            return bestScore
        }
    }
}
