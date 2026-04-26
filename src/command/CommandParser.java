package command;

public class CommandParser {
    public PlatformCommand parse(String line) {
        String trimmed = line == null ? "" : line.trim();
        if (trimmed.isEmpty()) {
            return new PlatformCommand(CommandType.INVALID, new String[0], trimmed);
        }

        String[] parts = trimmed.split("\\s+");
        String head = parts[0].toLowerCase();

        switch (head) {
            case "start":
                return new PlatformCommand(CommandType.START, parts, trimmed);
            case "restart":
                return new PlatformCommand(CommandType.RESTART, parts, trimmed);
            case "place":
                return new PlatformCommand(CommandType.PLACE, parts, trimmed);
            case "pass":
                return new PlatformCommand(CommandType.PASS, parts, trimmed);
            case "undo":
                return new PlatformCommand(CommandType.UNDO, parts, trimmed);
            case "resign":
                return new PlatformCommand(CommandType.RESIGN, parts, trimmed);
            case "save":
                return new PlatformCommand(CommandType.SAVE, parts, trimmed);
            case "load":
                return new PlatformCommand(CommandType.LOAD, parts, trimmed);
            case "show":
                return new PlatformCommand(CommandType.SHOW, parts, trimmed);
            case "hidehelp":
                return new PlatformCommand(CommandType.HIDE_HELP, parts, trimmed);
            case "showhelp":
                return new PlatformCommand(CommandType.SHOW_HELP, parts, trimmed);
            case "exit":
                return new PlatformCommand(CommandType.EXIT, parts, trimmed);
            default:
                return new PlatformCommand(CommandType.INVALID, parts, trimmed);
        }
    }
}
