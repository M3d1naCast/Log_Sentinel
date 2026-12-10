import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class LogAnalyzerTest {

    // Genera n intentos fallidos desde una IP con un usuario
    private AnalysisResult fails(int n, String ip, String user) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(String.format("2026-10-19 08:15:%02d|%s|%s|LOGIN_FAILED%n", i, ip, user));
        }
        return new LogAnalyzer().analyze(new LogParser().parseText(sb.toString()));
    }

    @Test
    void umbralNoAlcanzado() {
        AnalysisResult r = fails(4, "10.0.0.5", "maria");
        assertEquals(4, r.failedLogins());
        assertTrue(r.alerts().isEmpty());
    }

    @Test
    void posibleFuerzaBruta() {
        AnalysisResult r = fails(5, "10.0.0.5", "maria");
        assertEquals(1, r.alerts().size());
        assertEquals(AlertType.POSIBLE_FUERZA_BRUTA, r.alerts().get(0).type());
    }

    @Test
    void cuentaImportante() {
        AnalysisResult r = fails(3, "10.0.0.9", "root");
        assertEquals(1, r.alerts().size());
        assertEquals(AlertType.CUENTA_IMPORTANTE, r.alerts().get(0).type());
    }

    @Test
    void ambasReglasALaVez() {
        // 5 fallos con admin desde la misma IP disparan las dos reglas
        AnalysisResult r = fails(5, "10.0.0.1", "admin");
        assertEquals(2, r.alerts().size());
        assertEquals(AlertType.POSIBLE_FUERZA_BRUTA, r.alerts().get(0).type());
        assertEquals(AlertType.CUENTA_IMPORTANTE, r.alerts().get(1).type());
    }

    @Test
    void usaLasReglasQueSeLePasan() {
        // Sin reglas no hay avisos, pero los fallos se siguen contando
        LogAnalyzer sinReglas = new LogAnalyzer(List.of());
        String log = String.format("2026-10-19 08:15:00|10.0.0.5|maria|LOGIN_FAILED%n").repeat(6);
        AnalysisResult r = sinReglas.analyze(new LogParser().parseText(log));
        assertEquals(6, r.failedLogins());
        assertTrue(r.alerts().isEmpty());
    }

    @Test
    void archivoDeEjemploCompleto() throws Exception {
        ParseResult parsed = new LogParser().parseFile(Path.of("samples/07_completo.txt"));
        AnalysisResult r = new LogAnalyzer().analyze(parsed);
        assertEquals(8, r.validRecords());
        assertEquals(1, r.invalidRecords());
        assertEquals(6, r.failedLogins());
        assertEquals(1, r.alerts().size());
        assertTrue(r.alerts().get(0).message().contains("192.168.1.20"));
    }
}
