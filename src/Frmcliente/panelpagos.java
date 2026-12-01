package Frmcliente;

import dao.pagodao;
import dao.polizaDAO;
import entidades.pago;
import entidades.poliza;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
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


public class panelpagos extends JPanel implements PanelCrud {

    private static final String FORMATO_FECHA = "dd/MM/yyyy";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern(FORMATO_FECHA);
    // Para leer lo que se escribe: acepta 5/3/2026 o 05/03/2026 y rechaza fechas que no existen (31/02/2026)
    private static final DateTimeFormatter PARSER =
            DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final BigDecimal MAXIMO = new BigDecimal("99999999.99"); // decimal(10,2)

    private final pagodao dao = new pagodao();
    private final polizaDAO polizaDao = new polizaDAO();

    private final JComboBox<poliza> cmbPoliza = new JComboBox<>();
    private final JTextField txtMonto = new JTextField();
    private final JTextField txtFecha = new JTextField();
    // Editable: ofrece los métodos más comunes, pero se puede escribir otro
    private final JComboBox<String> cmbMetodo = new JComboBox<>(new String[]{
        "Efectivo", "Tarjeta de crédito", "Tarjeta de débito", "Transferencia", "Depósito", "Cheque"});
    private final JTextField txtComprobante = new JTextField();
    private final JTextField txtBuscar = new JTextField(12);

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Póliza", "Monto", "Fecha", "Método", "Comprobante"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    // Pagos que muestra la tabla ahora (misma posición que las filas)
    private List<pago> listaActual = new ArrayList<>();

    // id del pago seleccionado en la tabla (-1 = ninguno)
    private int idSeleccionado = -1;

