
/**
 * Avisa cuando se genera un patron sospechoso, guarda ese aviso y el texto que se muestra al usuario
 * Compartible con Java 8
 */

public class Alert{
    private final AlertType type;
    private final String message;

    public Alert(AlertType type, String message){
        this.type = type;
        this.message = message;
    }

    public AlertType type(){
        return type;
    }

    public String message(){
        return message;
    }

    @Override
    public String toString() {
        return message;
    }
}
