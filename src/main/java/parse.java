import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Reads commands sent as RESP arrays of bulk strings. */
public class RespParser {
    private final InputStream in;

    public RespParser(InputStream in) {
        this.in = in;
    }

    /** Returns the next command, or null if the client disconnected. */
    public List<String> readCommand() throws IOException {
        int first = in.read();
        if (first == -1) return null;
        if (first != '*') throw new IOException("Expected '*'");

        int count = Integer.parseInt(readLine());
        List<String> args = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            args.add(readBulkString());
        }
        return args;
    }

    private String readBulkString() throws IOException {
        if (in.read() != '$') throw new IOException("Expected '$'");

        int length = Integer.parseInt(readLine());
        byte[] data = in.readNBytes(length);
        if (data.length != length) throw new EOFException();
        readLine(); // consume the trailing \r\n
        return new String(data, StandardCharsets.UTF_8);
    }

    private String readLine() throws IOException {
        StringBuilder line = new StringBuilder();
        int b;
        while ((b = in.read()) != '\r') {
            if (b == -1) throw new EOFException();
            line.append((char) b);
        }
        if (in.read() != '\n') throw new IOException("Expected '\\n'");
        return line.toString();
    }
}