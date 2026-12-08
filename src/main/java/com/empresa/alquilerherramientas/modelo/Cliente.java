package com.empresa.alquilerherramientas.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

/**
 * Cliente que solicita el prestamo de herramientas.
 * Puede ser un particular o una empresa (segun tipoCliente).
 */
@Entity
@Table(name = "cliente")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente")
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false, length = 100)
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Column(nullable = false, length = 100)
    private String apellido;

    @Column(name = "razon_social", length = 150)
    private String razonSocial;

    @Column(name = "cuil_cuit", unique = true, length = 20)
    private String cuilCuit;

    @Column(length = 50)
    private String telefono;

    @Email(message = "El email no tiene un formato valido")
    @Column(length = 120)
    private String email;

    @Column(length = 200)
    private String direccion;

    @Column(name = "tipo_cliente", length = 50)
    private String tipoCliente;

    /** Baja logica: un cliente inactivo no se elimina fisicamente. */
    @Column(nullable = false)
    private Boolean activo = true;

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Prestamo> prestamos = new ArrayList<>();

    public Cliente() {
    }

    public Cliente(String nombre, String apellido, String cuilCuit, String telefono,
                   String email, String direccion, String tipoCliente) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.cuilCuit = cuilCuit;
        this.telefono = telefono;
        this.email = email;
        this.direccion = direccion;
        this.tipoCliente = tipoCliente;
        this.activo = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getRazonSocial() { return razonSocial; }
    public void setRazonSocial(String razonSocial) { this.razonSocial = razonSocial; }

    public String getCuilCuit() { return cuilCuit; }
    public void setCuilCuit(String cuilCuit) { this.cuilCuit = cuilCuit; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getTipoCliente() { return tipoCliente; }
    public void setTipoCliente(String tipoCliente) { this.tipoCliente = tipoCliente; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public List<Prestamo> getPrestamos() { return prestamos; }
    public void setPrestamos(List<Prestamo> prestamos) { this.prestamos = prestamos; }

    public String getNombreCompleto() {
        return apellido + ", " + nombre;
    }

    @Override
    public String toString() {
        return "Cliente{id=" + id + ", nombre=" + nombre + ", apellido=" + apellido + "}";
    }
}
