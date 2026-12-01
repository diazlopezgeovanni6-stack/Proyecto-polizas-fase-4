package dao;

import conexion.Conexion;
import entidades.poliza;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class polizaDAO {

    // Consulta base: une con vehiculo y usuario para poder mostrar sus datos en la tabla
    private static final String SELECT_BASE =
            "SELECT p.id_poliza, p.id_vehiculo, p.id_usuario, p.numero_poliza, p.tipo_cobertura, "
            + "p.fecha_inicio, p.fecha_fin, p.estado, "
            + "v.placas, v.marca, v.modelo, u.nombre AS nombre_usuario "
            + "FROM polizas p "
            + "JOIN vehiculo v ON v.id_vehiculo = p.id_vehiculo "
            + "JOIN usuario u ON u.id_usuario = p.id_usuario";

    // Convierte la fila actual del ResultSet en un objeto poliza
    private poliza mapear(ResultSet rs) throws SQLException {
        poliza p = new poliza();
        p.setIdPoliza(rs.getInt("id_poliza"));
        p.setIdVehiculo(rs.getInt("id_vehiculo"));
        p.setIdUsuario(rs.getInt("id_usuario"));
        p.setNumeroPoliza(rs.getString("numero_poliza"));
        p.setTipoCobertura(rs.getString("tipo_cobertura"));
        p.setFechaInicio(rs.getDate("fecha_inicio").toLocalDate());
        p.setFechaFin(rs.getDate("fecha_fin").toLocalDate());
        p.setEstado(rs.getString("estado")); // puede ser null
        p.setVehiculoDescripcion(rs.getString("placas") + " - "
                + rs.getString("marca") + " " + rs.getString("modelo"));
        p.setNombreUsuario(rs.getString("nombre_usuario"));
        return p;
    }

    // AGREGAR
    public boolean registrar(poliza p) {
        String sql = "INSERT INTO polizas (id_vehiculo, id_usuario, numero_poliza, tipo_cobertura, "
                + "fecha_inicio, fecha_fin, estado) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getIdVehiculo());
            ps.setInt(2, p.getIdUsuario());
            ps.setString(3, p.getNumeroPoliza());
            ps.setString(4, p.getTipoCobertura());
            ps.setDate(5, Date.valueOf(p.getFechaInicio()));
            ps.setDate(6, Date.valueOf(p.getFechaFin()));
            ps.setString(7, p.getEstado());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al registrar póliza: " + e.getMessage());
            return false;
        }
    }

    // SELECCIONAR (todas)
    public List<poliza> listar() {
        List<poliza> lista = new ArrayList<>();
        String sql = SELECT_BASE + " ORDER BY p.id_poliza";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar pólizas: " + e.getMessage());
        }
        return lista;
    }

    // CONSULTAR (por número, placas, nombre del usuario o estado)
    public List<poliza> buscar(String texto) {
        List<poliza> lista = new ArrayList<>();
        String sql = SELECT_BASE
                + " WHERE p.numero_poliza LIKE ? OR v.placas LIKE ? OR u.nombre LIKE ? OR p.estado LIKE ?"
                + " ORDER BY p.id_poliza";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String patron = "%" + texto + "%";
            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setString(3, patron);
            ps.setString(4, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar pólizas: " + e.getMessage());
        }
        return lista;
    }

    // ACTUALIZAR
    public boolean actualizar(poliza p) {
        String sql = "UPDATE polizas SET id_vehiculo=?, id_usuario=?, numero_poliza=?, tipo_cobertura=?, "
                + "fecha_inicio=?, fecha_fin=?, estado=? WHERE id_poliza=?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getIdVehiculo());
            ps.setInt(2, p.getIdUsuario());
            ps.setString(3, p.getNumeroPoliza());
            ps.setString(4, p.getTipoCobertura());
            ps.setDate(5, Date.valueOf(p.getFechaInicio()));
            ps.setDate(6, Date.valueOf(p.getFechaFin()));
            ps.setString(7, p.getEstado());
            ps.setInt(8, p.getIdPoliza());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar póliza: " + e.getMessage());
            return false;
        }
    }

    // ELIMINAR
    public boolean eliminar(int idPoliza) {
        String sql = "DELETE FROM polizas WHERE id_poliza=?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPoliza);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al eliminar póliza: " + e.getMessage());
            return false;
        }
    }

    // El número de póliza es único en la tabla. Sirve para avisar antes de intentar guardar.
    // idExcluir: al actualizar, la propia póliza no cuenta como duplicado (al agregar se pasa -1).
    public boolean existeNumero(String numero, int idExcluir) {
        String sql = "SELECT COUNT(*) FROM polizas WHERE numero_poliza = ? AND id_poliza <> ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, numero);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al verificar número de póliza: " + e.getMessage());
            return false;
        }
    }
}