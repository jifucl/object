package model;

public enum GameType {
    GOMOKU("五子棋"),
    GO("围棋");

    private final String displayName;

    GameType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
