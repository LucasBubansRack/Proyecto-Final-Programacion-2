package com.empresa.alquilerherramientas.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * Herramienta del catalogo de la empresa.
 * Controla el stock total, disponible y prestado.
 */
@Entity
@Table(name = "herramienta")
public class Herramienta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_herramienta")
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 300)
    private String descripcion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_categoria")
    private Categoria categoria;

    @Column(length = 80)
    private String marca;

    @Column(length = 80)
    private String modelo;

    @NotNull(message = "El precio por dia es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio por dia debe ser mayor que cero")
    @Column(name = "precio_por_dia", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioPorDia;

    @NotNull
    @Min(value = 0, message = "La cantidad total no puede ser negativa")
    @Column(name = "cantidad_total", nullable = false)
    private Integer cantidadTotal = 0;

    @NotNull
    @Min(value = 0, message = "La cantidad disponible no puede ser negativa")
    @Column(name = "cantidad_disponible", nullable = false)
    private Integer cantidadDisponible = 0;

    @NotNull
    @Min(0)
    @Column(name = "cantidad_prestada", nullable = false)
    private Integer cantidadPrestada = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoHerramienta estado = EstadoHerramienta.DISPONIBLE;

    @Column(nullable = false)
    private Boolean activo = true;

    public Herramienta() {
    }

    public Herramienta(String nombre, String descripcion, Categoria categoria, String marca,
                       String modelo, BigDecimal precioPorDia, Integer cantidadTotal) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.marca = marca;
        this.modelo = modelo;
        this.precioPorDia = precioPorDia;
        this.cantidadTotal = cantidadTotal;
        this.cantidadDisponible = cantidadTotal;
        this.cantidadPrestada = 0;
        this.estado = EstadoHerramienta.DISPONIBLE;
        this.activo = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public BigDecimal getPrecioPorDia() { return precioPorDia; }
    public void setPrecioPorDia(BigDecimal precioPorDia) { this.precioPorDia = precioPorDia; }

    public Integer getCantidadTotal() { return cantidadTotal; }
    public void setCantidadTotal(Integer cantidadTotal) { this.cantidadTotal = cantidadTotal; }

    public Integer getCantidadDisponible() { return cantidadDisponible; }
    public void setCantidadDisponible(Integer cantidadDisponible) { this.cantidadDisponible = cantidadDisponible; }

    public Integer getCantidadPrestada() { return cantidadPrestada; }
    public void setCantidadPrestada(Integer cantidadPrestada) { this.cantidadPrestada = cantidadPrestada; }

    public EstadoHerramienta getEstado() { return estado; }
    public void setEstado(EstadoHerramienta estado) { this.estado = estado; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return nombre + (marca != null ? " " + marca : "");
    }
}
