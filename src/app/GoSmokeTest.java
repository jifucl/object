package app;

import game.GameEngine;
import model.GameSnapshot;
import model.GameType;
import model.Piece;
import model.Position;
import persistence.SaveLoadManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class GoSmokeTest {
    public static void main(String[] args) throws Exception {
        System.out.println("========== 围棋基础测试 ==========");
        testPassAndFinish();
        testSimpleCapture();
        testSaveLoad();
        System.out.println("围棋基础测试通过。");
    }

    private static void testPassAndFinish() {
        GameEngine engine = GameFactory.create(GameType.GO);
        engine.start(9);
        engine.pass();
        String result = engine.pass();
        if (!result.contains("结束")) {
            throw new IllegalStateException("连续虚着终局判断失败");
        }
    }

    private static void testSimpleCapture() {
        GameEngine engine = GameFactory.create(GameType.GO);
        engine.start(9);
        engine.place(1, 1); // B
        engine.place(0, 1); // W
        engine.place(0, 0); // B
        engine.place(1, 0); // W
        engine.place(2, 2); // B
        engine.place(1, 2); // W
        engine.place(3, 3); // B
        String result = engine.place(2, 1); // W captures B(1,1)
        if (!result.contains("提走")) {
            throw new IllegalStateException("围棋提子逻辑失败");
        }
        if (engine.getBoard().get(new Position(1, 1)) != Piece.EMPTY) {
            throw new IllegalStateException("被提走的棋子仍存在");
        }
    }

    private static void testSaveLoad() throws Exception {
        GameEngine engine = GameFactory.create(GameType.GO);
        engine.start(9);
        engine.place(0, 0);
        engine.pass();
        Path path = Paths.get("/tmp/go_demo_save.txt");
        SaveLoadManager.save(engine.saveSnapshot(), path);
        if (!Files.exists(path)) {
            throw new IllegalStateException("围棋存档失败");
        }
        GameSnapshot snapshot = SaveLoadManager.load(path);
        GameEngine restored = GameFactory.create(snapshot.getGameType());
        restored.restore(snapshot);
        if (restored.getBoard().get(new Position(0, 0)) != Piece.BLACK) {
            throw new IllegalStateException("围棋读档恢复失败");
        }
    }
}
