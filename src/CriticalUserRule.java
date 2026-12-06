import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Regla de cuenta importante: avisa cuando una cuenta con privilegios (admin o root) acumula 3 o más inicios de sesión fallidos. Cada cuenta se cuenta por separado.
 */
public class CriticalUserRule implements DetectionRule {
/** Número mínimo de fallos en una misma cuenta para generar el aviso. */
    private static final int THRESHOLD = 3; 
/** Cuentas con privilegios que se vigilan. */
    private static final List<String> CRITICAL_USERS = Arrays.asList("admin", "root");


 /**
     * Cuenta los inicios de sesión fallidos de cada cuenta importantey genera un aviso por cada una que llegue al umbral.
     *
     * @param records registros válidos leídos del archivo
     * @return lista de avisos de tipo CUENTA_IMPORTANTE (vacía si no hay ninguno)
*/
    @Override
    public List<Alert> evaluate(List<LogRecord> records) {
        List<Alert> alerts = new ArrayList<>();

        for (String user : CRITICAL_USERS) {
            // Contar los fallos de esta cuenta
            int count = 0;
            for (LogRecord r : records) {
                if (r.isFailedLogin() && r.user().equalsIgnoreCase(user)) {
                    count++;
                }
            }
            // Aviso si llega al umbral
            if (count >= THRESHOLD) {
                alerts.add(new Alert(AlertType.CUENTA_IMPORTANTE,
                        "Intentos de acceso a la cuenta '" + user + "' (" + count + " intentos fallidos)"));
            }
        }
        return alerts;
    }
}