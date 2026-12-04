import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class LogAnalyzerTest {

    // Genera n intentos fallidos desde una IP con un usuario
    private AnalysisResult fails(int n, String ip, String user) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append("2026-10-19 08:15:0").append(i).append("|").append(ip).append("|").append(user)
                    .append("|LOGIN_FAILED\n");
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
        assertEquals(AlertType.POSIBLE_FUERZA_BRUTA, r.alerts().get(0).type());
    }

    @Test
    void cuentaImportante() {
        AnalysisResult r = fails(3, "10.0.0.9", "root");
        assertEquals(AlertType.CUENTA_IMPORTANTE, r.alerts().get(0).type());
    }
}
