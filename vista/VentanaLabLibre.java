package vista;

import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.*;
import patron.*;
import persistencia.PrestamoDAO;
import persistencia.PrestamoDAOImpl;

public class VentanaLabLibre extends JFrame {
    private final PrestamoDAO dao = new PrestamoDAOImpl();
    private List<Prestamo> listaActual;
    private Integer idSeleccionado = null;

    // Componentes del formulario
    private JComboBox<String> cbTipo, cbPolitica;
    private JTextField txtCodigo, txtNombre, txtValorComercial, txtComponentes;
    private JTextField txtDocumento, txtFechaPrestamo, txtFechaLimite, txtFechaDevolucion, txtFaltantes;
    private JTextField txtFechaConsulta;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private final NumberFormat moneda = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));

    public VentanaLabLibre() {
        setTitle("LabLibre - Préstamos de Laboratorio (Variante 2)");
        setSize(1150, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        inicializarUI();
        actualizarEstadoCamposPorTipo();
        cargarTabla();
    }

    private void inicializarUI() {
        setLayout(new BorderLayout(10, 10));

        // Panel superior: Formulario
        JPanel panelForm = new JPanel(new GridLayout(4, 6, 8, 8));
        panelForm.setBorder(BorderFactory.createTitledBorder("Datos del Material y Prestamo"));

        cbTipo = new JComboBox<>(new String[]{"LIBRO", "PORTATIL", "KIT"});
        txtCodigo = new JTextField();
        txtNombre = new JTextField();
        txtValorComercial = new JTextField();
        txtComponentes = new JTextField();
        txtDocumento = new JTextField();
        txtFechaPrestamo = new JTextField("2026-11-01");
        txtFechaLimite = new JTextField("2026-11-15");
        txtFechaDevolucion = new JTextField();
        txtFaltantes = new JTextField("0");
        cbPolitica = new JComboBox<>(new String[]{"Normal", "Docente", "Semana de exámenes"});

        panelForm.add(new JLabel("Tipo Material:")); panelForm.add(cbTipo);
        panelForm.add(new JLabel("Codigo:")); panelForm.add(txtCodigo);
        panelForm.add(new JLabel("Nombre:")); panelForm.add(txtNombre);

        panelForm.add(new JLabel("Valor Comercial ($):")); panelForm.add(txtValorComercial);
        panelForm.add(new JLabel("Componentes Kit (1-50):")); panelForm.add(txtComponentes);
        panelForm.add(new JLabel("Doc. Solicitante:")); panelForm.add(txtDocumento);

        panelForm.add(new JLabel("Fecha Prestamo (AAAA-MM-DD):")); panelForm.add(txtFechaPrestamo);
        panelForm.add(new JLabel("Fecha Limite (AAAA-MM-DD):")); panelForm.add(txtFechaLimite);
        panelForm.add(new JLabel("Fecha Devolucion (opcional):")); panelForm.add(txtFechaDevolucion);

        panelForm.add(new JLabel("Comp. Faltantes (Kit):")); panelForm.add(txtFaltantes);
        panelForm.add(new JLabel("Estrategia Multa:")); panelForm.add(cbPolitica);
        panelForm.add(new JLabel("")); panelForm.add(new JLabel(""));

        // Panel botones CRUD
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
        JButton btnGuardar = new JButton("Registrar Nuevo");
        JButton btnEditar = new JButton("Guardar Cambios / Devolucion");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar Formulario");

        panelBotones.add(btnGuardar);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        JPanel panelNorte = new JPanel(new BorderLayout());
        panelNorte.add(panelForm, BorderLayout.CENTER);
        panelNorte.add(panelBotones, BorderLayout.SOUTH);
        add(panelNorte, BorderLayout.NORTH);

        // Tabla central
        String[] columnas = {"ID", "Tipo", "Codigo", "Material", "Solicitante",
                             "Prestamo", "Limite", "Devolucion", "Seguro",
                             "Multa Base", "Politica", "Multa Final"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tabla = new JTable(modeloTabla);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // Panel inferior: Consultas de negocio R9
        JPanel panelConsultas = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panelConsultas.setBorder(BorderFactory.createTitledBorder("Consultas de Negocio"));
        txtFechaConsulta = new JTextField(LocalDate.now().toString(), 10);
        JButton btnConsultaVencidos = new JButton("a) Prestamos vencidos a fecha");
        JButton btnConsultaMultas = new JButton("b) Total multas por tipo de material");

        panelConsultas.add(new JLabel("Fecha corte (AAAA-MM-DD):"));
        panelConsultas.add(txtFechaConsulta);
        panelConsultas.add(btnConsultaVencidos);
        panelConsultas.add(Box.createHorizontalStrut(20));
        panelConsultas.add(btnConsultaMultas);
        add(panelConsultas, BorderLayout.SOUTH);

        // Eventos
        cbTipo.addActionListener(e -> actualizarEstadoCamposPorTipo());
        btnGuardar.addActionListener(e -> guardarNuevo());
        btnEditar.addActionListener(e -> actualizarSeleccionado());
        btnEliminar.addActionListener(e -> eliminarSeleccionado());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnConsultaVencidos.addActionListener(e -> ejecutarConsultaVencidos());
        btnConsultaMultas.addActionListener(e -> ejecutarConsultaMultas());

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() != -1) {
                cargarSeleccionEnFormulario(tabla.getSelectedRow());
            }
        });
    }

    private void actualizarEstadoCamposPorTipo() {
        String tipo = (String) cbTipo.getSelectedItem();
        boolean esPortatil = "PORTATIL".equals(tipo);
        boolean esKit = "KIT".equals(tipo);

        txtValorComercial.setEnabled(esPortatil);
        if (!esPortatil) txtValorComercial.setText("");

        txtComponentes.setEnabled(esKit);
        txtFaltantes.setEnabled(esKit);
        if (!esKit) {
            txtComponentes.setText("");
            txtFaltantes.setText("0");
        }
    }

    private PoliticaMulta obtenerEstrategiaSeleccionada() {
        int idx = cbPolitica.getSelectedIndex();
        if (idx == 1) return new MultaDocente();
        if (idx == 2) return new MultaSemanaExamenes();
        return new MultaNormal();
    }

    private Prestamo construirPrestamoDesdeFormulario(int id) throws Exception {
        String tipo = (String) cbTipo.getSelectedItem();
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();

        Material material;
        if ("PORTATIL".equals(tipo)) {
            double valor = Double.parseDouble(txtValorComercial.getText().trim());
            material = new Portatil(codigo, nombre, valor);
        } else if ("KIT".equals(tipo)) {
            int comps = Integer.parseInt(txtComponentes.getText().trim());
            material = new Kit(codigo, nombre, comps);
        } else {
            material = new Libro(codigo, nombre);
        }

        LocalDate fPrestamo = LocalDate.parse(txtFechaPrestamo.getText().trim());
        LocalDate fLimite = LocalDate.parse(txtFechaLimite.getText().trim());
        String devStr = txtFechaDevolucion.getText().trim();
        LocalDate fDevolucion = devStr.isEmpty() ? null : LocalDate.parse(devStr);

        int faltantes = txtFaltantes.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtFaltantes.getText().trim());

        return new Prestamo(
            id, material, txtDocumento.getText(),
            fPrestamo, fLimite, fDevolucion, faltantes,
            obtenerEstrategiaSeleccionada()
        );
    }

    private void guardarNuevo() {
        try {
            Prestamo p = construirPrestamoDesdeFormulario(0);
            dao.registrarPrestamo(p);
            JOptionPane.showMessageDialog(this, "Prestamo registrado exitosamente.");
            limpiarFormulario();
            cargarTabla();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al registrar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarSeleccionado() {
        if (idSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un registro de la tabla para editar.");
            return;
        }
        try {
            Prestamo p = construirPrestamoDesdeFormulario(idSeleccionado);
            dao.actualizarPrestamo(p);
            JOptionPane.showMessageDialog(this, "Registro actualizado correctamente.");
            limpiarFormulario();
            cargarTabla();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al actualizar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarSeleccionado() {
        if (idSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un registro de la tabla para eliminar.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Esta seguro de eliminar el préstamo ID " + idSeleccionado + "?",
                "Confirmar eliminacion", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                dao.eliminarPrestamo(idSeleccionado);
                limpiarFormulario();
                cargarTabla();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al eliminar", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cargarSeleccionEnFormulario(int fila) {
        Prestamo p = listaActual.get(fila);
        idSeleccionado = p.getId();
        Material m = p.getMaterial();

        cbTipo.setSelectedItem(m.getTipo());
        txtCodigo.setText(m.getCodigo());
        txtCodigo.setEnabled(false); // No cambiar llave primaria en edición
        txtNombre.setText(m.getNombre());

        if (m instanceof Portatil) {
            txtValorComercial.setText(String.valueOf(((Portatil) m).getValorComercial()));
        } else if (m instanceof Kit) {
            txtComponentes.setText(String.valueOf(((Kit) m).getCantidadComponentes()));
        }

        txtDocumento.setText(p.getDocumentoSolicitante());
        txtFechaPrestamo.setText(p.getFechaPrestamo().toString());
        txtFechaLimite.setText(p.getFechaLimite().toString());
        txtFechaDevolucion.setText(p.getFechaDevolucion() != null ? p.getFechaDevolucion().toString() : "");
        txtFaltantes.setText(String.valueOf(p.getComponentesFaltantes()));

        String codPol = p.getPoliticaMulta().getCodigo();
        if ("DOCENTE".equals(codPol)) cbPolitica.setSelectedIndex(1);
        else if ("EXAMENES".equals(codPol)) cbPolitica.setSelectedIndex(2);
        else cbPolitica.setSelectedIndex(0);
    }

    private void limpiarFormulario() {
        idSeleccionado = null;
        txtCodigo.setEnabled(true);
        txtCodigo.setText("");
        txtNombre.setText("");
        txtValorComercial.setText("");
        txtComponentes.setText("");
        txtDocumento.setText("");
        txtFechaDevolucion.setText("");
        txtFaltantes.setText("0");
        tabla.clearSelection();
        actualizarEstadoCamposPorTipo();
    }

    private void cargarTabla() {
        try {
            listaActual = dao.listarTodos();
            modeloTabla.setRowCount(0);
            for (Prestamo p : listaActual) {
                modeloTabla.addRow(new Object[]{
                    p.getId(),
                    p.getMaterial().getTipo(),
                    p.getMaterial().getCodigo(),
                    p.getMaterial().getNombre(),
                    p.getDocumentoSolicitante(),
                    p.getFechaPrestamo(),
                    p.getFechaLimite(),
                    p.getFechaDevolucion() != null ? p.getFechaDevolucion() : "Pendiente",
                    moneda.format(p.calcularSeguro()),
                    moneda.format(p.calcularMultaBase()),
                    p.getPoliticaMulta().getNombreVisible(),
                    moneda.format(p.calcularMultaFinal())
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error de BD: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ejecutarConsultaVencidos() {
        try {
            LocalDate fechaCorte = LocalDate.parse(txtFechaConsulta.getText().trim());
            List<Prestamo> vencidos = dao.consultarVencidosSinDevolver(fechaCorte);
            if (vencidos.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No hay préstamos vencidos sin devolver al " + fechaCorte);
                return;
            }
            StringBuilder sb = new StringBuilder("Préstamos vencidos al " + fechaCorte + ":\n\n");
            for (Prestamo p : vencidos) {
                sb.append("• ID ").append(p.getId())
                  .append(" | ").append(p.getMaterial().getCodigo())
                  .append(" (").append(p.getMaterial().getNombre()).append(")")
                  .append(" | Solicitante: ").append(p.getDocumentoSolicitante())
                  .append(" | Días de retraso: ").append(p.calcularDiasRetrasoAFecha(fechaCorte))
                  .append("\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString(), "Consulta A - Vencidos", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error en consulta: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ejecutarConsultaMultas() {
        try {
            Map<String, Double> totales = dao.consultarTotalMultasPorTipo();
            StringBuilder sb = new StringBuilder("Total de multas finales cobradas por tipo:\n\n");
            for (Map.Entry<String, Double> entry : totales.entrySet()) {
                sb.append("• ").append(entry.getKey()).append(": ")
                  .append(moneda.format(entry.getValue())).append("\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString(), "Consulta B - Multas por Tipo", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error en consulta: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}