import java.util.List;

public record AnalysisResult(int validRecords, int invalidRecords, int failedLogins, List<Alert> alerts) {
}
