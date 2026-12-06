import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ReportExporter {

    // El mismo texto se muestra en la ventana y se guarda en el .txt
    public String buildReport(AnalysisResult result, String fileName) {
        StringBuilder sb = new StringBuilder();
        sb.append("Archivo: ").append(fileName).append("\n\n");
        sb.append("Registros válidos: ").append(result.validRecords()).append("\n");
        sb.append("Registros inválidos: ").append(result.invalidRecords()).append("\n");
        sb.append("Inicios de sesión fallidos: ").append(result.failedLogins()).append("\n\n");
        sb.append("Avisos:\n");
        if (result.alerts().isEmpty()) {
            sb.append("- Ninguno\n");
        }
        for (Alert alert : result.alerts()) {
            sb.append("- ").append(alert).append("\n");
        }
        sb.append("\nLos avisos son orientativos: no confirman que exista un ataque.\n");
        return sb.toString();
    }

    public void export(AnalysisResult result, String fileName, Path destination) throws IOException {
        String content = "LOG SENTINEL - Resumen\n\n" + buildReport(result, fileName);
        Files.write(destination, content.getBytes(StandardCharsets.UTF_8));
    }
}
