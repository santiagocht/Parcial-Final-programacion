package modelo;

import excepciones.DevolucionInvalidaException;

public abstract class Material {
    protected String codigo;
    protected String nombre;

    public Material(String codigo, String nombre) {
        setCodigo(codigo);
        setNombre(nombre);
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código del material es obligatorio.");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del material es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }

    public abstract String getTipo();
    public abstract int getDiasMaximosPrestamo();
    public abstract double calcularMultaBase(long diasRetraso, int componentesFaltantes);

    // Métodos polimórficos para evitar instanceof
    public double obtenerSeguro() {
        return 0.0; // Por defecto no es asegurable (Libro)
    }

    public void validarComponentesFaltantes(int faltantes) throws DevolucionInvalidaException {
        if (faltantes != 0) {
            throw new DevolucionInvalidaException("Este tipo de material no maneja componentes faltantes.");
        }
    }
}