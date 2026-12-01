package Frmcliente;

import dao.ClienteDAO;
import dao.VehiculoDAO;
import entidades.cliente;
import entidades.vehiculo;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.Year;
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

/**
 * Pantalla del CRUD de vehículos: formulario + tabla + botones.
 * El dueño se elige en un desplegable que se llena con los clientes de la base de datos.
 * Solo se encarga de lo visual; el SQL vive en Vehiculodao y Clientedao.
 */
public class PanelVehiculos extends JPanel implements PanelCrud {

    private final VehiculoDAO dao = new VehiculoDAO();
    private final ClienteDAO clienteDao = new ClienteDAO();

    private final JComboBox<cliente> cmbCliente = new JComboBox<>();
    private final JTextField txtPlacas = new JTextField();
    private final JTextField txtMarca = new JTextField();
    private final JTextField txtModelo = new JTextField();
    private final JTextField txtAnio = new JTextField();
    private final JTextField txtBuscar = new JTextField(12);

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Cliente", "Placas", "Marca", "Modelo", "Año"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    // Vehículos que muestra la tabla ahora (misma posición que las filas)
    private List<vehiculo> listaActual = new ArrayList<>();

    // id del vehículo seleccionado en la tabla (-1 = ninguno)
    private int idSeleccionado = -1;

    public PanelVehiculos() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        add(crearParteSuperior(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);
        add(crearParteInferior(), BorderLayout.SOUTH);
    }

    // ---------- Construcción de la interfaz ----------

