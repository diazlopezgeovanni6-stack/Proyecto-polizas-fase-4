package entidades;

public class usuario {
    private int idUsuario;
    private String nombre;
    private String username;
    private String rol;       // ADMINISTRADOR, VENDEDOR u OPERATIVO
    private boolean estado;   // true = activo, false = inactivo

    public usuario() {}

    public usuario(int idUsuario, String nombre, String username, String rol, boolean estado) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.username = username;
        this.rol = rol;
        this.estado = estado;
    }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }

    // Lo que muestra un JComboBox al listar usuarios
    @Override
    public String toString() {
        return nombre + " (" + username + ")";
    }
}
