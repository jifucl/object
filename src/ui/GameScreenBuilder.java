package ui;

import game.GameEngine;
import model.GameStatus;
import model.Piece;

public class GameScreenBuilder extends ConsoleScreenBuilder {
    private final GameEngine engine;
    private final ConsoleBoardRenderer renderer;
    private final boolean helpVisible;

    public GameScreenBuilder(GameEngine engine, ConsoleBoardRenderer renderer, boolean helpVisible) {
        this.engine = engine;
        this.renderer = renderer;
        this.helpVisible = helpVisible;
    }

    @Override
    public void buildHeader() {
        if (engine == null) {
            screen.addSection("当前暂无进行中的对局。");
        } else {
            screen.addSection("当前游戏类型：" + engine.getGameType().getDisplayName());
        }
    }

    @Override
    public void buildBoard() {
        if (engine != null) {
            screen.addSection(renderer.render(engine.getBoard()));
        }
    }

    @Override
    public void buildStatus() {
        if (engine != null) {
            StringBuilder status = new StringBuilder();
            status.append(engine.getStatusMessage());
            if (engine.getStatus() == GameStatus.PLAYING) {
                status.append("\n当前轮到：")
                    .append(engine.getCurrentPlayer() == Piece.BLACK ? "黑棋" : "白棋");
            }
            screen.addSection(status.toString());
        }
    }

    @Override
    public void buildHelp() {
        if (helpVisible) {
            screen.addSection(buildHelpText());
        }
    }

    private String buildHelpText() {
        StringBuilder sb = new StringBuilder();
        sb.append("可用指令：\n");
        sb.append("start gomoku <size>  开始五子棋\n");
        sb.append("start go <size>      开始围棋\n");
        sb.append("restart              重新开始当前游戏\n");
        sb.append("place <row> <col>    落子\n");
        sb.append("pass                 围棋虚着\n");
        sb.append("undo                 悔棋一步\n");
        sb.append("resign               认输\n");
        sb.append("save <file>          保存局面\n");
        sb.append("load <file>          读取局面\n");
        sb.append("show                 显示棋盘\n");
        sb.append("hidehelp/showhelp    隐藏或显示提示\n");
        sb.append("exit                 退出平台");
        return sb.toString();
    }
}
