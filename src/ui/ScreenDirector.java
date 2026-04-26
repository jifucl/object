package ui;

public class ScreenDirector {
    public ConsoleScreen construct(ConsoleScreenBuilder builder) {
        builder.createScreen();
        builder.buildHeader();
        builder.buildBoard();
        builder.buildStatus();
        builder.buildHelp();
        return builder.getResult();
    }
}
