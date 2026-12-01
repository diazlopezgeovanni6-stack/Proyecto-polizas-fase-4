package Frmcliente;

import dao.polizaDAO;
import dao.usuarioDAO;
import dao.VehiculoDAO;
import entidades.poliza;
import entidades.usuario;
import entidades.vehiculo;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;


public class panelpolizas extends JPanel implements PanelCrud {

    private static final String FORMATO_FECHA = "dd/MM/yyyy";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern(FORMATO_FECHA);
    // Para leer lo que se escribe: acepta 5/3/2026 o 05/03/2026 y rechaza fechas que no existen (31/02/2026)
    private static final DateTimeFormatter PARSER =
            DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final polizaDAO dao = new polizaDAO();
    private final VehiculoDAO vehiculoDao = new VehiculoDAO();
    private final usuarioDAO usuarioDao = new usuarioDAO();

    private final JTextField txtNumero = new JTextField();
    // Mismos valores que los enum de la tabla polizas
    private final JComboBox<String> cmbTipo =
            new JComboBox<>(new String[]{"AMPLIA", "LIMITADA", "DANOS_A_TERCEROS"});
    private final JComboBox<vehiculo> cmbVehiculo = new JComboBox<>();
    private final JComboBox<usuario> cmbUsuario = new JComboBox<>();
    private final JTextField txtInicio = new JTextField();
    private final JTextField txtFin = new JTextField();
    private final JComboBox<String> cmbEstado =
            new JComboBox<>(new String[]{"ACTIVA", "VENCIDA", "CANCELADA"});
    private final JTextField txtBuscar = new JTextField(12);

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Número", "Vehículo", "Usuario", "Cobertura", "Inicio", "Fin", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    // Pólizas que muestra la tabla ahora (misma posición que las filas)
    private List<poliza> listaActual = new ArrayList<>();

    // id de la póliza seleccionada en la tabla (-1 = ninguna)
    private int idSeleccionado = -1;

