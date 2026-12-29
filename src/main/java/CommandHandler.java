import java.nio.charset.StandardCharsets;
import java.util.List;

/** Turns a parsed command into a RESP-encoded reply. */
public class CommandHandler {

    public String handle(List<String> args) {
        if (args.isEmpty()) return error("empty command");

        // Command names are case-insensitive
        return switch (args.get(0).toUpperCase()) {
            case "PING" -> "+PONG\r\n";
            case "ECHO" -> args.size() == 2
                    ? bulkString(args.get(1))
                    : error("wrong number of arguments for 'echo' command");
            default -> error("unknown command '" + args.get(0) + "'");
        };
    }

    private String bulkString(String value) {
        // The length is in bytes, not characters
        int length = value.getBytes(StandardCharsets.UTF_8).length;
        return "$" + length + "\r\n" + value + "\r\n";
    }

    private String error(String message) {
        return "-ERR " + message + "\r\n";
    }
}