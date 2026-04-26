package app;

import game.GameEngine;
import model.GameSnapshot;
import model.GameType;
import persistence.SaveLoadManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class PlatformSmokeTest {
    public static void main(String[] args) throws Exception {
        System.out.println("========== 平台基础测试 ==========");
        testGomokuFlow();
        testSaveLoad();
        System.out.println("基础测试通过。");
    }

    private static void testGomokuFlow() {
        GameEngine engine = GameFactory.create(GameType.GOMOKU);
        engine.start(10);
        engine.place(0, 0);
        engine.place(0, 1);
        engine.undo();
        if (engine.getBoard().get(new model.Position(0, 1)) != model.Piece.EMPTY) {
            throw new IllegalStateException("悔棋失败");
        }
    }

    private static void testSaveLoad() throws Exception {
        GameEngine engine = GameFactory.create(GameType.GOMOKU);
        engine.start(10);
        engine.place(0, 0);
        engine.place(1, 1);

        Path path = Paths.get("/tmp/board_game_test_save.txt");
        SaveLoadManager.save(engine.saveSnapshot(), path);
        if (!Files.exists(path)) {
            throw new IllegalStateException("存档文件未写出");
        }

        GameSnapshot snapshot = SaveLoadManager.load(path);
        GameEngine restored = GameFactory.create(snapshot.getGameType());
        restored.restore(snapshot);
        if (restored.getBoard().get(new model.Position(0, 0)) != model.Piece.BLACK) {
            throw new IllegalStateException("读档恢复失败");
        }
    }
}
