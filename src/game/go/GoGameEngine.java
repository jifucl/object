package game.go;

import game.BaseGameEngine;
import model.Board;
import model.GameStatus;
import model.GameType;
import model.Move;
import model.Piece;
import model.Position;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class GoGameEngine extends BaseGameEngine {
    private int consecutivePasses;

    public GoGameEngine() {
        super(GameType.GO);
    }

    @Override
    public void start(int boardSize) {
        super.start(boardSize);
        this.consecutivePasses = 0;
    }

    @Override
    protected String afterPlace(Position position) {
        Piece placedPiece = currentPlayer;
        Piece opponent = currentPlayer.opposite();

        List<Position> captured = captureOpponentGroups(position, opponent);
        if (!hasLiberty(board, position, placedPiece)) {
            board.set(position, Piece.EMPTY);
            restoreCaptured(captured, opponent);
            if (!history.isEmpty()) {
                history.remove(history.size() - 1);
            }
            return "该落子不合法，不能下成无气棋。";
        }

        consecutivePasses = 0;
        currentPlayer = currentPlayer.opposite();
        statusMessage = "落子成功";
        if (!captured.isEmpty()) {
            statusMessage += "，提走 " + captured.size() + " 枚棋子";
        }
        statusMessage += "，当前执子方：" + (currentPlayer == Piece.BLACK ? "黑棋" : "白棋") + "。";
        return statusMessage;
    }

    @Override
    public String pass() {
        if (status != GameStatus.PLAYING) {
            return "当前没有正在进行的对局。";
        }
        history.add(model.Move.pass(currentPlayer));
        consecutivePasses++;
        if (consecutivePasses >= 2) {
            status = GameStatus.FINISHED;
            statusMessage = settleGame();
            snapshots.add(saveSnapshot());
            return statusMessage;
        }
        currentPlayer = currentPlayer.opposite();
        statusMessage = "当前玩家选择虚着，轮到 " + (currentPlayer == Piece.BLACK ? "黑棋" : "白棋") + "。";
        snapshots.add(saveSnapshot());
        return statusMessage;
    }

    @Override
    protected int getExtraStateValue() {
        return consecutivePasses;
    }

    @Override
    protected void restoreExtraState(int value) {
        this.consecutivePasses = value;
    }

    private List<Position> captureOpponentGroups(Position placed, Piece opponent) {
        List<Position> captured = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        for (Position neighbor : board.neighbors(placed)) {
            if (board.get(neighbor) != opponent) {
                continue;
            }
            String key = neighbor.getRow() + "_" + neighbor.getCol();
            if (visited.contains(key)) {
                continue;
            }
            List<Position> group = collectGroup(board, neighbor, opponent, visited);
            if (!groupHasLiberty(board, group)) {
                for (Position pos : group) {
                    board.set(pos, Piece.EMPTY);
                    captured.add(pos);
                }
            }
        }
        return captured;
    }

    private void restoreCaptured(List<Position> captured, Piece opponent) {
        for (Position pos : captured) {
            board.set(pos, opponent);
        }
    }

    private boolean hasLiberty(Board board, Position start, Piece piece) {
        List<Position> group = collectGroup(board, start, piece, new HashSet<>());
        return groupHasLiberty(board, group);
    }

    private boolean groupHasLiberty(Board board, List<Position> group) {
        for (Position pos : group) {
            for (Position neighbor : board.neighbors(pos)) {
                if (board.get(neighbor) == Piece.EMPTY) {
                    return true;
                }
            }
        }
        return false;
    }

    private List<Position> collectGroup(Board board, Position start, Piece piece, Set<String> visited) {
        List<Position> group = new ArrayList<>();
        Queue<Position> queue = new ArrayDeque<>();
        queue.add(start);
        visited.add(start.getRow() + "_" + start.getCol());

        while (!queue.isEmpty()) {
            Position current = queue.poll();
            group.add(current);
            for (Position neighbor : board.neighbors(current)) {
                String key = neighbor.getRow() + "_" + neighbor.getCol();
                if (!visited.contains(key) && board.get(neighbor) == piece) {
                    visited.add(key);
                    queue.add(neighbor);
                }
            }
        }
        return group;
    }

    private String settleGame() {
        int blackScore = countScore(Piece.BLACK);
        int whiteScore = countScore(Piece.WHITE);
        if (blackScore > whiteScore) {
            return "双方连续虚着，围棋对局结束。黑棋胜，黑棋 " + blackScore + " 子，白棋 " + whiteScore + " 子。";
        }
        if (whiteScore > blackScore) {
            return "双方连续虚着，围棋对局结束。白棋胜，黑棋 " + blackScore + " 子，白棋 " + whiteScore + " 子。";
        }
        return "双方连续虚着，围棋对局结束。双方平局，黑棋 " + blackScore + " 子，白棋 " + whiteScore + " 子。";
    }

    private int countScore(Piece piece) {
        int score = 0;
        Set<String> visited = new HashSet<>();

        for (int r = 0; r < board.getSize(); r++) {
            for (int c = 0; c < board.getSize(); c++) {
                Position pos = new Position(r, c);
                Piece current = board.get(pos);
                if (current == piece) {
                    score++;
                } else if (current == Piece.EMPTY && !visited.contains(r + "_" + c)) {
                    Set<String> owners = new HashSet<>();
                    List<Position> region = collectEmptyRegion(pos, visited, owners);
                    if (owners.size() == 1) {
                        String owner = owners.iterator().next();
                        if (piece.name().equals(owner)) {
                            score += region.size();
                        }
                    }
                }
            }
        }
        return score;
    }

    private List<Position> collectEmptyRegion(Position start, Set<String> visited, Set<String> owners) {
        List<Position> region = new ArrayList<>();
        Queue<Position> queue = new ArrayDeque<>();
        queue.add(start);
        visited.add(start.getRow() + "_" + start.getCol());

        while (!queue.isEmpty()) {
            Position current = queue.poll();
            region.add(current);
            for (Position neighbor : board.neighbors(current)) {
                Piece piece = board.get(neighbor);
                String key = neighbor.getRow() + "_" + neighbor.getCol();
                if (piece == Piece.EMPTY) {
                    if (!visited.contains(key)) {
                        visited.add(key);
                        queue.add(neighbor);
                    }
                } else {
                    owners.add(piece.name());
                }
            }
        }
        return region;
    }
}
