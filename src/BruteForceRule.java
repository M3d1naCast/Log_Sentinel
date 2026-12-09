import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Avisa cuando una misma IP acumula muchos LOGIN_FAILED
public class BruteForceRule implements DetectionRule {

    public static final int DEFAULT_THRESHOLD = 5;

    private final int threshold;

    public BruteForceRule() {
        this(DEFAULT_THRESHOLD);
    }

    public BruteForceRule(int threshold) {
        if (threshold < 1) {
            throw new IllegalArgumentException("El umbral debe ser al menos 1");
        }
        this.threshold = threshold;
    }

    @Override
    public String name() {
        return "Fuerza bruta (" + threshold + "+ fallos por IP)";
    }

    @Override
    public List<Alert> evaluate(List<LogRecord> records) {
        // TreeMap para que los avisos salgan ordenados por IP
        Map<String, Integer> failedByIp = new TreeMap<>();
        for (LogRecord r : records) {
            if (r.isFailedLogin()) {
                failedByIp.merge(r.ip(), 1, Integer::sum);
            }
        }

        List<Alert> alerts = new ArrayList<>();
        for (Map.Entry<String, Integer> e : failedByIp.entrySet()) {
            if (e.getValue() >= threshold) {
                alerts.add(new Alert(AlertType.POSIBLE_FUERZA_BRUTA,
                        "Posible fuerza bruta desde la IP " + e.getKey()
                                + " (" + e.getValue() + " intentos fallidos)"));
            }
        }
        return alerts;
    }
}
