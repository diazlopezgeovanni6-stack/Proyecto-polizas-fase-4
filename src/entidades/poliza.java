package entidades;

import java.time.LocalDate;

public class poliza {
    private int idPoliza;
    private int idVehiculo;          // llave foránea hacia vehiculo
    private int idUsuario;           // llave foránea hacia usuario
    private String numeroPoliza;
    private String tipoCobertura;    // AMPLIA, LIMITADA o DANOS_A_TERCEROS
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String estado;           // ACTIVA, VENCIDA o CANCELADA

    // Solo para mostrar en la tabla (vienen de JOINs, no son columnas de polizas)
    private String vehiculoDescripcion;
    private String nombreUsuario;

    public poliza() {}

    public int getIdPoliza() { return idPoliza; }
    public void setIdPoliza(int idPoliza) { this.idPoliza = idPoliza; }

    public int getIdVehiculo() { return idVehiculo; }
    public void setIdVehiculo(int idVehiculo) { this.idVehiculo = idVehiculo; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getNumeroPoliza() { return numeroPoliza; }
    public void setNumeroPoliza(String numeroPoliza) { this.numeroPoliza = numeroPoliza; }

    public String getTipoCobertura() { return tipoCobertura; }
    public void setTipoCobertura(String tipoCobertura) { this.tipoCobertura = tipoCobertura; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getVehiculoDescripcion() { return vehiculoDescripcion; }
    public void setVehiculoDescripcion(String vehiculoDescripcion) { this.vehiculoDescripcion = vehiculoDescripcion; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    // Lo que muestra un JComboBox al listar pólizas
    @Override
    public String toString() {
        return numeroPoliza + " - " + vehiculoDescripcion;
    }
}