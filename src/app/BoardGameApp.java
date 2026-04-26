package app;

import command.CommandParser;
import command.CommandType;
import command.PlatformCommand;
import game.GameEngine;
import model.GameSnapshot;
import model.GameStatus;
import model.GameType;
import persistence.SaveLoadManager;
import ui.ConsoleBoardRenderer;
import ui.ConsoleScreen;
import ui.GameScreenBuilder;
import ui.ScreenDirector;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class BoardGameApp {
    private final Scanner scanner;
    private final ConsoleBoardRenderer renderer;
    private final ScreenDirector screenDirector;
    private final CommandParser commandParser;
    private GameEngine engine;
    private boolean helpVisible;

    public BoardGameApp() {
        this.scanner = new Scanner(System.in);
        this.renderer = new ConsoleBoardRenderer();
        this.screenDirector = new ScreenDirector();
        this.commandParser = new CommandParser();
        this.helpVisible = true;
    }

    public void run() {
        System.out.println("========== 棋类对战平台 ==========");
        boolean shouldRender = true;
        while (true) {
            if (shouldRender) {
                renderCurrentScreen();
            }
            System.out.print("请输入指令：");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                shouldRender = false;
                continue;
            }
            PlatformCommand command = commandParser.parse(line);
            if (command.getType() == CommandType.EXIT) {
                System.out.println("平台已退出。");
                break;
            }
            shouldRender = handleCommand(command);
        }
    }

    private boolean handleCommand(PlatformCommand command) {
        String[] parts = command.getArgs();
        try {
            switch (command.getType()) {
                case START:
                    startGame(parts);
                    return true;
                case PLACE:
                    place(parts);
                    return true;
                case RESTART:
                    restart();
                    return true;
                case PASS:
                    requireEngine();
                    System.out.println(engine.pass());
                    return true;
                case UNDO:
                    requireEngine();
                    System.out.println(engine.undo());
                    return true;
                case RESIGN:
                    requireEngine();
                    System.out.println(engine.resign());
                    return true;
                case SAVE:
                    requireEngine();
                    save(parts);
                    return false;
                case LOAD:
                    load(parts);
                    return true;
                case SHOW:
                    requireEngine();
                    return true;
                case HIDE_HELP:
                    helpVisible = false;
                    System.out.println("操作提示已隐藏。");
                    return true;
                case SHOW_HELP:
                    helpVisible = true;
                    System.out.println("操作提示已显示。");
                    return true;
                default:
                    System.out.println("不合法的指令：" + command.getRaw());
                    return false;
            }
        } catch (Exception e) {
            System.out.println("执行失败：" + e.getMessage());
            return false;
        }
        return false;
    }

    private void startGame(String[] parts) {
        if (parts.length != 3) {
            System.out.println("开始游戏指令格式错误。");
            return;
        }
        int size;
        try {
            size = Integer.parseInt(parts[2]);
        } catch (NumberFormatException e) {
            System.out.println("棋盘大小必须是整数。");
            return;
        }
        if (size < 8 || size > 19) {
            System.out.println("棋盘大小不符合要求，必须在 8 到 19 之间。");
            return;
        }
        GameType type;
        if ("gomoku".equalsIgnoreCase(parts[1])) {
            type = GameType.GOMOKU;
        } else if ("go".equalsIgnoreCase(parts[1])) {
            type = GameType.GO;
        } else {
            System.out.println("未知游戏类型，只支持 gomoku 或 go。");
            return;
        }
        engine = GameFactory.create(type);
        engine.start(size);
        System.out.println(engine.getStatusMessage());
    }

    private void place(String[] parts) {
        requireEngine();
        if (parts.length != 3) {
            System.out.println("落子指令格式错误。");
            return;
        }
        int row;
        int col;
        try {
            row = Integer.parseInt(parts[1]);
            col = Integer.parseInt(parts[2]);
        } catch (NumberFormatException e) {
            System.out.println("落子坐标必须是整数。");
            return;
        }
        System.out.println(engine.place(row, col));
    }

    private void restart() {
        requireEngine();
        GameType type = engine.getGameType();
        int size = engine.getBoard().getSize();
        engine = GameFactory.create(type);
        engine.start(size);
        System.out.println("已重新开始当前对局。");
    }

    private void save(String[] parts) throws Exception {
        if (parts.length != 2) {
            System.out.println("保存指令格式错误。");
            return;
        }
        Path path = Paths.get(parts[1]);
        SaveLoadManager.save(engine.saveSnapshot(), path);
        System.out.println("局面已保存到：" + path);
    }

    private void load(String[] parts) throws Exception {
        if (parts.length != 2) {
            System.out.println("读取指令格式错误。");
            return;
        }
        Path path = Paths.get(parts[1]);
        GameSnapshot snapshot = SaveLoadManager.load(path);
        engine = GameFactory.create(snapshot.getGameType());
        engine.restore(snapshot);
        System.out.println("局面已从文件恢复：" + path);
    }

    private void renderCurrentScreen() {
        ConsoleScreen screen = screenDirector.construct(new GameScreenBuilder(engine, renderer, helpVisible));
        System.out.println(screen.render());
    }

    private void requireEngine() {
        if (engine == null) {
            throw new IllegalStateException("当前没有开始中的游戏。");
        }
    }
}
