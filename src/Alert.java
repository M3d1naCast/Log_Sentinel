public record Alert(AlertType type, String message) {

    @Override
    public String toString() {
        return message;
    }
}
