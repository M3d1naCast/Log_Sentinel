import java.util.List;

// Regla que revisa los registros del log y devuelve los avisos que encuentra.
// Para añadir una regla nueva basta con crear una clase que implemente esta interfaz
// y pasarla a LogAnalyzer.
public interface DetectionRule {

    // Nombre corto de la regla (para mostrarla o depurar)
    String name();

    // Devuelve una lista vacía si no hay nada sospechoso, nunca null
    List<Alert> evaluate(List<LogRecord> records);
}
