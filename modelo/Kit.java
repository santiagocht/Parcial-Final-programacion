package modelo;

import excepciones.DevolucionInvalidaException;

public class Kit extends Material implements Asegurable {
    private int cantidadComponentes;

    public Kit(String codigo, String nombre, int cantidadComponentes) {
        super(codigo, nombre);
        setCantidadComponentes(cantidadComponentes);
    }

    public void setCantidadComponentes(int cantidadComponentes) {
        if (cantidadComponentes < 1 || cantidadComponentes > 50) {
            throw new IllegalArgumentException("Un kit debe tener entre 1 y 50 componentes.");
        }
        this.cantidadComponentes = cantidadComponentes;
    }

    public int getCantidadComponentes() { return cantidadComponentes; }

    @Override
    public String getTipo() { return "KIT"; }

    @Override
    public int getDiasMaximosPrestamo() { return 7; }

    @Override
    public double calcularSeguro() {
        return 2000.0;
    }

    @Override
    public double obtenerSeguro() {
        return calcularSeguro();
    }

    @Override
    public void validarComponentesFaltantes(int faltantes) throws DevolucionInvalidaException {
        if (faltantes < 0 || faltantes > cantidadComponentes) {
            throw new DevolucionInvalidaException(
                "Componentes faltantes inválidos (" + faltantes + "). El kit tiene " + cantidadComponentes + "."
            );
        }
    }

    @Override
    public double calcularMultaBase(long diasRetraso, int componentesFaltantes) {
        double multaDias = diasRetraso > 0 ? diasRetraso * 3000.0 : 0.0;
        double multaComponentes = componentesFaltantes * 5000.0;
        return multaDias + multaComponentes;
    }
}