package persistencia;

import excepciones.MaterialNoDisponibleException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import modelo.Prestamo;

public interface PrestamoDAO {
    void registrarPrestamo(Prestamo prestamo) throws MaterialNoDisponibleException, Exception;
    void actualizarPrestamo(Prestamo prestamo) throws Exception;
    void eliminarPrestamo(int idPrestamo) throws Exception;
    List<Prestamo> listarTodos() throws Exception;
    // Consultas de negocio R4
    List<Prestamo> consultarVencidosSinDevolver(LocalDate fechaCorte) throws Exception;
    Map<String, Double> consultarTotalMultasPorTipo() throws Exception;
}