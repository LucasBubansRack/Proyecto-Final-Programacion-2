package com.empresa.alquilerherramientas.dto;

import com.empresa.alquilerherramientas.modelo.Rol;
import jakarta.validation.constraints.*;

/** Formulario separado de la entidad: nunca enviamos el hash a la vista. */
public class EmpleadoForm {
    private Long id;
    @NotBlank(message="El nombre es obligatorio.") @Size(max=100)
    private String nombre;
    @NotBlank(message="El apellido es obligatorio.") @Size(max=100)
    private String apellido;
    @NotBlank(message="El usuario es obligatorio.")
    @Pattern(regexp="[a-zA-Z0-9._-]{3,60}", message="Use entre 3 y 60 letras, numeros, puntos, guiones o guion bajo.")
    private String username;
    private String password;
    @NotNull(message="Seleccione un rol.")
    private Rol rol = Rol.EMPLEADO;
    private boolean activo = true;
    public Long getId() { return id; }
    public void setId(Long id) { this.id=id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre=nombre; }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido=apellido; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username=username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password=password; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol=rol; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo=activo; }
}
