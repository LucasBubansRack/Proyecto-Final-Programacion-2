package com.empresa.alquilerherramientas.dto;

/**
 * Representa una linea del formulario de prestamo (herramienta + cantidad).
 */
public class DetalleForm {
    private Long idHerramienta;
    private Integer cantidad;

    public DetalleForm() {
    }

    public Long getIdHerramienta() { return idHerramienta; }
    public void setIdHerramienta(Long idHerramienta) { this.idHerramienta = idHerramienta; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
}
