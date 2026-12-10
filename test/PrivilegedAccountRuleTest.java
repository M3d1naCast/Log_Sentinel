import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PrivilegedAccountRuleTest {

    private final PrivilegedAccountRule rule = new PrivilegedAccountRule();

    // Añade n registros iguales a la lista
    private void add(List<LogRecord> list, int n, String ip, String user, String event) {
        for (int i = 0; i < n; i++) {
            list.add(new LogRecord(String.format("2026-10-19 10:00:%02d", i), ip, user, event));
        }
    }

    @Test
    void dosFallosConAdminNoLlegaAlUmbral() {
        List<LogRecord> log = new ArrayList<>();
        add(log, 2, "10.0.0.1", "admin", "LOGIN_FAILED");
        assertTrue(rule.evaluate(log).isEmpty());
    }

    @Test
    void tresFallosConAdminDanAviso() {
        List<LogRecord> log = new ArrayList<>();
        add(log, 3, "10.0.0.1", "admin", "LOGIN_FAILED");

        List<Alert> alerts = rule.evaluate(log);
        assertEquals(1, alerts.size());
        assertEquals(AlertType.CUENTA_IMPORTANTE, alerts.get(0).type());
        assertTrue(alerts.get(0).message().contains("'admin'"));
    }

    @Test
    void cuentaFallosDesdeIpsDistintas() {
        // Lo importante es la cuenta, no la IP
        List<LogRecord> log = new ArrayList<>();
        add(log, 1, "10.0.0.1", "root", "LOGIN_FAILED");
        add(log, 1, "10.0.0.2", "root", "LOGIN_FAILED");
        add(log, 1, "10.0.0.3", "root", "LOGIN_FAILED");
        assertEquals(1, rule.evaluate(log).size());
    }

    @Test
    void noDistingueMayusculas() {
        List<LogRecord> log = new ArrayList<>();
        add(log, 2, "10.0.0.1", "ADMIN", "LOGIN_FAILED");
        add(log, 1, "10.0.0.1", "Admin", "LOGIN_FAILED");
        assertEquals(1, rule.evaluate(log).size());
    }

    @Test
    void adminYRootSeCuentanPorSeparado() {
        List<LogRecord> log = new ArrayList<>();
        add(log, 2, "10.0.0.1", "admin", "LOGIN_FAILED");
        add(log, 2, "10.0.0.1", "root", "LOGIN_FAILED");
        assertTrue(rule.evaluate(log).isEmpty());
    }

    @Test
    void ignoraOtrosUsuariosYLoginCorrectos() {
        List<LogRecord> log = new ArrayList<>();
        add(log, 5, "10.0.0.1", "maria", "LOGIN_FAILED");
        add(log, 5, "10.0.0.1", "admin", "LOGIN_SUCCESS");
        assertTrue(rule.evaluate(log).isEmpty());
    }

    @Test
    void cuentasPersonalizadas() {
        List<LogRecord> log = new ArrayList<>();
        add(log, 2, "10.0.0.1", "postgres", "LOGIN_FAILED");
        PrivilegedAccountRule custom = new PrivilegedAccountRule(2, List.of("postgres"));
        assertEquals(1, custom.evaluate(log).size());
    }
}
