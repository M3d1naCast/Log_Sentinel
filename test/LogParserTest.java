import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.jupiter.api.Test;

class LogParserTest {

    private final LogParser parser = new LogParser();

    @Test
    void lineasCorrectasEIncorrectas() {
        String text =
        "2026-10-19 08:10:00|192.168.1.10|maria|LOGIN_SUCCESS\n" +
        "esto no es un log\n" +
        "2026-10-19 08:12:30|192.168.1.11|carlos|LOGIN_FAILED\n" +
        "2026-10-19 08:13:00|192.168.1.11|carlos\n";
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
        assertThrows(Exception.class, () -> parser.parseFile(Paths.get("no-existe.txt")));
    }
}
