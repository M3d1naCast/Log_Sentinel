// Una línea válida del log: fecha|ip|usuario|evento
public record LogRecord(String date, String ip, String user, String event) {

    public boolean isFailedLogin() {
        return event.equals("LOGIN_FAILED");
    }
}
