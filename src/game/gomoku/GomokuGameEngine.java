package game.gomoku;

import game.BaseGameEngine;
import model.GameStatus;
import model.GameType;
import model.Piece;
import model.Position;

public class GomokuGameEngine extends BaseGameEngine {
    public GomokuGameEngine() {
        super(GameType.GOMOKU);
    }

    @Override
    protected String afterPlace(Position position) {
        if (hasFive(position)) {
            status = GameStatus.FINISHED;
            statusMessage = (currentPlayer == Piece.BLACK ? "黑棋" : "白棋") + " 连成五子，获胜。";
            return statusMessage;
        }
        if (board.isFull()) {
            status = GameStatus.FINISHED;
            statusMessage = "棋盘已满，双方平局。";
            return statusMessage;
        }
        currentPlayer = currentPlayer.opposite();
        statusMessage = "落子成功，当前执子方：" + (currentPlayer == Piece.BLACK ? "黑棋" : "白棋") + "。";
        return statusMessage;
    }

    private boolean hasFive(Position position) {
        int[][] dirs = {
            {1, 0}, {0, 1}, {1, 1}, {1, -1}
        };
        for (int[] dir : dirs) {
            int count = 1;
            count += countDirection(position, dir[0], dir[1]);
            count += countDirection(position, -dir[0], -dir[1]);
            if (count >= 5) {
                return true;
            }
        }
        return false;
    }

    private int countDirection(Position position, int dr, int dc) {
        int row = position.getRow() + dr;
        int col = position.getCol() + dc;
        int count = 0;
        while (row >= 0 && row < board.getSize() && col >= 0 && col < board.getSize()) {
            Position next = new Position(row, col);
            if (board.get(next) != currentPlayer) {
                break;
            }
            count++;
            row += dr;
            col += dc;
        }
        return count;
    }
}
