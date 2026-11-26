package excepciones;

public class DevolucionInvalidaException extends Exception {
    public DevolucionInvalidaException(String mensaje) {
        super(mensaje);
    }
}