package modelo;

import excepciones.DevolucionInvalidaException;
import excepciones.PlazoExcedidoException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import patron.MultaNormal;
import patron.PoliticaMulta;

public class Prestamo {
    private int id;
    private Material material;
    private String documentoSolicitante;
    private LocalDate fechaPrestamo;
    private LocalDate fechaLimite;
    private LocalDate fechaDevolucion;
    private int componentesFaltantes;
    private PoliticaMulta politicaMulta;

    public Prestamo(int id, Material material, String documentoSolicitante,
                    LocalDate fechaPrestamo, LocalDate fechaLimite,
                    LocalDate fechaDevolucion, int componentesFaltantes,
                    PoliticaMulta politicaMulta)
            throws PlazoExcedidoException, DevolucionInvalidaException {
        this.id = id;
        this.material = material;
        setDocumentoSolicitante(documentoSolicitante);
        setFechasPrestamoYLimite(fechaPrestamo, fechaLimite);
        this.politicaMulta = (politicaMulta != null) ? politicaMulta : new MultaNormal();
        if (fechaDevolucion != null) {
            registrarDevolucion(fechaDevolucion, componentesFaltantes);
        } else {
            this.fechaDevolucion = null;
            this.componentesFaltantes = 0;
        }
    }

    public void setDocumentoSolicitante(String documentoSolicitante) {
        if (documentoSolicitante == null || documentoSolicitante.trim().isEmpty()) {
            throw new IllegalArgumentException("El documento del solicitante es obligatorio.");
        }
        this.documentoSolicitante = documentoSolicitante.trim();
    }

    public void setFechasPrestamoYLimite(LocalDate fechaPrestamo, LocalDate fechaLimite)
            throws PlazoExcedidoException {
        if (fechaPrestamo == null || fechaLimite == null) {
            throw new IllegalArgumentException("Las fechas de prestamo y limite son obligatorias.");
        }
        if (fechaLimite.isBefore(fechaPrestamo)) {
            throw new PlazoExcedidoException("La fecha limite no puede ser anterior a la fecha de prestamo.");
        }
        long diasSolicitados = ChronoUnit.DAYS.between(fechaPrestamo, fechaLimite);
        if (diasSolicitados > material.getDiasMaximosPrestamo()) {
            throw new PlazoExcedidoException(
                "Plazo excedido para " + material.getTipo() + ". Maximo permitido: "
                + material.getDiasMaximosPrestamo() + " dias (solicitados: " + diasSolicitados + ")."
            );
        }
        this.fechaPrestamo = fechaPrestamo;
        this.fechaLimite = fechaLimite;
    }

    public void registrarDevolucion(LocalDate fechaDevolucion, int componentesFaltantes)
            throws DevolucionInvalidaException {
        if (fechaDevolucion != null) {
            if (fechaDevolucion.isBefore(fechaPrestamo)) {
                throw new DevolucionInvalidaException(
                    "La fecha de devolucion (" + fechaDevolucion + ") no puede ser anterior al prestamo (" + fechaPrestamo + ")."
                );
            }
            material.validarComponentesFaltantes(componentesFaltantes);
        }
        this.fechaDevolucion = fechaDevolucion;
        this.componentesFaltantes = (fechaDevolucion != null) ? componentesFaltantes : 0;
    }

    public long calcularDiasRetraso() {
        if (fechaDevolucion == null || !fechaDevolucion.isAfter(fechaLimite)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(fechaLimite, fechaDevolucion);
    }

    public long calcularDiasRetrasoAFecha(LocalDate fechaCorte) {
        if (!fechaCorte.isAfter(fechaLimite)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(fechaLimite, fechaCorte);
    }

    public double calcularSeguro() {
        return material.obtenerSeguro();
    }

    public double calcularMultaBase() {
        if (fechaDevolucion == null) {
            return 0.0;
        }
        return material.calcularMultaBase(calcularDiasRetraso(), componentesFaltantes);
    }

    public double calcularMultaFinal() {
        double base = calcularMultaBase();
        return base > 0 ? politicaMulta.calcularMultaFinal(base) : 0.0;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Material getMaterial() { return material; }
    public String getDocumentoSolicitante() { return documentoSolicitante; }
    public LocalDate getFechaPrestamo() { return fechaPrestamo; }
    public LocalDate getFechaLimite() { return fechaLimite; }
    public LocalDate getFechaDevolucion() { return fechaDevolucion; }
    public int getComponentesFaltantes() { return componentesFaltantes; }
    public PoliticaMulta getPoliticaMulta() { return politicaMulta; }
    public void setPoliticaMulta(PoliticaMulta politicaMulta) { this.politicaMulta = politicaMulta; }
}