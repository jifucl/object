package app;

import game.GameEngine;
import model.GameType;
import model.Piece;
import model.Position;
import persistence.SaveLoadManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class CommandFlowTest {
    public static void main(String[] args) throws Exception {
        System.out.println("========== 平台命令流测试 ==========");
        testGomokuWin();
        testGomokuSaveLoad();
        testGoPassFinish();
        testGoCapture();
        System.out.println("平台命令流测试通过。");
    }

    private static void testGomokuWin() {
        GameEngine engine = GameFactory.create(GameType.GOMOKU);
        engine.start(10);
        engine.place(0, 0);
        engine.place(0, 1);
        engine.place(1, 0);
        engine.place(1, 1);
        engine.place(2, 0);
        engine.place(2, 1);
        engine.place(3, 0);
        engine.place(3, 1);
        String result = engine.place(4, 0);
        assertTrue(result.contains("获胜"), "五子棋连五判胜失败");
    }

    private static void testGomokuSaveLoad() throws Exception {
        GameEngine engine = GameFactory.create(GameType.GOMOKU);
        engine.start(10);
        engine.place(0, 0);
        engine.place(0, 1);

        Path savePath = Paths.get("/tmp/platform_gomoku_save.txt");
        SaveLoadManager.save(engine.saveSnapshot(), savePath);
        assertTrue(Files.exists(savePath), "五子棋存档未写出");

        GameEngine restored = GameFactory.create(GameType.GOMOKU);
        restored.restore(SaveLoadManager.load(savePath));
        assertTrue(restored.getBoard().get(new Position(0, 0)) == Piece.BLACK, "五子棋黑棋恢复失败");
        assertTrue(restored.getBoard().get(new Position(0, 1)) == Piece.WHITE, "五子棋白棋恢复失败");
    }

    private static void testGoPassFinish() {
        GameEngine engine = GameFactory.create(GameType.GO);
        engine.start(9);
        engine.place(0, 0);
        engine.place(0, 1);
        engine.pass();
        String result = engine.pass();
        assertTrue(result.contains("围棋对局结束"), "围棋连续虚着终局失败");
    }

    private static void testGoCapture() {
        GameEngine engine = GameFactory.create(GameType.GO);
        engine.start(9);
        engine.place(1, 1); // B
        engine.place(0, 1); // W
        engine.place(0, 0); // B
        engine.place(1, 0); // W
        engine.place(2, 2); // B
        engine.place(1, 2); // W
        engine.place(3, 3); // B
        String result = engine.place(2, 1); // W
        assertTrue(result.contains("提走"), "围棋提子失败");
        assertTrue(engine.getBoard().get(new Position(1, 1)) == Piece.EMPTY, "被提走棋子仍在棋盘上");
    }

    private static void assertTrue(boolean value, String message) {
        if (!value) {
            throw new IllegalStateException(message);
        }
    }
}
