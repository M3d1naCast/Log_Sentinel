import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class BruteForceRuleTest {

    private final BruteForceRule rule = new BruteForceRule();

    // Añade n registros iguales a la lista
    private void add(List<LogRecord> list, int n, String ip, String user, String event) {
        for (int i = 0; i < n; i++) {
            list.add(new LogRecord(String.format("2026-10-19 08:15:%02d", i), ip, user, event));
        }
    }

    @Test
    void sinRegistrosNoHayAvisos() {
        assertTrue(rule.evaluate(List.of()).isEmpty());
    }

    @Test
    void cuatroFallosNoLlegaAlUmbral() {
        List<LogRecord> log = new ArrayList<>();
        add(log, 4, "10.0.0.5", "maria", "LOGIN_FAILED");
        assertTrue(rule.evaluate(log).isEmpty());
    }

    @Test
    void cincoFallosDanAviso() {
        List<LogRecord> log = new ArrayList<>();
        add(log, 5, "10.0.0.5", "maria", "LOGIN_FAILED");

        List<Alert> alerts = rule.evaluate(log);
        assertEquals(1, alerts.size());
        assertEquals(AlertType.POSIBLE_FUERZA_BRUTA, alerts.get(0).type());
        assertTrue(alerts.get(0).message().contains("10.0.0.5"));
        assertTrue(alerts.get(0).message().contains("5 intentos"));
    }

    @Test
    void losFallosDeIpsDistintasNoSeSuman() {
        List<LogRecord> log = new ArrayList<>();
        add(log, 3, "10.0.0.5", "maria", "LOGIN_FAILED");
        add(log, 3, "10.0.0.6", "maria", "LOGIN_FAILED");
        assertTrue(rule.evaluate(log).isEmpty());
    }

    @Test
    void losLoginCorrectosNoCuentan() {
        List<LogRecord> log = new ArrayList<>();
        add(log, 4, "10.0.0.5", "maria", "LOGIN_FAILED");
        add(log, 3, "10.0.0.5", "maria", "LOGIN_SUCCESS");
        assertTrue(rule.evaluate(log).isEmpty());
    }

    @Test
    void unAvisoPorCadaIpSospechosa() {
        List<LogRecord> log = new ArrayList<>();
        add(log, 5, "10.0.0.5", "maria", "LOGIN_FAILED");
        add(log, 6, "10.0.0.9", "carlos", "LOGIN_FAILED");
        assertEquals(2, rule.evaluate(log).size());
    }

    @Test
    void umbralPersonalizado() {
        List<LogRecord> log = new ArrayList<>();
        add(log, 2, "10.0.0.5", "maria", "LOGIN_FAILED");
        assertEquals(1, new BruteForceRule(2).evaluate(log).size());
    }

    @Test
    void umbralInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new BruteForceRule(0));
    }
}
