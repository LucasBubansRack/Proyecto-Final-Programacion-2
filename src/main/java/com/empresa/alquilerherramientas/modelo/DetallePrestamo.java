package com.empresa.alquilerherramientas.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Linea de detalle de un prestamo: una herramienta, su cantidad y el subtotal.
 * Guarda el precio por dia aplicado al momento del prestamo (historico).
 */
@Entity
@Table(name = "detalle_prestamo")
public class DetallePrestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_prestamo", nullable = false)
    private Prestamo prestamo;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_herramienta", nullable = false)
    private Herramienta herramienta;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(name = "precio_por_dia_aplicado", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioPorDiaAplicado;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    public DetallePrestamo() {
    }

    public DetallePrestamo(Herramienta herramienta, Integer cantidad, BigDecimal precioPorDiaAplicado) {
        this.herramienta = herramienta;
        this.cantidad = cantidad;
        this.precioPorDiaAplicado = precioPorDiaAplicado;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Prestamo getPrestamo() { return prestamo; }
    public void setPrestamo(Prestamo prestamo) { this.prestamo = prestamo; }

    public Herramienta getHerramienta() { return herramienta; }
    public void setHerramienta(Herramienta herramienta) { this.herramienta = herramienta; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public BigDecimal getPrecioPorDiaAplicado() { return precioPorDiaAplicado; }
    public void setPrecioPorDiaAplicado(BigDecimal p) { this.precioPorDiaAplicado = p; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}
