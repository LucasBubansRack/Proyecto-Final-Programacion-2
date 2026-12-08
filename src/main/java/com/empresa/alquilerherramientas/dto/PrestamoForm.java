package com.empresa.alquilerherramientas.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Datos que llegan desde el formulario web para registrar un prestamo.
 * Se traduce luego a la entidad Prestamo en la capa de servicio.
 */
public class PrestamoForm {
    private Long idCliente;
    private LocalDate fechaInicio = LocalDate.now();
    private Integer cantidadDias = 1;
    private List<DetalleForm> detalles = new ArrayList<>();

    public PrestamoForm() {
        // El formulario arranca con varias filas vacias para elegir herramientas
        for (int i = 0; i < 5; i++) {
            detalles.add(new DetalleForm());
        }
    }

    public Long getIdCliente() { return idCliente; }
    public void setIdCliente(Long idCliente) { this.idCliente = idCliente; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public Integer getCantidadDias() { return cantidadDias; }
    public void setCantidadDias(Integer cantidadDias) { this.cantidadDias = cantidadDias; }

    public List<DetalleForm> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleForm> detalles) { this.detalles = detalles; }
}
