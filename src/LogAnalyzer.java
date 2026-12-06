import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class LogAnalyzer {

    public AnalysisResult analyze(ParseResult parsed) {
        Map<String, Integer> failedByIp = new TreeMap<>();
        Map<String, Integer> failedByUser = new TreeMap<>();
        int failed = 0;

        for (LogRecord r : parsed.records()) {
            if (r.isFailedLogin()) {
                failed++;
                failedByIp.merge(r.ip(), 1, Integer::sum);
                failedByUser.merge(r.user().toLowerCase(), 1, Integer::sum);
            }
        }

        List<Alert> alerts = new ArrayList<>();
        // 5 o más fallos desde la misma IP
        failedByIp.forEach((ip, count) -> {
            if (count >= 5) {
                alerts.add(new Alert(AlertType.POSIBLE_FUERZA_BRUTA,
                        "Posible fuerza bruta desde la IP " + ip + " (" + count + " intentos fallidos)"));
            }
        });
        // 3 o más fallos con admin o root
        for (String user : Arrays.asList("admin", "root")) {
            int count = failedByUser.getOrDefault(user, 0);
            if (count >= 3) {
                alerts.add(new Alert(AlertType.CUENTA_IMPORTANTE,
                        "Intentos de acceso a la cuenta '" + user + "' (" + count + " intentos fallidos)"));
            }
        }

        return new AnalysisResult(parsed.records().size(), parsed.invalidLines(), failed, alerts);
    }
}
