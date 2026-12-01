package Frmcliente;

/**
 * Contrato que cumple cada pantalla de CRUD (PanelClientes, PanelCobertura, ...).
 * Ventana solo necesita saber que puede pedirle que recargue sus datos.
 */
public interface PanelCrud {

    void cargarDatos();
}
