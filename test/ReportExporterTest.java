import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReportExporterTest {

    @Test
    void creaElArchivo(@TempDir Path dir) throws Exception {
        String log = "2026-10-19 08:15:00|10.0.0.5|maria|LOGIN_FAILED\n";
        AnalysisResult result = new LogAnalyzer().analyze(new LogParser().parseText(log));
        Path out = dir.resolve("resumen.txt");

        new ReportExporter().export(result, "prueba.txt", out);

        String content = Files.readString(out);
        assertTrue(content.contains("Registros válidos: 1"));
        assertTrue(content.contains("Inicios de sesión fallidos: 1"));
    }
}
