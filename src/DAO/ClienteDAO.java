package dao;

import conexion.Conexion;
import entidades.cliente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    // Convierte la fila actual del ResultSet en un objeto cliente
    private cliente mapear(ResultSet rs) throws SQLException {
        cliente c = new cliente();
        c.setIdCliente(rs.getInt("id_cliente"));
        c.setNombre(rs.getString("nombre"));
        c.setTelefono(rs.getString("telefono"));
        c.setEmail(rs.getString("email"));
        c.setRfc(rs.getString("rfc"));
        c.setDireccion(rs.getString("direccion"));
        return c;
    }

    // Los campos opcionales (email, rfc, direccion) se guardan como NULL si vienen vacíos
    private String nullSiVacio(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    // AGREGAR
    public boolean registrar(cliente cliente) {
        String sql = "INSERT INTO cliente (nombre, telefono, email, rfc, direccion) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, nullSiVacio(cliente.getEmail()));
            ps.setString(4, nullSiVacio(cliente.getRfc()));
            ps.setString(5, nullSiVacio(cliente.getDireccion()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al registrar: " + e.getMessage());
            return false;
        }
    }

    // SELECCIONAR (todos)
    public List<cliente> listar() {
        List<cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM cliente";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar: " + e.getMessage());
        }
        return lista;
    }

    // CONSULTAR (por nombre, RFC o teléfono)
    public List<cliente> buscar(String texto) {
        List<cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM cliente WHERE nombre LIKE ? OR rfc LIKE ? OR telefono LIKE ?";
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
            System.out.println("Error al buscar: " + e.getMessage());
        }
        return lista;
    }

    // ACTUALIZAR
    public boolean actualizar(cliente cliente) {
        String sql = "UPDATE cliente SET nombre=?, telefono=?, email=?, rfc=?, direccion=? WHERE id_cliente=?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, nullSiVacio(cliente.getEmail()));
            ps.setString(4, nullSiVacio(cliente.getRfc()));
            ps.setString(5, nullSiVacio(cliente.getDireccion()));
            ps.setInt(6, cliente.getIdCliente());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar: " + e.getMessage());
            return false;
        }
    }

    // ELIMINAR
    public boolean eliminar(int idCliente) {
        String sql = "DELETE FROM cliente WHERE id_cliente=?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al eliminar: " + e.getMessage());
            return false;
        }
    }
}