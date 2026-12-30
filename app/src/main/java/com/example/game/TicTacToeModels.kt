package com.example.game

enum class Player(val symbol: String) {
    X("X"),
    O("O");

    fun other(): Player = if (this == X) O else X
}

enum class GameMode {
    LOCAL_TWO_PLAYER,
    VS_COMPUTER,
}

enum class Difficulty {
    EASY,
    MEDIUM,
    HARD,
}

enum class WinLineType {
    ROW,
    COLUMN,
    DIAGONAL,
}

data class WinLine(
    val indices: List<Int>,
    val type: WinLineType,
    val number: Int,
)

sealed interface GameStatus {
    data object Playing : GameStatus
    data class Won(val winner: Player, val line: WinLine) : GameStatus
    data object Draw : GameStatus
}

data class Scoreboard(
    val xWins: Int = 0,
    val oWins: Int = 0,
    val draws: Int = 0,
)

data class GameUiState(
    val board: List<Player?> = List(BOARD_CELL_COUNT) { null },
    val gameMode: GameMode = GameMode.LOCAL_TWO_PLAYER,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val humanPlayer: Player = Player.X,
    val currentPlayer: Player = Player.X,
    val roundStarter: Player = Player.X,
    val status: GameStatus = GameStatus.Playing,
    val scoresByMode: Map<GameMode, Scoreboard> = emptyMap(),
    val roundNumberByMode: Map<GameMode, Int> = emptyMap(),
    val lastMoveIndex: Int? = null,
    val isComputerThinking: Boolean = false,
    val isDarkThemeOverride: Boolean? = null,
    val showRulesSheet: Boolean = false,
    val showResetDialog: Boolean = false,
) {
    val scores: Scoreboard
        get() = scoresByMode[gameMode] ?: Scoreboard()

    val roundNumber: Int
        get() = roundNumberByMode[gameMode] ?: 1

    val computerPlayer: Player
        get() = humanPlayer.other()

    val isComputerTurn: Boolean
        get() = gameMode == GameMode.VS_COMPUTER &&
            status is GameStatus.Playing &&
            currentPlayer == computerPlayer

    val isBoardEmpty: Boolean
        get() = board.all { it == null }

    val nextRoundStarter: Player
        get() = if (status is GameStatus.Playing) roundStarter else roundStarter.other()

    val winningIndices: Set<Int>
        get() = (status as? GameStatus.Won)?.line?.indices?.toSet().orEmpty()

    companion object {
        const val BOARD_SIZE = 3
        const val BOARD_CELL_COUNT = BOARD_SIZE * BOARD_SIZE
    }
}
