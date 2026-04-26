package app;

import game.GameEngine;
import game.go.GoGameEngine;
import game.gomoku.GomokuGameEngine;
import model.GameType;

public class GameFactory {
    public static GameEngine create(GameType gameType) {
        if (gameType == GameType.GOMOKU) {
            return new GomokuGameEngine();
        }
        if (gameType == GameType.GO) {
            return new GoGameEngine();
        }
        throw new IllegalArgumentException("未知游戏类型。");
    }
}
