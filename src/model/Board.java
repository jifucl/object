package model;

public class Board {
    private final int size;
    private final Piece[][] grid;

    public Board(int size) {
        this.size = size;
        this.grid = new Piece[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                grid[i][j] = Piece.EMPTY;
            }
        }
    }

    public int getSize() {
        return size;
    }

    public boolean isInside(Position position) {
        int row = position.getRow();
        int col = position.getCol();
        return row >= 0 && row < size && col >= 0 && col < size;
    }

    public Piece get(Position position) {
        return grid[position.getRow()][position.getCol()];
    }

    public void set(Position position, Piece piece) {
        grid[position.getRow()][position.getCol()] = piece;
    }

    public boolean isFull() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (grid[i][j] == Piece.EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }

    public Board copy() {
        Board copy = new Board(size);
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                copy.grid[i][j] = this.grid[i][j];
            }
        }
        return copy;
    }

    public Iterable<Position> neighbors(Position position) {
        java.util.List<Position> result = new java.util.ArrayList<>();
        int row = position.getRow();
        int col = position.getCol();
        addIfInside(result, new Position(row - 1, col));
        addIfInside(result, new Position(row + 1, col));
        addIfInside(result, new Position(row, col - 1));
        addIfInside(result, new Position(row, col + 1));
        return result;
    }

    private void addIfInside(java.util.List<Position> result, Position position) {
        if (isInside(position)) {
            result.add(position);
        }
    }
}
