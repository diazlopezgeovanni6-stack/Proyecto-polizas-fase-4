package Frmcliente;

import dao.usuarioDAO;
import entidades.usuario;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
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
 * Pantalla del CRUD de usuarios: formulario + tabla + botones.
 * Solo se encarga de lo visual; el SQL vive en Usuariodao.
 */
public class PanelUsuarios extends JPanel implements PanelCrud {

    private final usuarioDAO dao = new usuarioDAO();

    private final JTextField txtNombre = new JTextField();
    private final JTextField txtUsername = new JTextField();
    // Mismos valores que el enum de la columna "rol"
    private final JComboBox<String> cmbRol =
            new JComboBox<>(new String[]{"ADMINISTRADOR", "VENDEDOR", "OPERATIVO"});
    private final JCheckBox chkActivo = new JCheckBox("Activo", true);
    private final JTextField txtBuscar = new JTextField(20);

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Nombre", "Username", "Rol", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    // id del usuario seleccionado en la tabla (-1 = ninguno)
    private int idSeleccionado = -1;

    public PanelUsuarios() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        add(crearParteSuperior(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);
        add(crearParteInferior(), BorderLayout.SOUTH);
    }

    // ---------- Construcción de la interfaz ----------

    private JPanel crearParteSuperior() {
        JPanel p = new JPanel(new BorderLayout());

        JLabel titulo = new JLabel("Usuarios");
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        p.add(titulo, BorderLayout.WEST);

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton btnBuscar = new JButton("Buscar");
        busqueda.add(new JLabel("Nombre, username o rol:"));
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
            txtUsername.setText(texto(modelo.getValueAt(fila, 2)));
            cmbRol.setSelectedItem(modelo.getValueAt(fila, 3));
            chkActivo.setSelected("Activo".equals(modelo.getValueAt(fila, 4)));
        });
        return new JScrollPane(tabla);
    }

    private JPanel crearParteInferior() {
        JPanel p = new JPanel(new BorderLayout(0, 8));

        JPanel form = new JPanel(new GridLayout(2, 4, 10, 8));
        form.add(new JLabel("Nombre *"));
        form.add(txtNombre);
        form.add(new JLabel("Username *"));
        form.add(txtUsername);
        form.add(new JLabel("Rol *"));
        form.add(cmbRol);
        form.add(new JLabel("Estado"));
        form.add(chkActivo);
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

    /** Recarga todos los usuarios. Ventana lo llama cada vez que muestra este panel. */
    @Override
    public void cargarDatos() {
        cargarTabla(dao.listar());
    }

    private void agregar() {
        usuario u = leerFormulario(-1);
        if (u == null) {
            return;
        }
        if (dao.registrar(u)) {
            aviso("Usuario agregado correctamente.");
            cargarDatos();
        } else {
            error("No se pudo agregar el usuario. Revisa la consola.");
        }
    }

    private void actualizar() {
        if (idSeleccionado < 0) {
            aviso("Selecciona un usuario de la tabla para actualizarlo.");
            return;
        }
        usuario u = leerFormulario(idSeleccionado);
        if (u == null) {
            return;
        }
        u.setIdUsuario(idSeleccionado);
        if (dao.actualizar(u)) {
            aviso("Usuario actualizado correctamente.");
            cargarDatos();
        } else {
            error("No se pudo actualizar el usuario. Revisa la consola.");
        }
    }

    private void eliminar() {
        if (idSeleccionado < 0) {
            aviso("Selecciona un usuario de la tabla para eliminarlo.");
            return;
        }
        int resp = JOptionPane.showConfirmDialog(this,
                "¿Eliminar al usuario \"" + txtUsername.getText() + "\"?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (resp != JOptionPane.YES_OPTION) {
            return;
        }
        if (dao.eliminar(idSeleccionado)) {
            aviso("Usuario eliminado.");
            cargarDatos();
        } else {
            error("No se pudo eliminar. Es probable que el usuario\n"
                    + "tenga pólizas asociadas. Puedes marcarlo como inactivo.");
        }
    }

    private void buscar() {
        String t = txtBuscar.getText().trim();
        List<usuario> resultado = t.isEmpty() ? dao.listar() : dao.buscar(t);
        cargarTabla(resultado);
        if (resultado.isEmpty() && !t.isEmpty()) {
            aviso("Sin resultados para: " + t);
        }
    }

    private void limpiar() {
        txtNombre.setText("");
        txtUsername.setText("");
        cmbRol.setSelectedIndex(0);
        chkActivo.setSelected(true);
        tabla.clearSelection();
        idSeleccionado = -1;
    }

    // ---------- Apoyo ----------

    private void cargarTabla(List<usuario> lista) {
        modelo.setRowCount(0);
        limpiar();
        for (usuario u : lista) {
            modelo.addRow(new Object[]{
                u.getIdUsuario(), u.getNombre(), u.getUsername(), u.getRol(),
                u.isEstado() ? "Activo" : "Inactivo"
            });
        }
    }

    /**
     * Valida el formulario y arma el objeto usuario; devuelve null si hay un error.
     * idExcluir: id del usuario que se está editando (-1 al agregar), para no
     * contarlo como duplicado de su propio username.
     */
    private usuario leerFormulario(int idExcluir) {
        String nombre = txtNombre.getText().trim();
        String username = txtUsername.getText().trim();

        if (nombre.isEmpty() || username.isEmpty()) {
            aviso("Nombre y username son obligatorios.");
            return null;
        }
        // Límites según las columnas de la tabla
        if (nombre.length() > 100) { aviso("El nombre no puede pasar de 100 caracteres."); return null; }
        if (username.length() > 50) { aviso("El username no puede pasar de 50 caracteres."); return null; }
        if (dao.existeUsername(username, idExcluir)) {
            aviso("Ya existe un usuario con el username \"" + username + "\".");
            return null;
        }

        usuario u = new usuario();
        u.setNombre(nombre);
        u.setUsername(username);
        u.setRol((String) cmbRol.getSelectedItem());
        u.setEstado(chkActivo.isSelected());
        return u;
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
