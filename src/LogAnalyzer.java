import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Analiza los registros leídos del archivo: cuenta los inicios de sesión fallidos y aplica todas las reglas de detección para obtener los avisos.
 */
public class LogAnalyzer {

    /** Reglas que se aplican en cada análisis. */
    private final List<DetectionRule> rules = Arrays.asList(new BruteForceIpRule(),new CriticalUserRule());

    /**
     * Analiza el resultado de la lectura del archivo.
     * @param parsed registros válidos y número de líneas inválidas
     * @return contadores del análisis y lista de avisos encontrados
     */
    public AnalysisResult analyze(ParseResult parsed) {
        // Contar los inicios de sesión fallidos (para el resumen)
        int failed = 0;
        for (LogRecord r : parsed.records()) {
            if (r.isFailedLogin()) {
                failed++;
            }
        }

        // Aplicar cada regla y juntar todos sus avisos
        List<Alert> alerts = new ArrayList<>();
        for (DetectionRule rule : rules) {
            alerts.addAll(rule.evaluate(parsed.records()));
        }

        return new AnalysisResult(parsed.records().size(), parsed.invalidLines(), failed, alerts);
    }
}
