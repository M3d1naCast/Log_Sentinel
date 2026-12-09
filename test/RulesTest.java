import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de las reglas de detección por separado.
 */
class RulesTest {

    // Crea un registro de inicio de sesión fallido
    private LogRecord fallo(String ip, String user) {
        return new LogRecord("2026-10-19 08:15:00", ip, user, "LOGIN_FAILED");
    }

    @Test
    void fuerzaBrutaConCincoFallos() {
        List<LogRecord> records = Arrays.asList(
                fallo("1.1.1.1", "ana"), fallo("1.1.1.1", "ana"), fallo("1.1.1.1", "ana"),
                fallo("1.1.1.1", "ana"), fallo("1.1.1.1", "ana"));
        List<Alert> alerts = new BruteForceIpRule().evaluate(records);
        assertEquals(1, alerts.size());
        assertEquals(AlertType.POSIBLE_FUERZA_BRUTA, alerts.get(0).type());
    }

    @Test
    void fuerzaBrutaConCuatroFallosNoAvisa() {
        List<LogRecord> records = Arrays.asList(
                fallo("1.1.1.1", "ana"), fallo("1.1.1.1", "ana"),
                fallo("1.1.1.1", "ana"), fallo("1.1.1.1", "ana"));
        assertTrue(new BruteForceIpRule().evaluate(records).isEmpty());
    }

    @Test
    void cuentaImportanteConTresFallosDeAdmin() {
        List<LogRecord> records = Arrays.asList(
                fallo("1.1.1.1", "admin"), fallo("2.2.2.2", "ADMIN"), fallo("3.3.3.3", "admin"));
        List<Alert> alerts = new CriticalUserRule().evaluate(records);
        assertEquals(1, alerts.size());
        assertEquals(AlertType.CUENTA_IMPORTANTE, alerts.get(0).type());
    }

    @Test
    void adminYRootSeCuentanPorSeparado() {
        List<LogRecord> records = Arrays.asList(
                fallo("1.1.1.1", "admin"), fallo("1.1.1.1", "admin"), fallo("1.1.1.1", "root"));
        assertTrue(new CriticalUserRule().evaluate(records).isEmpty());
    }
}