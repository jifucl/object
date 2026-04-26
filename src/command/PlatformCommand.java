package command;

public class PlatformCommand {
    private final CommandType type;
    private final String[] args;
    private final String raw;

    public PlatformCommand(CommandType type, String[] args, String raw) {
        this.type = type;
        this.args = args;
        this.raw = raw;
    }

    public CommandType getType() {
        return type;
    }

    public String[] getArgs() {
        return args;
    }

    public String getRaw() {
        return raw;
    }
}
