package Frmcliente;

import dao.coberturadao;
import entidades.cobertura;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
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
 * Pantalla del CRUD de coberturas: formulario + tabla + botones.
 * Solo se encarga de lo visual; el SQL vive en Coberturadao.
 */
public class PanelCobertura extends JPanel implements PanelCrud {

    private static final BigDecimal MAXIMO = new BigDecimal("99999999.99"); // decimal(10,2)

    private final coberturadao dao = new coberturadao();

    private final JTextField txtNombre = new JTextField();
    private final JTextField txtDescripcion = new JTextField();
    private final JTextField txtCosto = new JTextField();
    private final JTextField txtBuscar = new JTextField(20);

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Nombre", "Descripción", "Costo adicional"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    // id de la cobertura seleccionada en la tabla (-1 = ninguna)
    private int idSeleccionado = -1;

    public PanelCobertura() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        add(crearParteSuperior(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);
        add(crearParteInferior(), BorderLayout.SOUTH);
    }

    // ---------- Construcción de la interfaz ----------

    private JPanel crearParteSuperior() {
        JPanel p = new JPanel(new BorderLayout());

        JLabel titulo = new JLabel("Coberturas");
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        p.add(titulo, BorderLayout.WEST);

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton btnBuscar = new JButton("Buscar");
        busqueda.add(new JLabel("Nombre o descripción:"));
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
            txtDescripcion.setText(texto(modelo.getValueAt(fila, 2)));
            txtCosto.setText(texto(modelo.getValueAt(fila, 3)));
        });
        return new JScrollPane(tabla);
    }

    private JPanel crearParteInferior() {
        JPanel p = new JPanel(new BorderLayout(0, 8));

        JPanel form = new JPanel(new GridLayout(2, 4, 10, 8));
        form.add(new JLabel("Nombre *"));
        form.add(txtNombre);
        form.add(new JLabel("Costo adicional"));
        form.add(txtCosto);
        form.add(new JLabel("Descripción"));
        form.add(txtDescripcion);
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

    /** Recarga todas las coberturas. Ventana lo llama cada vez que muestra este panel. */
    @Override
    public void cargarDatos() {
        cargarTabla(dao.listar());
    }

    private void agregar() {
        cobertura c = leerFormulario();
        if (c == null) {
            return;
        }
        if (dao.registrar(c)) {
            aviso("Cobertura agregada correctamente.");
            cargarDatos();
        } else {
            error("No se pudo agregar la cobertura. Revisa la consola.");
        }
    }

    private void actualizar() {
        if (idSeleccionado < 0) {
            aviso("Selecciona una cobertura de la tabla para actualizarla.");
            return;
        }
        cobertura c = leerFormulario();
        if (c == null) {
            return;
        }
        c.setIdCobertura(idSeleccionado);
        if (dao.actualizar(c)) {
            aviso("Cobertura actualizada correctamente.");
            cargarDatos();
        } else {
            error("No se pudo actualizar la cobertura. Revisa la consola.");
        }
    }

    private void eliminar() {
        if (idSeleccionado < 0) {
            aviso("Selecciona una cobertura de la tabla para eliminarla.");
            return;
        }
        int resp = JOptionPane.showConfirmDialog(this,
                "¿Eliminar la cobertura \"" + txtNombre.getText() + "\"?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (resp != JOptionPane.YES_OPTION) {
            return;
        }
        if (dao.eliminar(idSeleccionado)) {
            aviso("Cobertura eliminada.");
            cargarDatos();
        } else {
            error("No se pudo eliminar. Es probable que la cobertura\n"
                    + "esté asignada a una o más pólizas.");
        }
    }

    private void buscar() {
        String t = txtBuscar.getText().trim();
        List<cobertura> resultado = t.isEmpty() ? dao.listar() : dao.buscar(t);
        cargarTabla(resultado);
        if (resultado.isEmpty() && !t.isEmpty()) {
            aviso("Sin resultados para: " + t);
        }
    }

    private void limpiar() {
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtCosto.setText("");
        tabla.clearSelection();
        idSeleccionado = -1;
    }

    // ---------- Apoyo ----------

    private void cargarTabla(List<cobertura> lista) {
        modelo.setRowCount(0);
        limpiar();
        for (cobertura c : lista) {
            modelo.addRow(new Object[]{
                c.getIdCobertura(), c.getNombre(), c.getDescripcion(), c.getCostoAdicional()
            });
        }
    }

    /** Valida el formulario y arma el objeto cobertura; devuelve null si hay un error. */
    private cobertura leerFormulario() {
        String nombre = txtNombre.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        String costoTxt = txtCosto.getText().trim();

        if (nombre.isEmpty()) {
            aviso("El nombre es obligatorio.");
            return null;
        }
        if (nombre.length() > 100) {
            aviso("El nombre no puede pasar de 100 caracteres.");
            return null;
        }

        // El costo es opcional; si se escribe, debe ser un número válido
        BigDecimal costo = null;
        if (!costoTxt.isEmpty()) {
            try {
                costo = new BigDecimal(costoTxt);
            } catch (NumberFormatException ex) {
                aviso("El costo adicional debe ser un número (ejemplo: 1500.50).");
                return null;
            }
            if (costo.signum() < 0) {
                aviso("El costo adicional no puede ser negativo.");
                return null;
            }
            if (costo.scale() > 2) {
                aviso("El costo adicional admite máximo 2 decimales.");
                return null;
            }
            if (costo.compareTo(MAXIMO) > 0) {
                aviso("El costo adicional es demasiado grande (máximo 99,999,999.99).");
                return null;
            }
        }

        cobertura c = new cobertura();
        c.setNombre(nombre);
        c.setDescripcion(descripcion);
        c.setCostoAdicional(costo);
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