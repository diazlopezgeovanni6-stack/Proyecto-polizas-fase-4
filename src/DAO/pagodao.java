package dao;

import conexion.Conexion;
import entidades.pago;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class pagodao {

    // Consulta base: une con polizas para poder mostrar el número de póliza
    private static final String SELECT_BASE =
            "SELECT pg.id_pago, pg.id_poliza, pg.monto, pg.fecha_pago, pg.metodo_pago, "
            + "pg.comprobante, p.numero_poliza "
            + "FROM pago pg JOIN polizas p ON p.id_poliza = pg.id_poliza";

    // Convierte la fila actual del ResultSet en un objeto pago
    private pago mapear(ResultSet rs) throws SQLException {
        pago p = new pago();
        p.setIdPago(rs.getInt("id_pago"));
        p.setIdPoliza(rs.getInt("id_poliza"));
        p.setMonto(rs.getBigDecimal("monto"));
        p.setFechaPago(rs.getDate("fecha_pago").toLocalDate());
        p.setMetodoPago(rs.getString("metodo_pago"));
        p.setComprobante(rs.getString("comprobante")); // puede ser null
        p.setNumeroPoliza(rs.getString("numero_poliza"));
        return p;
    }

    // El comprobante es opcional: vacío se guarda como NULL
    private String nullSiVacio(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    // AGREGAR
    public boolean registrar(pago p) {
        String sql = "INSERT INTO pago (id_poliza, monto, fecha_pago, metodo_pago, comprobante) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getIdPoliza());
            ps.setBigDecimal(2, p.getMonto());
            ps.setDate(3, Date.valueOf(p.getFechaPago()));
            ps.setString(4, p.getMetodoPago());
            ps.setString(5, nullSiVacio(p.getComprobante()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al registrar pago: " + e.getMessage());
            return false;
        }
    }

    // SELECCIONAR (todos)
    public List<pago> listar() {
        List<pago> lista = new ArrayList<>();
        String sql = SELECT_BASE + " ORDER BY pg.id_pago";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar pagos: " + e.getMessage());
        }
        return lista;
    }

    // CONSULTAR (por número de póliza, método de pago o comprobante)
    public List<pago> buscar(String texto) {
        List<pago> lista = new ArrayList<>();
        String sql = SELECT_BASE
                + " WHERE p.numero_poliza LIKE ? OR pg.metodo_pago LIKE ? OR pg.comprobante LIKE ?"
                + " ORDER BY pg.id_pago";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String patron = "%" + texto + "%";
            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setString(3, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar pagos: " + e.getMessage());
        }
        return lista;
    }

    // ACTUALIZAR
    public boolean actualizar(pago p) {
        String sql = "UPDATE pago SET id_poliza=?, monto=?, fecha_pago=?, metodo_pago=?, comprobante=? "
                + "WHERE id_pago=?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getIdPoliza());
            ps.setBigDecimal(2, p.getMonto());
            ps.setDate(3, Date.valueOf(p.getFechaPago()));
            ps.setString(4, p.getMetodoPago());
            ps.setString(5, nullSiVacio(p.getComprobante()));
            ps.setInt(6, p.getIdPago());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar pago: " + e.getMessage());
            return false;
        }
    }

    // ELIMINAR
    public boolean eliminar(int idPago) {
        String sql = "DELETE FROM pago WHERE id_pago=?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPago);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al eliminar pago: " + e.getMessage());
            return false;
        }
    }
}
