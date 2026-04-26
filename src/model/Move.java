package model;

public class Move {
    private final Position position;
    private final Piece piece;
    private final boolean pass;
    private final boolean resign;

    private Move(Position position, Piece piece, boolean pass, boolean resign) {
        this.position = position;
        this.piece = piece;
        this.pass = pass;
        this.resign = resign;
    }

    public static Move place(Position position, Piece piece) {
        return new Move(position, piece, false, false);
    }

    public static Move pass(Piece piece) {
        return new Move(null, piece, true, false);
    }

    public static Move resign(Piece piece) {
        return new Move(null, piece, false, true);
    }

    public Position getPosition() {
        return position;
    }

    public Piece getPiece() {
        return piece;
    }

    public boolean isPass() {
        return pass;
    }

    public boolean isResign() {
        return resign;
    }
}
