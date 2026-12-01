package Frmcliente;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Ventana principal: solo arma el menú y cambia de pantalla.
 * No se conecta a la base de datos; cada pantalla (Panel...) habla con su DAO.
 */
public class Ventana extends JFrame {

    private static final String CARD_BIENVENIDA = "bienvenida";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel panelCentro = new JPanel(cardLayout);
    private final JMenu menuBD = new JMenu("Base de Datos");

    // Pantallas de CRUD registradas: nombre de la tabla -> su panel
    private final Map<String, PanelCrud> paneles = new LinkedHashMap<>();

    public Ventana() {
        setTitle("Sistema de Gestión");
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ---------- Menú ----------
        JMenuBar menuBar = new JMenuBar();
        JMenu menuArchivo = new JMenu("Archivo");
        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.addActionListener(e -> System.exit(0));
        menuArchivo.add(itemSalir);

        menuBar.add(menuArchivo);
        menuBar.add(menuBD);
        setJMenuBar(menuBar);

        // ---------- Barra superior ----------
        JPanel panelArriba = new JPanel();
        panelArriba.setBackground(new Color(20, 120, 50));
        JLabel lblTitulo = new JLabel("Sistema de Gestión ...");
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 16));
        panelArriba.add(lblTitulo);
        add(panelArriba, BorderLayout.NORTH);

        // ---------- Panel izquierdo ----------
        JPanel panelIzq = new JPanel();
        panelIzq.setPreferredSize(new Dimension(170, 0));
        panelIzq.setBackground(new Color(245, 247, 250));
        panelIzq.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(210, 215, 220)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        panelIzq.add(new JLabel("Panel izquierdo"));
        add(panelIzq, BorderLayout.WEST);

        // ---------- Panel derecho ----------
        JPanel panelDer = new JPanel();
        panelDer.setPreferredSize(new Dimension(170, 0));
        panelDer.setBackground(new Color(245, 247, 250));
        panelDer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(210, 215, 220)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        panelDer.add(new JLabel("Panel derecho"));
        add(panelDer, BorderLayout.EAST);

        // ---------- Centro (CardLayout) ----------
        panelCentro.add(crearTarjetaBienvenida(), CARD_BIENVENIDA);

        // Una línea por pantalla: cada una se agrega al centro y al menú "Base de Datos"
        registrarPanel("cliente", new PanelClientes());
        registrarPanel("cobertura", new PanelCobertura());
        registrarPanel("pago", new panelpagos());
        registrarPanel("poliza_cobertura", new PanelPolizaCobertura());
        registrarPanel("polizas", new panelpolizas());
        registrarPanel("usuario", new PanelUsuarios());
        registrarPanel("vehiculo", new PanelVehiculos());

        add(panelCentro, BorderLayout.CENTER);
        cardLayout.show(panelCentro, CARD_BIENVENIDA);
    }

    /** Agrega la pantalla al centro y crea su ítem en el menú "Base de Datos". */
    private <T extends JPanel & PanelCrud> void registrarPanel(String nombre, T panel) {
        panelCentro.add(panel, nombre);
        paneles.put(nombre, panel);

        JMenuItem item = new JMenuItem(nombre);
        item.addActionListener(e -> mostrarPanel(nombre));
        menuBD.add(item);
    }

    private JPanel crearTarjetaBienvenida() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(238, 238, 238));
        JLabel lbl = new JLabel("Welcome to Java ...", SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 18));
        p.add(lbl, BorderLayout.CENTER);
        return p;
    }

    /** Recarga los datos de la pantalla y la muestra. */
    private void mostrarPanel(String nombre) {
        paneles.get(nombre).cargarDatos();
        cardLayout.show(panelCentro, nombre);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Ventana().setVisible(true));
    }
}
