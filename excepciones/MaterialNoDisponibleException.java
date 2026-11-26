package excepciones;

public class MaterialNoDisponibleException extends Exception {
    public MaterialNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}