    public panelpagos() {
        cmbMetodo.setEditable(true);
        txtFecha.setToolTipText("Formato: día/mes/año, por ejemplo 22/11/2026");
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        add(crearParteSuperior(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);
        add(crearParteInferior(), BorderLayout.SOUTH);
    }

    // ---------- Construcción de la interfaz ----------


    private JPanel crearParteSuperior() {
        JPanel p = new JPanel(new BorderLayout());

        JLabel titulo = new JLabel("Pagos");
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        p.add(titulo, BorderLayout.WEST);

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton btnBuscar = new JButton("Buscar");
        busqueda.add(new JLabel("Póliza, método o comprobante:"));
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
            pago p = listaActual.get(fila);
            idSeleccionado = p.getIdPago();
            seleccionarPoliza(p.getIdPoliza());
            txtMonto.setText(p.getMonto().toPlainString());
            txtFecha.setText(p.getFechaPago().format(FMT));
            cmbMetodo.setSelectedItem(p.getMetodoPago());
            txtComprobante.setText(p.getComprobante() == null ? "" : p.getComprobante());
        });
        return new JScrollPane(tabla);
    }

    private JPanel crearParteInferior() {
        JPanel p = new JPanel(new BorderLayout(0, 8));

        JPanel form = new JPanel(new GridLayout(3, 4, 10, 6));
        form.add(new JLabel("Póliza *"));
        form.add(cmbPoliza);
        form.add(new JLabel("Monto *"));
        form.add(txtMonto);
        form.add(new JLabel("Fecha de pago *"));
        form.add(txtFecha);
        form.add(new JLabel("Método de pago *"));
        form.add(cmbMetodo);
        form.add(new JLabel("Comprobante"));
        form.add(txtComprobante);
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

    /** Recarga las pólizas del desplegable y todos los pagos. Ventana lo llama al mostrar el panel. */
    @Override
    public void cargarDatos() {
        cargarPolizas();
        cargarTabla(dao.listar());
    }

    private void agregar() {
        pago p = leerFormulario();
        if (p == null) {
            return;
        }
        if (dao.registrar(p)) {
            aviso("Pago agregado correctamente.");
            cargarDatos();
        } else {
            error("No se pudo agregar el pago. Revisa la consola.");
        }
    }

    private void actualizar() {
        if (idSeleccionado < 0) {
            aviso("Selecciona un pago de la tabla para actualizarlo.");
            return;
        }
        pago p = leerFormulario();
        if (p == null) {
            return;
        }
        p.setIdPago(idSeleccionado);
        if (dao.actualizar(p)) {
            aviso("Pago actualizado correctamente.");
            cargarDatos();
        } else {
            error("No se pudo actualizar el pago. Revisa la consola.");
        }
    }

    private void eliminar() {
        if (idSeleccionado < 0) {
            aviso("Selecciona un pago de la tabla para eliminarlo.");
            return;
        }
        int resp = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el pago seleccionado?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (resp != JOptionPane.YES_OPTION) {
            return;
        }
        if (dao.eliminar(idSeleccionado)) {
            aviso("Pago eliminado.");
            cargarDatos();
        } else {
            error("No se pudo eliminar el pago. Revisa la consola.");
        }
    }

    private void buscar() {
        String t = txtBuscar.getText().trim();
        List<pago> resultado = t.isEmpty() ? dao.listar() : dao.buscar(t);
        cargarTabla(resultado);
        if (resultado.isEmpty() && !t.isEmpty()) {
            aviso("Sin resultados para: " + t);
        }
    }

    private void limpiar() {
        if (cmbPoliza.getItemCount() > 0) {
            cmbPoliza.setSelectedIndex(0);
        }
        txtMonto.setText("");
        txtFecha.setText(LocalDate.now().format(FMT));
        cmbMetodo.setSelectedIndex(0);
        txtComprobante.setText("");
        tabla.clearSelection();
        idSeleccionado = -1;
    }

    // ---------- Apoyo ----------

    private void cargarPolizas() {
        cmbPoliza.removeAllItems();
        for (poliza p : polizaDao.listar()) {
            cmbPoliza.addItem(p); // se muestra con poliza.toString()
        }
    }

    /** Deja elegida en el desplegable a la póliza con ese id. */
    private void seleccionarPoliza(int idPoliza) {
        for (int i = 0; i < cmbPoliza.getItemCount(); i++) {
            if (cmbPoliza.getItemAt(i).getIdPoliza() == idPoliza) {
                cmbPoliza.setSelectedIndex(i);
                return;
            }
        }
    }

    private void cargarTabla(List<pago> lista) {
        listaActual = lista;
        modelo.setRowCount(0);
        limpiar();
        for (pago p : lista) {
            modelo.addRow(new Object[]{
                p.getIdPago(), p.getNumeroPoliza(),
                String.format(Locale.US, "$%,.2f", p.getMonto()),
                p.getFechaPago().format(FMT), p.getMetodoPago(), p.getComprobante()
            });
        }
    }


    /** Valida el formulario y arma el objeto pago; devuelve null si hay un error. */
    private pago leerFormulario() {
        poliza pol = (poliza) cmbPoliza.getSelectedItem();
        String montoTxt = txtMonto.getText().trim();
        Object metodoSel = cmbMetodo.getSelectedItem();
        String metodo = metodoSel == null ? "" : metodoSel.toString().trim();
        String comprobante = txtComprobante.getText().trim();

        if (pol == null) {
            aviso("Primero registra al menos una póliza para poder asignarle el pago.");
            return null;
        }
        if (montoTxt.isEmpty() || metodo.isEmpty()) {
            aviso("Póliza, monto, fecha y método de pago son obligatorios.");
            return null;
        }
        if (metodo.length() > 50) {
            aviso("El método de pago no puede pasar de 50 caracteres.");
            return null;
        }
        if (comprobante.length() > 255) {
            aviso("El comprobante no puede pasar de 255 caracteres.");
            return null;
        }

        BigDecimal monto;
        try {
            monto = new BigDecimal(montoTxt);
        } catch (NumberFormatException ex) {
            aviso("El monto debe ser un número (ejemplo: 1500.50).");
            return null;
        }
        if (monto.signum() <= 0) {
            aviso("El monto debe ser mayor que cero.");
            return null;
        }
        if (monto.scale() > 2) {
            aviso("El monto admite máximo 2 decimales.");
            return null;
        }
        if (monto.compareTo(MAXIMO) > 0) {
            aviso("El monto es demasiado grande (máximo 99,999,999.99).");
            return null;
        }

        LocalDate fecha = leerFecha(txtFecha, "de pago");
        if (fecha == null) {
            return null;
        }

        pago p = new pago();
        p.setIdPoliza(pol.getIdPoliza());
        p.setMonto(monto);
        p.setFechaPago(fecha);
        p.setMetodoPago(metodo);
        p.setComprobante(comprobante);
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