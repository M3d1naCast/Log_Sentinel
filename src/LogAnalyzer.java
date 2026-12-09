import java.util.ArrayList;
import java.util.List;

public class LogAnalyzer {

    private final List<DetectionRule> rules;

    // Reglas por defecto: fuerza bruta (5 por IP) y cuenta importante (3 en admin/root)
    public LogAnalyzer() {
        this(List.of(new BruteForceRule(), new PrivilegedAccountRule()));
    }

    public LogAnalyzer(List<DetectionRule> rules) {
        this.rules = List.copyOf(rules);
    }

    public List<DetectionRule> rules() {
        return rules;
    }

    public AnalysisResult analyze(ParseResult parsed) {
        int failed = 0;
        for (LogRecord r : parsed.records()) {
            if (r.isFailedLogin()) {
                failed++;
            }
        }

        // Cada regla añade sus avisos en el orden en que se registró
        List<Alert> alerts = new ArrayList<>();
        for (DetectionRule rule : rules) {
            alerts.addAll(rule.evaluate(parsed.records()));
        }

        return new AnalysisResult(parsed.records().size(), parsed.invalidLines(), failed, alerts);
    }
}
