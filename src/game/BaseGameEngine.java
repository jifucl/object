package game;

import model.Board;
import model.GameSnapshot;
import model.GameStatus;
import model.GameType;
import model.Move;
import model.Piece;
import model.Position;

import java.util.ArrayList;
import java.util.List;

public abstract class BaseGameEngine implements GameEngine {
    protected final GameType gameType;
    protected Board board;
    protected Piece currentPlayer;
    protected GameStatus status;
    protected String statusMessage;
    protected List<Move> history;
    protected List<GameSnapshot> snapshots;

    protected BaseGameEngine(GameType gameType) {
        this.gameType = gameType;
        this.status = GameStatus.NOT_STARTED;
        this.statusMessage = "游戏尚未开始。";
        this.history = new ArrayList<>();
        this.snapshots = new ArrayList<>();
    }

    @Override
    public GameType getGameType() {
        return gameType;
    }

    @Override
    public void start(int boardSize) {
        this.board = new Board(boardSize);
        this.currentPlayer = Piece.BLACK;
        this.status = GameStatus.PLAYING;
        this.statusMessage = gameType.getDisplayName() + " 已开始，当前执子方：黑棋。";
        this.history = new ArrayList<>();
        this.snapshots = new ArrayList<>();
        snapshots.add(saveSnapshot());
    }

    @Override
    public String place(int row, int col) {
        if (status != GameStatus.PLAYING) {
            return "当前没有正在进行的对局。";
        }

        Position position = new Position(row, col);
        if (!board.isInside(position)) {
            return "落子位置不合法。";
        }
        if (board.get(position) != Piece.EMPTY) {
            return "该位置已有棋子，不能落子。";
        }

        board.set(position, currentPlayer);
        history.add(Move.place(position, currentPlayer));
        String result = afterPlace(position);
        snapshots.add(saveSnapshot());
        return result;
    }

    protected abstract String afterPlace(Position position);

    @Override
    public String pass() {
        return "当前游戏不支持虚着。";
    }

    @Override
    public String undo() {
        if (status == GameStatus.NOT_STARTED) {
            return "当前没有可悔的对局。";
        }
        if (snapshots.size() <= 1) {
            return "当前无棋可悔。";
        }
        snapshots.remove(snapshots.size() - 1);
        GameSnapshot previous = snapshots.get(snapshots.size() - 1);
        restore(previous);
        if (!history.isEmpty()) {
            history.remove(history.size() - 1);
        }
        statusMessage = "已悔棋一步，当前执子方：" + (currentPlayer == Piece.BLACK ? "黑棋" : "白棋") + "。";
        return statusMessage;
    }

    @Override
    public String resign() {
        if (status != GameStatus.PLAYING) {
            return "当前没有正在进行的对局。";
        }
        status = GameStatus.FINISHED;
        Piece winner = currentPlayer.opposite();
        statusMessage = (currentPlayer == Piece.BLACK ? "黑棋" : "白棋") + " 认输，"
            + (winner == Piece.BLACK ? "黑棋" : "白棋") + " 获胜。";
        return statusMessage;
    }

    @Override
    public GameSnapshot saveSnapshot() {
        return new GameSnapshot(gameType, board, currentPlayer, status, statusMessage, history, getExtraStateValue());
    }

    @Override
    public void restore(GameSnapshot snapshot) {
        this.board = snapshot.getBoard();
        this.currentPlayer = snapshot.getCurrentPlayer();
        this.status = snapshot.getStatus();
        this.statusMessage = snapshot.getMessage();
        this.history = snapshot.getMoveHistory();
        this.snapshots = new ArrayList<>();
        restoreExtraState(snapshot.getExtraState());
        this.snapshots.add(saveSnapshot());
    }

    @Override
    public GameStatus getStatus() {
        return status;
    }

    @Override
    public Piece getCurrentPlayer() {
        return currentPlayer;
    }

    @Override
    public Board getBoard() {
        return board;
    }

    @Override
    public String getStatusMessage() {
        return statusMessage;
    }

    protected int getExtraStateValue() {
        return 0;
    }

    protected void restoreExtraState(int value) {
    }
}
