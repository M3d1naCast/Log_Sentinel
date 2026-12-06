import java.util.List;

/**
 * Resultado del analisis de los registros: numero de registros validos, invalidos, inicios de sesión fallidos y lista de avisos encontrados
 * Adaptado a Java 8
 */

public class AnalysisResult {

    private final int validRecords;
    private final int invalidRecords;
    private final int failedLogins;
    private final List<Alert> alerts;

    public AnalysisResult(int validRecords, int invalidRecords, int failedLogins, List<Alert> alerts){
        this.validRecords = validRecords;
        this.invalidRecords = invalidRecords;
        this.failedLogins = failedLogins;
        this.alerts = alerts;
    }

    public int validRecords(){
        return validRecords;
    }
    public int invalidRecords(){
        return invalidRecords;
    }
    public int failedLogins(){
        return failedLogins;
    }
    public List<Alert> alerts(){
        return alerts;
    }
}
