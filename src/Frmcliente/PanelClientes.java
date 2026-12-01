package Frmcliente;

import dao.ClienteDAO;
import entidades.cliente;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Pantalla del CRUD de clientes: formulario + tabla + botones.
 * Solo se encarga de lo visual; el SQL vive en Clientedao.
 */
public class PanelClientes extends JPanel implements PanelCrud {

    private final ClienteDAO dao = new ClienteDAO();

    private final JTextField txtNombre = new JTextField();
    private final JTextField txtTelefono = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtRfc = new JTextField();
    private final JTextField txtDireccion = new JTextField();
    private final JTextField txtBuscar = new JTextField(20);

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Nombre", "Teléfono", "Email", "RFC", "Dirección"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    // id del cliente seleccionado en la tabla (-1 = ninguno)
    private int idSeleccionado = -1;

    public PanelClientes() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        add(crearParteSuperior(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);
        add(crearParteInferior(), BorderLayout.SOUTH);
    }

    // ---------- Construcción de la interfaz ----------

    private JPanel crearParteSuperior() {
        JPanel p = new JPanel(new BorderLayout());

        JLabel titulo = new JLabel("Clientes");
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        p.add(titulo, BorderLayout.WEST);

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton btnBuscar = new JButton("Buscar");
        busqueda.add(new JLabel("Nombre, RFC o teléfono:"));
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
            if (fila < 0) {
                return;
            }
            idSeleccionado = (Integer) modelo.getValueAt(fila, 0);
            txtNombre.setText(texto(modelo.getValueAt(fila, 1)));
            txtTelefono.setText(texto(modelo.getValueAt(fila, 2)));
            txtEmail.setText(texto(modelo.getValueAt(fila, 3)));
            txtRfc.setText(texto(modelo.getValueAt(fila, 4)));
            txtDireccion.setText(texto(modelo.getValueAt(fila, 5)));
        });
        return new JScrollPane(tabla);
    }

    private JPanel crearParteInferior() {
        JPanel p = new JPanel(new BorderLayout(0, 8));

        JPanel form = new JPanel(new GridLayout(3, 4, 10, 8));
        form.add(new JLabel("Nombre *"));
        form.add(txtNombre);
        form.add(new JLabel("Teléfono *"));
        form.add(txtTelefono);
        form.add(new JLabel("Email"));
        form.add(txtEmail);
        form.add(new JLabel("RFC"));
        form.add(txtRfc);
        form.add(new JLabel("Dirección"));
        form.add(txtDireccion);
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

    /** Recarga todos los clientes. Ventana lo llama cada vez que muestra este panel. */
    @Override
    public void cargarDatos() {
        cargarTabla(dao.listar());
    }

    private void agregar() {
        cliente c = leerFormulario();
        if (c == null) {
            return;
        }
        if (dao.registrar(c)) {
            aviso("Cliente agregado correctamente.");
            cargarDatos();
        } else {
            error("No se pudo agregar el cliente. Revisa la consola.");
        }
    }

    private void actualizar() {
        if (idSeleccionado < 0) {
            aviso("Selecciona un cliente de la tabla para actualizarlo.");
            return;
        }
        cliente c = leerFormulario();
        if (c == null) {
            return;
        }
        c.setIdCliente(idSeleccionado);
        if (dao.actualizar(c)) {
            aviso("Cliente actualizado correctamente.");
            cargarDatos();
        } else {
            error("No se pudo actualizar el cliente. Revisa la consola.");
        }
    }

    private void eliminar() {
        if (idSeleccionado < 0) {
            aviso("Selecciona un cliente de la tabla para eliminarlo.");
            return;
        }
        int resp = JOptionPane.showConfirmDialog(this,
                "¿Eliminar al cliente \"" + txtNombre.getText() + "\"?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (resp != JOptionPane.YES_OPTION) {
            return;
        }
        if (dao.eliminar(idSeleccionado)) {
            aviso("Cliente eliminado.");
            cargarDatos();
        } else {
            error("No se pudo eliminar. Es probable que el cliente tenga\n"
                    + "vehículos o pólizas asociados.");
        }
    }

    private void buscar() {
        String t = txtBuscar.getText().trim();
        List<cliente> resultado = t.isEmpty() ? dao.listar() : dao.buscar(t);
        cargarTabla(resultado);
        if (resultado.isEmpty() && !t.isEmpty()) {
            aviso("Sin resultados para: " + t);
        }
    }

    private void limpiar() {
        txtNombre.setText("");
        txtTelefono.setText("");
        txtEmail.setText("");
        txtRfc.setText("");
        txtDireccion.setText("");
        tabla.clearSelection();
        idSeleccionado = -1;
    }

    // ---------- Apoyo ----------

    private void cargarTabla(List<cliente> lista) {
        modelo.setRowCount(0);
        limpiar();
        for (cliente c : lista) {
            modelo.addRow(new Object[]{
                c.getIdCliente(), c.getNombre(), c.getTelefono(),
                c.getEmail(), c.getRfc(), c.getDireccion()
            });
        }
    }

    /** Valida el formulario y arma el objeto cliente; devuelve null si hay un error. */
    private cliente leerFormulario() {
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String email = txtEmail.getText().trim();
        String rfc = txtRfc.getText().trim();
        String direccion = txtDireccion.getText().trim();

        if (nombre.isEmpty() || telefono.isEmpty()) {
            aviso("Nombre y teléfono son obligatorios.");
            return null;
        }
        // Límites según las columnas de la tabla
        if (nombre.length() > 100) { aviso("El nombre no puede pasar de 100 caracteres."); return null; }
        if (telefono.length() > 15) { aviso("El teléfono no puede pasar de 15 caracteres."); return null; }
        if (email.length() > 100) { aviso("El email no puede pasar de 100 caracteres."); return null; }
        if (rfc.length() > 13) { aviso("El RFC no puede pasar de 13 caracteres."); return null; }
        if (direccion.length() > 255) { aviso("La dirección no puede pasar de 255 caracteres."); return null; }

        cliente c = new cliente();
        c.setNombre(nombre);
        c.setTelefono(telefono);
        c.setEmail(email);
        c.setRfc(rfc);
        c.setDireccion(direccion);
        return c;
    }

    private String texto(Object o) {
        return o == null ? "" : o.toString();
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    private void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}