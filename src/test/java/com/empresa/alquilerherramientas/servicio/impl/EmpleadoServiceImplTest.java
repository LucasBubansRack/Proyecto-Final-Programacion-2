package com.empresa.alquilerherramientas.servicio.impl;

import com.empresa.alquilerherramientas.dto.EmpleadoForm;
import com.empresa.alquilerherramientas.modelo.*;
import com.empresa.alquilerherramientas.repositorio.EmpleadoRepositorio;
import com.empresa.alquilerherramientas.excepciones.ReglaNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmpleadoServiceImplTest {
    EmpleadoRepositorio repo;
    EmpleadoServiceImpl servicio;
    Empleado admin;
    @BeforeEach void preparar() {
        repo=mock(EmpleadoRepositorio.class);
        servicio=new EmpleadoServiceImpl(repo);
        admin=new Empleado("Admin", "Sistema", "admin", "admin123", Rol.ADMINISTRADOR);
        admin.setId(1L);
        when(repo.bloquearCuentas()).thenReturn(List.of(admin));
        when(repo.save(any(Empleado.class))).thenAnswer(i -> i.getArgument(0));
    }
    EmpleadoForm nuevo(Rol rol) {
        EmpleadoForm f=new EmpleadoForm();
        f.setNombre("Ana"); f.setApellido("Perez"); f.setUsername("aperez");
        f.setPassword("clave123"); f.setRol(rol);
        return f;
    }
    @Test void creaEmpleadoConHash() {
        Empleado e=servicio.administrar(nuevo(Rol.EMPLEADO), 1L);
        assertEquals(Rol.EMPLEADO,e.getRol());
        assertTrue(new BCryptPasswordEncoder().matches("clave123",e.getPassword()));
    }
    @Test void creaAdministrador() {
        assertEquals(Rol.ADMINISTRADOR,servicio.administrar(nuevo(Rol.ADMINISTRADOR),1L).getRol());
    }
    @Test void rechazaDuplicado() {
        when(repo.findByUsernameIgnoreCase("aperez")).thenReturn(Optional.of(admin));
        assertThrows(ReglaNegocioException.class,()->servicio.administrar(nuevo(Rol.EMPLEADO),1L));
    }
    @Test void exigePasswordAlCrear() {
        EmpleadoForm f=nuevo(Rol.EMPLEADO); f.setPassword("");
        assertThrows(ReglaNegocioException.class,()->servicio.administrar(f,1L));
    }
    @Test void conservaPasswordAlEditar() {
        Empleado e=new Empleado("Ana","Perez","aperez","hash-existente",Rol.EMPLEADO);e.setId(2L);
        when(repo.findById(2L)).thenReturn(Optional.of(e));
        EmpleadoForm f=nuevo(Rol.EMPLEADO);f.setId(2L);f.setPassword("");
        assertEquals("hash-existente",servicio.administrar(f,1L).getPassword());
    }
    @Test void impideBajaPropia() {
        assertThrows(ReglaNegocioException.class,()->servicio.darDeBaja(1L,1L));
    }
    @Test void impideQuitarRolPropio() {
        when(repo.findById(1L)).thenReturn(Optional.of(admin));
        EmpleadoForm f=nuevo(Rol.EMPLEADO);f.setId(1L);
        assertThrows(ReglaNegocioException.class,()->servicio.administrar(f,1L));
    }
    @Test void impideGestionPorEmpleado() {
        Empleado e=new Empleado("Ana","Perez","aperez","x",Rol.EMPLEADO);e.setId(2L);
        when(repo.bloquearCuentas()).thenReturn(List.of(admin,e));
        assertThrows(ReglaNegocioException.class,()->servicio.administrar(nuevo(Rol.EMPLEADO),2L));
    }
    @Test void bajaLogicaConservaCuenta() {
        Empleado e=new Empleado("Ana","Perez","aperez","x",Rol.EMPLEADO);e.setId(2L);
        when(repo.findById(2L)).thenReturn(Optional.of(e));
        servicio.darDeBaja(2L,1L);
        assertFalse(e.getActivo());verify(repo,never()).delete(any());
    }
    @Test void ultimoAdministradorNoSeElimina() {
        when(repo.findById(1L)).thenReturn(Optional.of(admin));
        assertThrows(ReglaNegocioException.class,()->servicio.eliminar(1L));
    }
    @Test void cuentaInactivaNoIngresa() {
        admin.setActivo(false);
        when(repo.findByUsernameIgnoreCase("admin")).thenReturn(Optional.of(admin));
        assertNull(servicio.autenticar("admin","admin123"));
    }
    @Test void migraPasswordAntigua() {
        when(repo.findByUsernameIgnoreCase("admin")).thenReturn(Optional.of(admin));
        Empleado e=servicio.autenticar("admin","admin123");
        assertNotNull(e);assertTrue(new BCryptPasswordEncoder().matches("admin123",e.getPassword()));
    }
}
