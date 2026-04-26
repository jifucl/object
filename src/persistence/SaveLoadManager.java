package persistence;

import model.Board;
import model.GameSnapshot;
import model.GameStatus;
import model.GameType;
import model.Move;
import model.Piece;
import model.Position;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class SaveLoadManager {
    public static void save(GameSnapshot snapshot, Path path) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(snapshot.getGameType().name());
        lines.add(String.valueOf(snapshot.getBoard().getSize()));
        lines.add(snapshot.getCurrentPlayer().name());
        lines.add(snapshot.getStatus().name());
        lines.add(snapshot.getMessage());
        lines.add(String.valueOf(snapshot.getExtraState()));

        Board board = snapshot.getBoard();
        for (int r = 0; r < board.getSize(); r++) {
            StringBuilder row = new StringBuilder();
            for (int c = 0; c < board.getSize(); c++) {
                row.append(board.get(new Position(r, c)).name());
                if (c < board.getSize() - 1) {
                    row.append(",");
                }
            }
            lines.add(row.toString());
        }

        Files.write(path, lines);
    }

    public static GameSnapshot load(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path);
        if (lines.size() < 6) {
            throw new IOException("存档文件内容不完整。");
        }
        GameType gameType = GameType.valueOf(lines.get(0));
        int size = Integer.parseInt(lines.get(1));
        Piece current = Piece.valueOf(lines.get(2));
        GameStatus status = GameStatus.valueOf(lines.get(3));
        String message = lines.get(4);
        int extraState = Integer.parseInt(lines.get(5));

        if (size < 8 || size > 19) {
            throw new IOException("存档中的棋盘大小不合法。");
        }
        if (lines.size() != 6 + size) {
            throw new IOException("存档中的棋盘数据与尺寸不匹配。");
        }

        Board board = new Board(size);
        for (int r = 0; r < size; r++) {
            String[] cells = lines.get(6 + r).split(",");
            if (cells.length != size) {
                throw new IOException("存档中的棋盘行数据不合法。");
            }
            for (int c = 0; c < size; c++) {
                board.set(new Position(r, c), Piece.valueOf(cells[c]));
            }
        }

        return new GameSnapshot(gameType, board, current, status, message, new ArrayList<Move>(), extraState);
    }
}
