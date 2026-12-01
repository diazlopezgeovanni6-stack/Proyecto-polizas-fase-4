package Frmcliente;

import dao.coberturadao;
import dao.polizacoberturadao;
import dao.polizaDAO;
import entidades.cobertura;
import entidades.poliza;
import entidades.polizacobertura;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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
 * Pantalla para asignar coberturas a las pólizas (tabla intermedia poliza_cobertura).
 * No lleva "Actualizar": la tabla solo guarda el par (póliza, cobertura), así que
 * una asignación se agrega o se quita.
 * Solo se encarga de lo visual; el SQL vive en PolizaCoberturadao, Polizadao y Coberturadao.
 */
public class PanelPolizaCobertura extends JPanel implements PanelCrud {

    private final polizacoberturadao dao = new polizacoberturadao();
    private final polizaDAO polizaDao = new polizaDAO();
    private final coberturadao coberturaDao = new coberturadao();

    private final JComboBox<poliza> cmbPoliza = new JComboBox<>();
    private final JComboBox<cobertura> cmbCobertura = new JComboBox<>();
    private final JTextField txtBuscar = new JTextField(20);

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Póliza", "Cobertura", "Costo adicional"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    // Asignaciones que muestra la tabla ahora (misma posición que las filas)
    private List<polizacobertura> listaActual = new ArrayList<>();

    public PanelPolizaCobertura() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        add(crearParteSuperior(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);
        add(crearParteInferior(), BorderLayout.SOUTH);
    }

    // ---------- Construcción de la interfaz ----------

    private JPanel crearParteSuperior() {
        JPanel p = new JPanel(new BorderLayout());

        JLabel titulo = new JLabel("Coberturas de las pólizas");
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        p.add(titulo, BorderLayout.WEST);

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton btnBuscar = new JButton("Buscar");
        busqueda.add(new JLabel("Póliza, placas o cobertura:"));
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

        // Al seleccionar una fila, sus datos pasan a los desplegables
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int fila = tabla.getSelectedRow();
            if (fila < 0 || fila >= listaActual.size()) {
                return;
            }
            polizacobertura pc = listaActual.get(fila);
            seleccionarPoliza(pc.getIdPoliza());
            seleccionarCobertura(pc.getIdCobertura());
        });
        return new JScrollPane(tabla);
    }

    private JPanel crearParteInferior() {
        JPanel p = new JPanel(new BorderLayout(0, 8));

        JPanel form = new JPanel(new GridLayout(1, 4, 10, 8));
        form.add(new JLabel("Póliza *"));
        form.add(cmbPoliza);
        form.add(new JLabel("Cobertura *"));
        form.add(cmbCobertura);
        p.add(form, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton btnAsignar = new JButton("Asignar");
        JButton btnQuitar = new JButton("Quitar");
        JButton btnLimpiar = new JButton("Limpiar");
        botones.add(btnAsignar);
        botones.add(btnQuitar);
        botones.add(btnLimpiar);
        p.add(botones, BorderLayout.SOUTH);

        btnAsignar.addActionListener(e -> asignar());
        btnQuitar.addActionListener(e -> quitar());
        btnLimpiar.addActionListener(e -> limpiar());
        return p;
    }

    // ---------- Operaciones ----------

    /** Recarga los desplegables y todas las asignaciones. Ventana lo llama al mostrar el panel. */
    @Override
    public void cargarDatos() {
        cargarDesplegables();
        cargarTabla(dao.listar());
    }

    private void asignar() {
        poliza pol = (poliza) cmbPoliza.getSelectedItem();
        cobertura cob = (cobertura) cmbCobertura.getSelectedItem();

        if (pol == null || cob == null) {
            aviso("Primero registra al menos una póliza y una cobertura.");
            return;
        }
        if (dao.existe(pol.getIdPoliza(), cob.getIdCobertura())) {
            aviso("La cobertura \"" + cob.getNombre() + "\" ya está asignada a esa póliza.");
            return;
        }
        if (dao.registrar(pol.getIdPoliza(), cob.getIdCobertura())) {
            aviso("Cobertura asignada correctamente.");
            int idPoliza = pol.getIdPoliza();
            cargarDatos();
            seleccionarPoliza(idPoliza); // deja la misma póliza para asignarle más coberturas
        } else {
            error("No se pudo asignar la cobertura. Revisa la consola.");
        }
    }

    private void quitar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= listaActual.size()) {
            aviso("Selecciona en la tabla la cobertura que quieres quitar.");
            return;
        }
        polizacobertura pc = listaActual.get(fila);
        int resp = JOptionPane.showConfirmDialog(this,
                "¿Quitar la cobertura \"" + pc.getNombreCobertura() + "\"\n"
                + "de la póliza \"" + pc.getPolizaDescripcion() + "\"?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (resp != JOptionPane.YES_OPTION) {
            return;
        }
        if (dao.eliminar(pc.getIdPoliza(), pc.getIdCobertura())) {
            aviso("Cobertura quitada de la póliza.");
            cargarDatos();
        } else {
            error("No se pudo quitar la cobertura. Revisa la consola.");
        }
    }

    private void buscar() {
        String t = txtBuscar.getText().trim();
        List<polizacobertura> resultado = t.isEmpty() ? dao.listar() : dao.buscar(t);
        cargarTabla(resultado);
        if (resultado.isEmpty() && !t.isEmpty()) {
            aviso("Sin resultados para: " + t);
        }
    }

    private void limpiar() {
        if (cmbPoliza.getItemCount() > 0) {
            cmbPoliza.setSelectedIndex(0);
        }
        if (cmbCobertura.getItemCount() > 0) {
            cmbCobertura.setSelectedIndex(0);
        }
        tabla.clearSelection();
    }

    // ---------- Apoyo ----------

    private void cargarDesplegables() {
        cmbPoliza.removeAllItems();
        for (poliza p : polizaDao.listar()) {
            cmbPoliza.addItem(p); // se muestra con poliza.toString()
        }
        cmbCobertura.removeAllItems();
        for (cobertura c : coberturaDao.listar()) {
            cmbCobertura.addItem(c); // se muestra con cobertura.toString()
        }
    }

    private void seleccionarPoliza(int idPoliza) {
        for (int i = 0; i < cmbPoliza.getItemCount(); i++) {
            if (cmbPoliza.getItemAt(i).getIdPoliza() == idPoliza) {
                cmbPoliza.setSelectedIndex(i);
                return;
            }
        }
    }

    private void seleccionarCobertura(int idCobertura) {
        for (int i = 0; i < cmbCobertura.getItemCount(); i++) {
            if (cmbCobertura.getItemAt(i).getIdCobertura() == idCobertura) {
                cmbCobertura.setSelectedIndex(i);
                return;
            }
        }
    }

    private void cargarTabla(List<polizacobertura> lista) {
        listaActual = lista;
        modelo.setRowCount(0);
        limpiar();
        for (polizacobertura pc : lista) {
            modelo.addRow(new Object[]{
                pc.getPolizaDescripcion(),
                pc.getNombreCobertura(),
                pc.getCostoAdicional() == null ? "" : String.format(Locale.US, "$%,.2f", pc.getCostoAdicional())
            });
        }
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    private void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
