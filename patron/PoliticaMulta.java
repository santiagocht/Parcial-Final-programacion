package patron;

public interface PoliticaMulta {
    double calcularMultaFinal(double multaBase);
    String getCodigo(); // "NORMAL", "DOCENTE", "EXAMENES"
    String getNombreVisible();
}