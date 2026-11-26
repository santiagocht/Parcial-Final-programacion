package modelo;

public class Libro extends Material {
    public Libro(String codigo, String nombre) {
        super(codigo, nombre);
    }

    @Override
    public String getTipo() { return "LIBRO"; }

    @Override
    public int getDiasMaximosPrestamo() { return 15; }

    @Override
    public double calcularMultaBase(long diasRetraso, int componentesFaltantes) {
        return diasRetraso > 0 ? diasRetraso * 1000.0 : 0.0;
    }
}