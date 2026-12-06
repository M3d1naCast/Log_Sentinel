
/**
 * Representa una linea valida del log
 * Formato es : fecha|ip|usuario|evento por Ejemplo: 2026-10-19 09:10:00 | 192.168.192.123 | admin | LOGIN_FAILED
 * Adapatado para Java 8
 */

public class LogRecord {

    private final String date;
    private final String ip;
    private final String user;
    private final String event;


    //Constructor  
    public LogRecord(String date, String ip, String user, String event) {
        this.date = date;
        this.ip = ip;
        this.user = user;
        this.event = event;
    }

    public String date(){
        return date; 
    }
    public String ip(){
        return ip; 
    }
    public String user(){
        return user; 
    }
    public String event(){
        return event;
    }
    public boolean isFailedLogin(){
        return "LOGIN_FAILED".equals(event);
    }
}