import java.util.ArrayList;
import java.util.List;

// Avisa cuando hay varios LOGIN_FAILED contra cuentas importantes (admin, root)
public class PrivilegedAccountRule implements DetectionRule {

    public static final int DEFAULT_THRESHOLD = 3;
    public static final List<String> DEFAULT_ACCOUNTS = List.of("admin", "root");

    private final int threshold;
    private final List<String> accounts;

    public PrivilegedAccountRule() {
        this(DEFAULT_THRESHOLD, DEFAULT_ACCOUNTS);
    }

    public PrivilegedAccountRule(int threshold, List<String> accounts) {
        if (threshold < 1) {
            throw new IllegalArgumentException("El umbral debe ser al menos 1");
        }
        this.threshold = threshold;
        // Se guardan en minúsculas para comparar sin distinguir mayúsculas
        this.accounts = new ArrayList<>();
        for (String a : accounts) {
            this.accounts.add(a.toLowerCase());
        }
    }

    @Override
    public String name() {
        return "Cuenta importante (" + threshold + "+ fallos en " + accounts + ")";
    }

    @Override
    public List<Alert> evaluate(List<LogRecord> records) {
        List<Alert> alerts = new ArrayList<>();
        for (String account : accounts) {
            int count = 0;
            for (LogRecord r : records) {
                if (r.isFailedLogin() && r.user().equalsIgnoreCase(account)) {
                    count++;
                }
            }
            if (count >= threshold) {
                alerts.add(new Alert(AlertType.CUENTA_IMPORTANTE,
                        "Intentos de acceso a la cuenta '" + account + "' (" + count + " intentos fallidos)"));
            }
        }
        return alerts;
    }
}
