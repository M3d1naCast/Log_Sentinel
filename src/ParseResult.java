import java.util.List;

/**
 * Es el resultado de leer un archivo log: lista de registros validos, y numero de lineas que no tenian formato correcto
 * Adaptado a Java 8
 */

public class ParseResult {
    private final List<LogRecord> records;
    private final int invalidLines;
    
    public ParseResult(List<LogRecord> records, int invalidLines) {
        this.records = records;
        this.invalidLines = invalidLines;
    }

    public List<LogRecord> records(){
        return records;
    }

    public int invalidLines(){
        return invalidLines;
    }

    public boolean isEmpty(){
        return records.isEmpty() && invalidLines == 0;
    }
}
