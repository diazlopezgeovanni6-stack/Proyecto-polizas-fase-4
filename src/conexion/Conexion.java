package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
        
public class Conexion {

    private static final String URL = "jdbc:mysql://localhost:3306/gestion_polizas";
    private static final String USER = "root"; 
    private static final String PASSWORD = ""; 

    public static Connection getConexion() {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("¡Conexión exitosa a la base de datos gestion_polizas!");
        } catch (ClassNotFoundException e) {
            System.out.println("Error: No se encontró el Driver de MySQL. " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error de conexión a la BD: " + e.getMessage());
        }
        return con;
    }

    public static void main(String[] args) {
        Connection test = getConexion();
        if (test != null) {
            try {
                test.close();
                System.out.println("Conexión cerrada correctamente.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}