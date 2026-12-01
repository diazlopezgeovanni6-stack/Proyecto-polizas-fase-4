package entidades;

import java.math.BigDecimal;

public class cobertura {
    private int idCobertura;
    private String nombre;
    private String descripcion;
    private BigDecimal costoAdicional; // decimal(10,2), puede ser NULL

    public cobertura() {}

    public cobertura(int idCobertura, String nombre, String descripcion, BigDecimal costoAdicional) {
        this.idCobertura = idCobertura;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.costoAdicional = costoAdicional;
    }

    public int getIdCobertura() { return idCobertura; }
    public void setIdCobertura(int idCobertura) { this.idCobertura = idCobertura; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public BigDecimal getCostoAdicional() { return costoAdicional; }
    public void setCostoAdicional(BigDecimal costoAdicional) { this.costoAdicional = costoAdicional; }

    // Lo que muestra un JComboBox al listar coberturas
    @Override
    public String toString() {
        return nombre;
    }
}