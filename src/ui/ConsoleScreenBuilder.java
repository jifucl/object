package ui;

public abstract class ConsoleScreenBuilder {
    protected ConsoleScreen screen;

    public void createScreen() {
        screen = new ConsoleScreen();
    }

    public abstract void buildHeader();

    public abstract void buildBoard();

    public abstract void buildStatus();

    public abstract void buildHelp();

    public ConsoleScreen getResult() {
        return screen;
    }
}
