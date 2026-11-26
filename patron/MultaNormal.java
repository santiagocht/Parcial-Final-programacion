package patron;

public class MultaNormal implements PoliticaMulta {
    @Override
    public double calcularMultaFinal(double multaBase) {
        return multaBase;
    }

    @Override
    public String getCodigo() { return "NORMAL"; }

    @Override
    public String getNombreVisible() { return "Normal"; }
}