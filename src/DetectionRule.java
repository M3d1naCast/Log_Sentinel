import java.util.List;
/**
 * Regla de detección: revisa los registros del log y devuelve los avisos que encuentre
 */
public interface  DetectionRule {
    List<Alert> evaluate(List<LogRecord> records);
}
