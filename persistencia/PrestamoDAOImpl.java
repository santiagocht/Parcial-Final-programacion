package persistencia;

import excepciones.MaterialNoDisponibleException;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import modelo.*;
import patron.*;

public class PrestamoDAOImpl implements PrestamoDAO {

    private PoliticaMulta reconstruirPolitica(String codigo) {
        if ("DOCENTE".equalsIgnoreCase(codigo)) return new MultaDocente();
        if ("EXAMENES".equalsIgnoreCase(codigo)) return new MultaSemanaExamenes();
        return new MultaNormal();
    }

    private Material reconstruirMaterial(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre");
        String tipo = rs.getString("tipo_material");

        switch (tipo) {
            case "PORTATIL":
                return new Portatil(codigo, nombre, rs.getDouble("valor_comercial"));
            case "KIT":
                return new Kit(codigo, nombre, rs.getInt("cantidad_componentes"));
            case "LIBRO":
            default:
                return new Libro(codigo, nombre);
        }
    }

    private Prestamo reconstruirPrestamo(ResultSet rs) throws Exception {
        Material material = reconstruirMaterial(rs);
        Date sqlDev = rs.getDate("fecha_devolucion");
        LocalDate fechaDev = (sqlDev != null) ? sqlDev.toLocalDate() : null;
        PoliticaMulta politica = reconstruirPolitica(rs.getString("politica_multa"));

        return new Prestamo(
            rs.getInt("id"),
            material,
            rs.getString("documento_solicitante"),
            rs.getDate("fecha_prestamo").toLocalDate(),
            rs.getDate("fecha_limite").toLocalDate(),
            fechaDev,
            rs.getInt("componentes_faltantes"),
            politica
        );
    }

    private boolean tienePrestamoActivo(Connection con, String codigoMaterial) throws SQLException {
        String sql = "SELECT COUNT(*) FROM prestamos WHERE codigo_material = ? AND fecha_devolucion IS NULL";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigoMaterial);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private void guardarOActualizarMaterial(Connection con, Material m) throws SQLException {
        String sql = "INSERT INTO materiales (codigo, nombre, tipo_material, valor_comercial, cantidad_componentes) "
                   + "VALUES (?, ?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), tipo_material = VALUES(tipo_material), "
                   + "valor_comercial = VALUES(valor_comercial), cantidad_componentes = VALUES(cantidad_componentes)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, m.getCodigo());
            ps.setString(2, m.getNombre());
            ps.setString(3, m.getTipo());

            if (m instanceof Portatil) {
                ps.setDouble(4, ((Portatil) m).getValorComercial());
                ps.setNull(5, Types.INTEGER);
            } else if (m instanceof Kit) {
                ps.setNull(4, Types.DECIMAL);
                ps.setInt(5, ((Kit) m).getCantidadComponentes());
            } else {
                ps.setNull(4, Types.DECIMAL);
                ps.setNull(5, Types.INTEGER);
            }
            ps.executeUpdate();
        }
    }

    @Override
    public void registrarPrestamo(Prestamo p) throws MaterialNoDisponibleException, Exception {
        try (Connection con = ConexionBD.obtenerConexion()) {
            if (tienePrestamoActivo(con, p.getMaterial().getCodigo())) {
                throw new MaterialNoDisponibleException(
                    "El material " + p.getMaterial().getCodigo() + " ya tiene un préstamo sin devolver."
                );
            }
            guardarOActualizarMaterial(con, p.getMaterial());

            String sql = "INSERT INTO prestamos (codigo_material, documento_solicitante, fecha_prestamo, "
                       + "fecha_limite, fecha_devolucion, componentes_faltantes, politica_multa) "
                       + "VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, p.getMaterial().getCodigo());
                ps.setString(2, p.getDocumentoSolicitante());
                ps.setDate(3, Date.valueOf(p.getFechaPrestamo()));
                ps.setDate(4, Date.valueOf(p.getFechaLimite()));
                if (p.getFechaDevolucion() != null) {
                    ps.setDate(5, Date.valueOf(p.getFechaDevolucion()));
                } else {
                    ps.setNull(5, Types.DATE);
                }
                ps.setInt(6, p.getComponentesFaltantes());
                ps.setString(7, p.getPoliticaMulta().getCodigo());
                ps.executeUpdate();
            }
        }
    }

    @Override
    public void actualizarPrestamo(Prestamo p) throws Exception {
        try (Connection con = ConexionBD.obtenerConexion()) {
            guardarOActualizarMaterial(con, p.getMaterial());

            String sql = "UPDATE prestamos SET documento_solicitante = ?, fecha_prestamo = ?, "
                       + "fecha_limite = ?, fecha_devolucion = ?, componentes_faltantes = ?, "
                       + "politica_multa = ? WHERE id = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, p.getDocumentoSolicitante());
                ps.setDate(2, Date.valueOf(p.getFechaPrestamo()));
                ps.setDate(3, Date.valueOf(p.getFechaLimite()));
                if (p.getFechaDevolucion() != null) {
                    ps.setDate(4, Date.valueOf(p.getFechaDevolucion()));
                } else {
                    ps.setNull(4, Types.DATE);
                }
                ps.setInt(5, p.getComponentesFaltantes());
                ps.setString(6, p.getPoliticaMulta().getCodigo());
                ps.setInt(7, p.getId());
                ps.executeUpdate();
            }
        }
    }

    @Override
    public void eliminarPrestamo(int idPrestamo) throws Exception {
        String sql = "DELETE FROM prestamos WHERE id = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPrestamo);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Prestamo> listarTodos() throws Exception {
        List<Prestamo> lista = new ArrayList<>();
        String sql = "SELECT p.*, m.codigo, m.nombre, m.tipo_material, m.valor_comercial, m.cantidad_componentes "
                   + "FROM prestamos p JOIN materiales m ON p.codigo_material = m.codigo ORDER BY p.id ASC";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(reconstruirPrestamo(rs));
            }
        }
        return lista;
    }

    @Override
    public List<Prestamo> consultarVencidosSinDevolver(LocalDate fechaCorte) throws Exception {
        List<Prestamo> vencidos = new ArrayList<>();
        String sql = "SELECT p.*, m.codigo, m.nombre, m.tipo_material, m.valor_comercial, m.cantidad_componentes "
                   + "FROM prestamos p JOIN materiales m ON p.codigo_material = m.codigo "
                   + "WHERE p.fecha_devolucion IS NULL AND p.fecha_limite < ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fechaCorte));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vencidos.add(reconstruirPrestamo(rs));
                }
            }
        }
        return vencidos;
    }

    @Override
    public Map<String, Double> consultarTotalMultasPorTipo() throws Exception {
        Map<String, Double> totales = new LinkedHashMap<>();
        totales.put("LIBRO", 0.0);
        totales.put("PORTATIL", 0.0);
        totales.put("KIT", 0.0);

        for (Prestamo p : listarTodos()) {
            String tipo = p.getMaterial().getTipo();
            totales.put(tipo, totales.get(tipo) + p.calcularMultaFinal());
        }
        return totales;
    }
}