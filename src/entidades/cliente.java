package entidades;

public class cliente {
    private int idCliente;
    private String nombre;
    private String telefono;
    private String email;
    private String rfc;
    private String direccion;

    public cliente() {}

    public cliente(int idCliente, String nombre, String telefono, String email, String rfc, String direccion) {
        this.idCliente = idCliente;
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
        this.rfc = rfc;
        this.direccion = direccion;
    }

    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRfc() { return rfc; }
    public void setRfc(String rfc) { this.rfc = rfc; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    // Lo que muestra un JComboBox al listar clientes
    @Override
    public String toString() {
        return nombre + " (ID " + idCliente + ")";
    }
}