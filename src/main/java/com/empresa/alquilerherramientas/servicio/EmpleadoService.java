package com.empresa.alquilerherramientas.servicio;

import com.empresa.alquilerherramientas.modelo.Empleado;
import java.util.List;

public interface EmpleadoService {
    Empleado administrar(com.empresa.alquilerherramientas.dto.EmpleadoForm form, Long operadorId);
    void darDeBaja(Long id, Long operadorId);
    List<Empleado> listar();
    Empleado obtenerPorId(Long id);
    Empleado guardar(Empleado empleado);
    void eliminar(Long id);

    /**
     * Verifica usuario y contrasena. Devuelve el empleado si son correctos
     * (y esta activo), o null si no coinciden.
     */
    Empleado autenticar(String username, String password);
}
