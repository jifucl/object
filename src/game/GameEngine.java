package game;

import model.GameSnapshot;
import model.GameStatus;
import model.GameType;
import model.Move;
import model.Piece;

public interface GameEngine {
    GameType getGameType();

    void start(int boardSize);

    String place(int row, int col);

    String pass();

    String undo();

    String resign();

    GameSnapshot saveSnapshot();

    void restore(GameSnapshot snapshot);

    GameStatus getStatus();

    Piece getCurrentPlayer();

    model.Board getBoard();

    String getStatusMessage();
}
