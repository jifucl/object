package ui;

import model.Board;
import model.Piece;
import model.Position;

public class ConsoleBoardRenderer {
    public String render(Board board) {
        StringBuilder sb = new StringBuilder();
        sb.append("   ");
        for (int c = 0; c < board.getSize(); c++) {
            sb.append(String.format("%2d ", c));
        }
        sb.append('\n');
        for (int r = 0; r < board.getSize(); r++) {
            sb.append(String.format("%2d ", r));
            for (int c = 0; c < board.getSize(); c++) {
                Piece piece = board.get(new Position(r, c));
                sb.append(" ").append(piece.getSymbol()).append(" ");
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
