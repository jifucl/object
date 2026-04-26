package model;

import java.util.ArrayList;
import java.util.List;

public class GameSnapshot {
    private final GameType gameType;
    private final Board board;
    private final Piece currentPlayer;
    private final GameStatus status;
    private final String message;
    private final List<Move> moveHistory;
    private final int extraState;

    public GameSnapshot(
        GameType gameType,
        Board board,
        Piece currentPlayer,
        GameStatus status,
        String message,
        List<Move> moveHistory,
        int extraState
    ) {
        this.gameType = gameType;
        this.board = board.copy();
        this.currentPlayer = currentPlayer;
        this.status = status;
        this.message = message;
        this.moveHistory = new ArrayList<>(moveHistory);
        this.extraState = extraState;
    }

    public GameType getGameType() {
        return gameType;
    }

    public Board getBoard() {
        return board.copy();
    }

    public Piece getCurrentPlayer() {
        return currentPlayer;
    }

    public GameStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public List<Move> getMoveHistory() {
        return new ArrayList<>(moveHistory);
    }

    public int getExtraState() {
        return extraState;
    }
}
