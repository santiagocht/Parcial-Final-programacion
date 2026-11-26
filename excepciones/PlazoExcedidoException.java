package excepciones;

public class PlazoExcedidoException extends Exception {
    public PlazoExcedidoException(String mensaje) {
        super(mensaje);
    }
}