import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Regla de posible fuerza bruta: avisa cuando una misma IP acumula 5 o más inicios de sesión fallidos.
 * Clases creadas con IA    
 */
public class BruteForceIpRule implements DetectionRule {

    private static final int THRESHOLD = 5;  //Limite   

    @Override
    public List<Alert> evaluate(List<LogRecord> records) {

        // 1. Contar los fallos de cada IP
        Map<String, Integer> failedByIp = new TreeMap<>();
        for (LogRecord r : records) {
            if (r.isFailedLogin()) {
                failedByIp.put(r.ip(), failedByIp.getOrDefault(r.ip(), 0) + 1);
            }
        }

        // 2. Crear un aviso por cada IP que llegue al umbral  
        List<Alert> alerts = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : failedByIp.entrySet()) {
            String ip = entry.getKey();
            int count = entry.getValue();
            if (count >= THRESHOLD) {
                alerts.add(new Alert(AlertType.POSIBLE_FUERZA_BRUTA,
                        "Posible fuerza bruta desde la IP " + ip + " (" + count + " intentos fallidos)"));
            }
        }
        return alerts;
    }
}