package dao;

import conexion.Conexion;
import entidades.cobertura;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class coberturadao {

    // Convierte la fila actual del ResultSet en un objeto cobertura
    private cobertura mapear(ResultSet rs) throws SQLException {
        cobertura c = new cobertura();
        c.setIdCobertura(rs.getInt("id_cobertura"));
        c.setNombre(rs.getString("nombre"));
        c.setDescripcion(rs.getString("descripcion"));
        c.setCostoAdicional(rs.getBigDecimal("costo_adicional")); // null si es NULL
        return c;
    }

    // La descripción es opcional: vacía se guarda como NULL
    private String nullSiVacio(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    // AGREGAR
    public boolean registrar(cobertura c) {
        String sql = "INSERT INTO cobertura (nombre, descripcion, costo_adicional) VALUES (?, ?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, nullSiVacio(c.getDescripcion()));
            ps.setBigDecimal(3, c.getCostoAdicional());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al registrar cobertura: " + e.getMessage());
            return false;
        }
    }

    // SELECCIONAR (todas)
    public List<cobertura> listar() {
        List<cobertura> lista = new ArrayList<>();
        String sql = "SELECT * FROM cobertura";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar coberturas: " + e.getMessage());
        }
        return lista;
    }

    // CONSULTAR (por nombre o descripción)
    public List<cobertura> buscar(String texto) {
        List<cobertura> lista = new ArrayList<>();
        String sql = "SELECT * FROM cobertura WHERE nombre LIKE ? OR descripcion LIKE ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String patron = "%" + texto + "%";
            ps.setString(1, patron);
            ps.setString(2, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar coberturas: " + e.getMessage());
        }
        return lista;
    }

    // ACTUALIZAR
    public boolean actualizar(cobertura c) {
        String sql = "UPDATE cobertura SET nombre=?, descripcion=?, costo_adicional=? WHERE id_cobertura=?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, nullSiVacio(c.getDescripcion()));
            ps.setBigDecimal(3, c.getCostoAdicional());
            ps.setInt(4, c.getIdCobertura());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar cobertura: " + e.getMessage());
            return false;
        }
    }

    // ELIMINAR
    public boolean eliminar(int idCobertura) {
        String sql = "DELETE FROM cobertura WHERE id_cobertura=?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCobertura);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al eliminar cobertura: " + e.getMessage());
            return false;
        }
    }
}