import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class LogParserTest {

    private final LogParser parser = new LogParser();

    @Test
    void lineasCorrectasEIncorrectas() {
        String text = """
                2026-10-19 08:10:00|192.168.1.10|maria|LOGIN_SUCCESS
                esto no es un log
                2026-10-19 08:12:30|192.168.1.11|carlos|LOGIN_FAILED
                2026-10-19 08:13:00|192.168.1.11|carlos
                """;
        ParseResult r = parser.parseText(text);
        assertEquals(2, r.records().size());
        assertEquals(2, r.invalidLines());
    }

    @Test
    void lineasInvalidas() {
        assertNull(parser.parseLine("19/10/2026|1.1.1.1|admin|LOGIN_FAILED"));
        assertNull(parser.parseLine("2026-10-19 08:15:00||admin|LOGIN_FAILED"));
        assertNull(parser.parseLine("2026-10-19 08:15:00|1.1.1.1|admin|LOGIN_FAILED|extra"));
    }

    @Test
    void archivoVacio() {
        assertTrue(parser.parseText("").isEmpty());
    }

    @Test
    void archivoInexistente() {
        assertThrows(Exception.class, () -> parser.parseFile(Path.of("no-existe.txt")));
    }
}
