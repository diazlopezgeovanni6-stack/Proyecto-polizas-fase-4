package entidades;

import java.math.BigDecimal;

/**
 * Una fila de poliza_cobertura: indica que una cobertura está asignada a una póliza.
 * La tabla solo guarda el par (id_poliza, id_cobertura); lo demás es para mostrar en pantalla.
 */
public class polizacobertura {
    private int idPoliza;
    private int idCobertura;

    // Solo para mostrar en la tabla (vienen de JOINs, no son columnas de poliza_cobertura)
    private String polizaDescripcion;   // número de póliza - placas
    private String nombreCobertura;
    private BigDecimal costoAdicional;  // puede ser null

    public polizacobertura() {}

    public int getIdPoliza() { return idPoliza; }
    public void setIdPoliza(int idPoliza) { this.idPoliza = idPoliza; }

    public int getIdCobertura() { return idCobertura; }
    public void setIdCobertura(int idCobertura) { this.idCobertura = idCobertura; }

    public String getPolizaDescripcion() { return polizaDescripcion; }
    public void setPolizaDescripcion(String polizaDescripcion) { this.polizaDescripcion = polizaDescripcion; }

    public String getNombreCobertura() { return nombreCobertura; }
    public void setNombreCobertura(String nombreCobertura) { this.nombreCobertura = nombreCobertura; }

    public BigDecimal getCostoAdicional() { return costoAdicional; }
    public void setCostoAdicional(BigDecimal costoAdicional) { this.costoAdicional = costoAdicional; }
}
