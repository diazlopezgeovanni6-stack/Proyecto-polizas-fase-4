package dao;

import conexion.Conexion;
import entidades.polizacobertura;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class polizacoberturadao {

    // Consulta base: une con polizas, vehiculo y cobertura para poder mostrar datos legibles
    private static final String SELECT_BASE =
            "SELECT pc.id_poliza, pc.id_cobertura, p.numero_poliza, v.placas, "
            + "c.nombre AS nombre_cobertura, c.costo_adicional "
            + "FROM poliza_cobertura pc "
            + "JOIN polizas p ON p.id_poliza = pc.id_poliza "
            + "JOIN vehiculo v ON v.id_vehiculo = p.id_vehiculo "
            + "JOIN cobertura c ON c.id_cobertura = pc.id_cobertura";

    // Convierte la fila actual del ResultSet en un objeto polizacobertura
    private polizacobertura mapear(ResultSet rs) throws SQLException {
        polizacobertura pc = new polizacobertura();
        pc.setIdPoliza(rs.getInt("id_poliza"));
        pc.setIdCobertura(rs.getInt("id_cobertura"));
        pc.setPolizaDescripcion(rs.getString("numero_poliza") + " - " + rs.getString("placas"));
        pc.setNombreCobertura(rs.getString("nombre_cobertura"));
        pc.setCostoAdicional(rs.getBigDecimal("costo_adicional")); // null si es NULL
        return pc;
    }

    // ASIGNAR una cobertura a una póliza
    public boolean registrar(int idPoliza, int idCobertura) {
        String sql = "INSERT INTO poliza_cobertura (id_poliza, id_cobertura) VALUES (?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPoliza);
            ps.setInt(2, idCobertura);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al asignar cobertura: " + e.getMessage());
            return false;
        }
    }

    // SELECCIONAR (todas las asignaciones)
    public List<polizacobertura> listar() {
        List<polizacobertura> lista = new ArrayList<>();
        String sql = SELECT_BASE + " ORDER BY p.numero_poliza, c.nombre";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar coberturas de pólizas: " + e.getMessage());
        }
        return lista;
    }

    // CONSULTAR (por número de póliza, placas o nombre de la cobertura)
    public List<polizacobertura> buscar(String texto) {
        List<polizacobertura> lista = new ArrayList<>();
        String sql = SELECT_BASE
                + " WHERE p.numero_poliza LIKE ? OR v.placas LIKE ? OR c.nombre LIKE ?"
                + " ORDER BY p.numero_poliza, c.nombre";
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
            System.out.println("Error al buscar coberturas de pólizas: " + e.getMessage());
        }
        return lista;
    }

    // QUITAR una cobertura de una póliza (la llave de la fila es el par de ids)
    public boolean eliminar(int idPoliza, int idCobertura) {
        String sql = "DELETE FROM poliza_cobertura WHERE id_poliza=? AND id_cobertura=?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPoliza);
            ps.setInt(2, idCobertura);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al quitar cobertura: " + e.getMessage());
            return false;
        }
    }

    // El par (póliza, cobertura) es la llave primaria: no se puede asignar dos veces.
    // Sirve para avisar antes de intentar guardar.
    public boolean existe(int idPoliza, int idCobertura) {
        String sql = "SELECT COUNT(*) FROM poliza_cobertura WHERE id_poliza = ? AND id_cobertura = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPoliza);
            ps.setInt(2, idCobertura);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al verificar asignación: " + e.getMessage());
            return false;
        }
    }
}