import java.util.List;

public record ParseResult(List<LogRecord> records, int invalidLines) {

    public boolean isEmpty() {
        return records.isEmpty() && invalidLines == 0;
    }
}
