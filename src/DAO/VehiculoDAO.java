package dao;

import conexion.Conexion;
import entidades.vehiculo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAO {

    // Consulta base: une con cliente para poder mostrar el nombre del dueño
    private static final String SELECT_BASE =
            "SELECT v.id_vehiculo, v.id_cliente, v.placas, v.marca, v.modelo, v.anio, "
            + "c.nombre AS nombre_cliente "
            + "FROM vehiculo v JOIN cliente c ON c.id_cliente = v.id_cliente";

    // Convierte la fila actual del ResultSet en un objeto vehiculo
    private vehiculo mapear(ResultSet rs) throws SQLException {
        vehiculo v = new vehiculo();
        v.setIdVehiculo(rs.getInt("id_vehiculo"));
        v.setIdCliente(rs.getInt("id_cliente"));
        v.setPlacas(rs.getString("placas"));
        v.setMarca(rs.getString("marca"));
        v.setModelo(rs.getString("modelo"));
        v.setAnio(rs.getInt("anio"));
        v.setNombreCliente(rs.getString("nombre_cliente"));
        return v;
    }

    // AGREGAR
    public boolean registrar(vehiculo v) {
        String sql = "INSERT INTO vehiculo (id_cliente, placas, marca, modelo, anio) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, v.getIdCliente());
            ps.setString(2, v.getPlacas());
            ps.setString(3, v.getMarca());
            ps.setString(4, v.getModelo());
            ps.setInt(5, v.getAnio());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al registrar vehículo: " + e.getMessage());
            return false;
        }
    }

    // SELECCIONAR (todos)
    public List<vehiculo> listar() {
        List<vehiculo> lista = new ArrayList<>();
        String sql = SELECT_BASE + " ORDER BY v.id_vehiculo";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar vehículos: " + e.getMessage());
        }
        return lista;
    }

    // CONSULTAR (por placas, marca, modelo o nombre del cliente)
    public List<vehiculo> buscar(String texto) {
        List<vehiculo> lista = new ArrayList<>();
        String sql = SELECT_BASE
                + " WHERE v.placas LIKE ? OR v.marca LIKE ? OR v.modelo LIKE ? OR c.nombre LIKE ?"
                + " ORDER BY v.id_vehiculo";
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
            System.out.println("Error al buscar vehículos: " + e.getMessage());
        }
        return lista;
    }

    // ACTUALIZAR
    public boolean actualizar(vehiculo v) {
        String sql = "UPDATE vehiculo SET id_cliente=?, placas=?, marca=?, modelo=?, anio=? WHERE id_vehiculo=?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, v.getIdCliente());
            ps.setString(2, v.getPlacas());
            ps.setString(3, v.getMarca());
            ps.setString(4, v.getModelo());
            ps.setInt(5, v.getAnio());
            ps.setInt(6, v.getIdVehiculo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar vehículo: " + e.getMessage());
            return false;
        }
    }

    // ELIMINAR
    public boolean eliminar(int idVehiculo) {
        String sql = "DELETE FROM vehiculo WHERE id_vehiculo=?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVehiculo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al eliminar vehículo: " + e.getMessage());
            return false;
        }
    }

    // Las placas son únicas en la tabla. Sirve para avisar antes de intentar guardar.
    // idExcluir: al actualizar, el propio vehículo no cuenta como duplicado (al agregar se pasa -1).
    public boolean existePlacas(String placas, int idExcluir) {
        String sql = "SELECT COUNT(*) FROM vehiculo WHERE placas = ? AND id_vehiculo <> ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, placas);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al verificar placas: " + e.getMessage());
            return false;
        }
    }
}