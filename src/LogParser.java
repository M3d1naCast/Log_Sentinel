import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class LogParser {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Devuelve null si la línea no tiene el formato correcto
    public LogRecord parseLine(String line) {
        if (line == null) {
            return null;
        }
        String[] parts = line.split("\\|", -1);
        if (parts.length != 4) {
            return null;
        }
        for (int i = 0; i < 4; i++) {
            parts[i] = parts[i].trim();
            if (parts[i].isEmpty()) {
                return null;
            }
        }
        try {
            LocalDateTime.parse(parts[0], DATE_FORMAT);
        } catch (Exception e) {
            return null;
        }
        return new LogRecord(parts[0], parts[1], parts[2], parts[3]);
    }

    public ParseResult parseFile(Path path) throws IOException {
        return parseText(new String(Files.readAllBytes(path), StandardCharsets.UTF_8));
    }

    public ParseResult parseText(String text) {
        List<LogRecord> records = new ArrayList<>();
        int invalid = 0;
        for (String line : text.split("\\R")) {
            if (line.trim().isEmpty()) {
                continue;
            }
            LogRecord record = parseLine(line);
            if (record == null) {
                invalid++;
            } else {
                records.add(record);
            }
        }
        return new ParseResult(records, invalid);
    }
}
