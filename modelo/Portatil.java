package modelo;

public class Portatil extends Material implements Asegurable {
    private double valorComercial;

    public Portatil(String codigo, String nombre, double valorComercial) {
        super(codigo, nombre);
        setValorComercial(valorComercial);
    }

    public void setValorComercial(double valorComercial) {
        if (valorComercial <= 0) {
            throw new IllegalArgumentException("El valor comercial del portátil debe ser mayor que 0.");
        }
        this.valorComercial = valorComercial;
    }

    public double getValorComercial() { return valorComercial; }

    @Override
    public String getTipo() { return "PORTATIL"; }

    @Override
    public int getDiasMaximosPrestamo() { return 3; }

    @Override
    public double calcularSeguro() {
        return valorComercial * 0.02;
    }

    @Override
    public double obtenerSeguro() {
        return calcularSeguro();
    }

    @Override
    public double calcularMultaBase(long diasRetraso, int componentesFaltantes) {
        return diasRetraso > 0 ? diasRetraso * 10000.0 : 0.0;
    }
}