    public panelpolizas() {
        txtInicio.setToolTipText("Formato: día/mes/año, por ejemplo 22/11/2026");
        txtFin.setToolTipText("Formato: día/mes/año, por ejemplo 22/11/2026");
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        add(crearParteSuperior(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);
        add(crearParteInferior(), BorderLayout.SOUTH);
    }

    // ---------- Construcción de la interfaz ----------


    private JPanel crearParteSuperior() {
        JPanel p = new JPanel(new BorderLayout());

        JLabel titulo = new JLabel("Pólizas");
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        p.add(titulo, BorderLayout.WEST);

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton btnBuscar = new JButton("Buscar");
        busqueda.add(new JLabel("Número, placas, usuario o estado:"));
        busqueda.add(txtBuscar);
        busqueda.add(btnBuscar);
        p.add(busqueda, BorderLayout.EAST);

        btnBuscar.addActionListener(e -> buscar());
        txtBuscar.addActionListener(e -> buscar()); // Enter también busca
        return p;
    }

    private JScrollPane crearTabla() {
        tabla.setRowHeight(24);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Al seleccionar una fila, sus datos pasan al formulario
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int fila = tabla.getSelectedRow();
            if (fila < 0 || fila >= listaActual.size()) {
                return;
            }
            poliza p = listaActual.get(fila);
            idSeleccionado = p.getIdPoliza();
            txtNumero.setText(p.getNumeroPoliza());
            cmbTipo.setSelectedItem(p.getTipoCobertura());
            seleccionarVehiculo(p.getIdVehiculo());
            seleccionarUsuario(p.getIdUsuario());
            txtInicio.setText(p.getFechaInicio().format(FMT));
            txtFin.setText(p.getFechaFin().format(FMT));
            if (p.getEstado() != null) {
                cmbEstado.setSelectedItem(p.getEstado());
            } else {
                cmbEstado.setSelectedIndex(0);
            }
        });
        return new JScrollPane(tabla);
    }

    private JPanel crearParteInferior() {
        JPanel p = new JPanel(new BorderLayout(0, 8));

        JPanel form = new JPanel(new GridLayout(4, 4, 10, 6));
        form.add(new JLabel("Número de póliza *"));
        form.add(txtNumero);
        form.add(new JLabel("Tipo de cobertura *"));
        form.add(cmbTipo);
        form.add(new JLabel("Vehículo *"));
        form.add(cmbVehiculo);
        form.add(new JLabel("Usuario *"));
        form.add(cmbUsuario);
        form.add(new JLabel("Fecha de inicio *"));
        form.add(txtInicio);
        form.add(new JLabel("Fecha de fin *"));
        form.add(txtFin);
        form.add(new JLabel("Estado"));
        form.add(cmbEstado);
        form.add(new JLabel(""));
        form.add(new JLabel(""));
        p.add(form, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton btnAgregar = new JButton("Agregar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");
        botones.add(btnAgregar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);
        p.add(botones, BorderLayout.SOUTH);

        btnAgregar.addActionListener(e -> agregar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());
        return p;
    }

    // ---------- Operaciones del CRUD ----------

    /** Recarga los desplegables y todas las pólizas. Ventana lo llama al mostrar el panel. */
    @Override
    public void cargarDatos() {
        cargarDesplegables();
        cargarTabla(dao.listar());
    }

    private void agregar() {
        poliza p = leerFormulario(-1);
        if (p == null) {
            return;
        }
        if (dao.registrar(p)) {
            aviso("Póliza agregada correctamente.");
            cargarDatos();
        } else {
            error("No se pudo agregar la póliza. Revisa la consola.");
        }
    }

    private void actualizar() {
        if (idSeleccionado < 0) {
            aviso("Selecciona una póliza de la tabla para actualizarla.");
            return;
        }
        poliza p = leerFormulario(idSeleccionado);
        if (p == null) {
            return;
        }
        p.setIdPoliza(idSeleccionado);
        if (dao.actualizar(p)) {
            aviso("Póliza actualizada correctamente.");
            cargarDatos();
        } else {
            error("No se pudo actualizar la póliza. Revisa la consola.");
        }
    }

    private void eliminar() {
        if (idSeleccionado < 0) {
            aviso("Selecciona una póliza de la tabla para eliminarla.");
            return;
        }
        int resp = JOptionPane.showConfirmDialog(this,
                "¿Eliminar la póliza \"" + txtNumero.getText() + "\"?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (resp != JOptionPane.YES_OPTION) {
            return;
        }
        if (dao.eliminar(idSeleccionado)) {
            aviso("Póliza eliminada.");
            cargarDatos();
        } else {
            error("No se pudo eliminar. Es probable que la póliza tenga pagos\n"
                    + "o coberturas asociados. Puedes marcarla como CANCELADA.");
        }
    }

    private void buscar() {
        String t = txtBuscar.getText().trim();
        List<poliza> resultado = t.isEmpty() ? dao.listar() : dao.buscar(t);
        cargarTabla(resultado);
        if (resultado.isEmpty() && !t.isEmpty()) {
            aviso("Sin resultados para: " + t);
        }
    }

    private void limpiar() {
        txtNumero.setText("");
        cmbTipo.setSelectedIndex(0);
        if (cmbVehiculo.getItemCount() > 0) {
            cmbVehiculo.setSelectedIndex(0);
        }
        if (cmbUsuario.getItemCount() > 0) {
            cmbUsuario.setSelectedIndex(0);
        }
        // Por defecto: inicia hoy y dura un año
        txtInicio.setText(LocalDate.now().format(FMT));
        txtFin.setText(LocalDate.now().plusYears(1).format(FMT));
        cmbEstado.setSelectedIndex(0);
        tabla.clearSelection();
        idSeleccionado = -1;
    }

    // ---------- Apoyo ----------

    private void cargarDesplegables() {
        cmbVehiculo.removeAllItems();
        for (vehiculo v : vehiculoDao.listar()) {
            cmbVehiculo.addItem(v); // se muestra con vehiculo.toString()
        }
        cmbUsuario.removeAllItems();
        for (usuario u : usuarioDao.listar()) {
            cmbUsuario.addItem(u); // se muestra con usuario.toString()
        }
    }

    private void seleccionarVehiculo(int idVehiculo) {
        for (int i = 0; i < cmbVehiculo.getItemCount(); i++) {
            if (cmbVehiculo.getItemAt(i).getIdVehiculo() == idVehiculo) {
                cmbVehiculo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void seleccionarUsuario(int idUsuario) {
        for (int i = 0; i < cmbUsuario.getItemCount(); i++) {
            if (cmbUsuario.getItemAt(i).getIdUsuario() == idUsuario) {
                cmbUsuario.setSelectedIndex(i);
                return;
            }
        }
    }

    private void cargarTabla(List<poliza> lista) {
        listaActual = lista;
        modelo.setRowCount(0);
        limpiar();
        for (poliza p : lista) {
            modelo.addRow(new Object[]{
                p.getIdPoliza(), p.getNumeroPoliza(), p.getVehiculoDescripcion(),
                p.getNombreUsuario(), p.getTipoCobertura(),
                p.getFechaInicio().format(FMT), p.getFechaFin().format(FMT),
                p.getEstado()
            });
        }
    }


    /**
     * Valida el formulario y arma el objeto poliza; devuelve null si hay un error.
     * idExcluir: id de la póliza que se está editando (-1 al agregar), para no
     * contarla como duplicado de su propio número.
     */
    private poliza leerFormulario(int idExcluir) {
        vehiculo veh = (vehiculo) cmbVehiculo.getSelectedItem();
        usuario usu = (usuario) cmbUsuario.getSelectedItem();
        String numero = txtNumero.getText().trim();

        if (veh == null || usu == null) {
            aviso("Primero registra al menos un vehículo y un usuario.");
            return null;
        }
        if (numero.isEmpty()) {
            aviso("El número de póliza es obligatorio.");
            return null;
        }
        if (numero.length() > 50) {
            aviso("El número de póliza no puede pasar de 50 caracteres.");
            return null;
        }

        LocalDate inicio = leerFecha(txtInicio, "de inicio");
        if (inicio == null) {
            return null;
        }
        LocalDate fin = leerFecha(txtFin, "de fin");
        if (fin == null) {
            return null;
        }
        if (!fin.isAfter(inicio)) {
            aviso("La fecha de fin debe ser posterior a la fecha de inicio.");
            return null;
        }

        if (dao.existeNumero(numero, idExcluir)) {
            aviso("Ya existe una póliza con el número \"" + numero + "\".");
            return null;
        }

        poliza p = new poliza();
        p.setIdVehiculo(veh.getIdVehiculo());
        p.setIdUsuario(usu.getIdUsuario());
        p.setNumeroPoliza(numero);
        p.setTipoCobertura((String) cmbTipo.getSelectedItem());
        p.setFechaInicio(inicio);
        p.setFechaFin(fin);
        p.setEstado((String) cmbEstado.getSelectedItem());
        return p;
    }

    /** Lee una fecha escrita como día/mes/año; avisa y devuelve null si no es válida. */
    private LocalDate leerFecha(JTextField campo, String nombre) {
        try {
            return LocalDate.parse(campo.getText().trim(), PARSER);
        } catch (DateTimeParseException ex) {
            aviso("La fecha " + nombre + " debe escribirse como día/mes/año\n"
                    + "(ejemplo: 22/11/2026) y ser una fecha válida.");
            return null;
        }
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    private void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
