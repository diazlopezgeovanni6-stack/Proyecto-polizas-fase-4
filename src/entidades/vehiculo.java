package entidades;

public class vehiculo {
    private int idVehiculo;
    private int idCliente;       // llave foránea hacia cliente
    private String placas;
    private String marca;
    private String modelo;
    private int anio;

    // Solo para mostrar en la tabla (viene de un JOIN con cliente, no es columna de vehiculo)
    private String nombreCliente;

    public vehiculo() {}

    public vehiculo(int idVehiculo, int idCliente, String placas, String marca, String modelo, int anio) {
        this.idVehiculo = idVehiculo;
        this.idCliente = idCliente;
        this.placas = placas;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
    }

    public int getIdVehiculo() { return idVehiculo; }
    public void setIdVehiculo(int idVehiculo) { this.idVehiculo = idVehiculo; }

    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }

    public String getPlacas() { return placas; }
    public void setPlacas(String placas) { this.placas = placas; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public int getAnio() { return anio; }
    public void setAnio(int anio) { this.anio = anio; }

    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }

    // Lo que muestra un JComboBox al listar vehículos
    @Override
    public String toString() {
        return placas + " - " + marca + " " + modelo;
    }
}