    private JPanel crearParteSuperior() {
        JPanel p = new JPanel(new BorderLayout());

        JLabel titulo = new JLabel("Vehículos");
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        p.add(titulo, BorderLayout.WEST);

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton btnBuscar = new JButton("Buscar");
        busqueda.add(new JLabel("Placas, marca, modelo o cliente:"));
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
            vehiculo v = listaActual.get(fila);
            idSeleccionado = v.getIdVehiculo();
            seleccionarCliente(v.getIdCliente());
            txtPlacas.setText(v.getPlacas());
            txtMarca.setText(v.getMarca());
            txtModelo.setText(v.getModelo());
            txtAnio.setText(String.valueOf(v.getAnio()));
        });
        return new JScrollPane(tabla);
    }

    private JPanel crearParteInferior() {
        JPanel p = new JPanel(new BorderLayout(0, 8));

        JPanel form = new JPanel(new GridLayout(3, 4, 10, 8));
        form.add(new JLabel("Cliente *"));
        form.add(cmbCliente);
        form.add(new JLabel("Placas *"));
        form.add(txtPlacas);
        form.add(new JLabel("Marca *"));
        form.add(txtMarca);
        form.add(new JLabel("Modelo *"));
        form.add(txtModelo);
        form.add(new JLabel("Año *"));
        form.add(txtAnio);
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

    /** Recarga los clientes del desplegable y todos los vehículos. Ventana lo llama al mostrar el panel. */
    @Override
    public void cargarDatos() {
        cargarClientes();
        cargarTabla(dao.listar());
    }

    private void agregar() {
        vehiculo v = leerFormulario(-1);
        if (v == null) {
            return;
        }
        if (dao.registrar(v)) {
            aviso("Vehículo agregado correctamente.");
            cargarDatos();
        } else {
            error("No se pudo agregar el vehículo. Revisa la consola.");
        }
    }

    private void actualizar() {
        if (idSeleccionado < 0) {
            aviso("Selecciona un vehículo de la tabla para actualizarlo.");
            return;
        }
        vehiculo v = leerFormulario(idSeleccionado);
        if (v == null) {
            return;
        }
        v.setIdVehiculo(idSeleccionado);
        if (dao.actualizar(v)) {
            aviso("Vehículo actualizado correctamente.");
            cargarDatos();
        } else {
            error("No se pudo actualizar el vehículo. Revisa la consola.");
        }
    }

    private void eliminar() {
        if (idSeleccionado < 0) {
            aviso("Selecciona un vehículo de la tabla para eliminarlo.");
            return;
        }
        int resp = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el vehículo con placas \"" + txtPlacas.getText() + "\"?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (resp != JOptionPane.YES_OPTION) {
            return;
        }
        if (dao.eliminar(idSeleccionado)) {
            aviso("Vehículo eliminado.");
            cargarDatos();
        } else {
            error("No se pudo eliminar. Es probable que el vehículo\n"
                    + "tenga pólizas asociadas.");
        }
    }

    private void buscar() {
        String t = txtBuscar.getText().trim();
        List<vehiculo> resultado = t.isEmpty() ? dao.listar() : dao.buscar(t);
        cargarTabla(resultado);
        if (resultado.isEmpty() && !t.isEmpty()) {
            aviso("Sin resultados para: " + t);
        }
    }

    private void limpiar() {
        if (cmbCliente.getItemCount() > 0) {
            cmbCliente.setSelectedIndex(0);
        }
        txtPlacas.setText("");
        txtMarca.setText("");
        txtModelo.setText("");
        txtAnio.setText("");
        tabla.clearSelection();
        idSeleccionado = -1;
    }

    // ---------- Apoyo ----------

    private void cargarClientes() {
        cmbCliente.removeAllItems();
        for (cliente c : clienteDao.listar()) {
            cmbCliente.addItem(c); // se muestra con cliente.toString()
        }
    }

    /** Deja elegido en el desplegable al cliente con ese id. */
    private void seleccionarCliente(int idCliente) {
        for (int i = 0; i < cmbCliente.getItemCount(); i++) {
            if (cmbCliente.getItemAt(i).getIdCliente() == idCliente) {
                cmbCliente.setSelectedIndex(i);
                return;
            }
        }
    }

    private void cargarTabla(List<vehiculo> lista) {
        listaActual = lista;
        modelo.setRowCount(0);
        limpiar();
        for (vehiculo v : lista) {
            modelo.addRow(new Object[]{
                v.getIdVehiculo(), v.getNombreCliente(), v.getPlacas(),
                v.getMarca(), v.getModelo(), v.getAnio()
            });
        }
    }

    /**
     * Valida el formulario y arma el objeto vehiculo; devuelve null si hay un error.
     * idExcluir: id del vehículo que se está editando (-1 al agregar), para no
     * contarlo como duplicado de sus propias placas.
     */
    private vehiculo leerFormulario(int idExcluir) {
        cliente dueno = (cliente) cmbCliente.getSelectedItem();
        String placas = txtPlacas.getText().trim().toUpperCase();
        String marca = txtMarca.getText().trim();
        String modeloTxt = txtModelo.getText().trim();
        String anioTxt = txtAnio.getText().trim();

        if (dueno == null) {
            aviso("Primero registra al menos un cliente para poder asignarle el vehículo.");
            return null;
        }
        if (placas.isEmpty() || marca.isEmpty() || modeloTxt.isEmpty() || anioTxt.isEmpty()) {
            aviso("Cliente, placas, marca, modelo y año son obligatorios.");
            return null;
        }
        // Límites según las columnas de la tabla
        if (placas.length() > 20) { aviso("Las placas no pueden pasar de 20 caracteres."); return null; }
        if (marca.length() > 50) { aviso("La marca no puede pasar de 50 caracteres."); return null; }
        if (modeloTxt.length() > 50) { aviso("El modelo no puede pasar de 50 caracteres."); return null; }

        int anio;
        try {
            anio = Integer.parseInt(anioTxt);
        } catch (NumberFormatException ex) {
            aviso("El año debe ser un número entero (ejemplo: 2021).");
            return null;
        }
        int anioMaximo = Year.now().getValue() + 1;
        if (anio < 1900 || anio > anioMaximo) {
            aviso("El año debe estar entre 1900 y " + anioMaximo + ".");
            return null;
        }

        if (dao.existePlacas(placas, idExcluir)) {
            aviso("Ya existe un vehículo con las placas \"" + placas + "\".");
            return null;
        }

        vehiculo v = new vehiculo();
        v.setIdCliente(dueno.getIdCliente());
        v.setPlacas(placas);
        v.setMarca(marca);
        v.setModelo(modeloTxt);
        v.setAnio(anio);
        return v;
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    private void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
