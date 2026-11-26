package patron;

public class MultaSemanaExamenes implements PoliticaMulta {
    @Override
    public double calcularMultaFinal(double multaBase) {
        return Math.min(multaBase * 2.0, 100000.0);
    }

    @Override
    public String getCodigo() { return "EXAMENES"; }

    @Override
    public String getNombreVisible() { return "Semana de exámenes (2x, máx $100.000)"; }
}