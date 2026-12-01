package entidades;

import java.math.BigDecimal;
import java.time.LocalDate;

public class pago {
    private int idPago;
    private int idPoliza;          // llave foránea hacia polizas
    private BigDecimal monto;      // decimal(10,2)
    private LocalDate fechaPago;
    private String metodoPago;
    private String comprobante;    // opcional (puede ser NULL)

    // Solo para mostrar en la tabla (viene de un JOIN con polizas, no es columna de pago)
    private String numeroPoliza;

    public pago() {}

    public int getIdPago() { return idPago; }
    public void setIdPago(int idPago) { this.idPago = idPago; }

    public int getIdPoliza() { return idPoliza; }
    public void setIdPoliza(int idPoliza) { this.idPoliza = idPoliza; }

    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }

    public LocalDate getFechaPago() { return fechaPago; }
    public void setFechaPago(LocalDate fechaPago) { this.fechaPago = fechaPago; }

    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }

    public String getComprobante() { return comprobante; }
    public void setComprobante(String comprobante) { this.comprobante = comprobante; }

    public String getNumeroPoliza() { return numeroPoliza; }
    public void setNumeroPoliza(String numeroPoliza) { this.numeroPoliza = numeroPoliza; }
}