package patron;

public class MultaDocente implements PoliticaMulta {
    @Override
    public double calcularMultaFinal(double multaBase) {
        return multaBase * 0.50;
    }

    @Override
    public String getCodigo() { return "DOCENTE"; }

    @Override
    public String getNombreVisible() { return "Docente (50%)"; }
}