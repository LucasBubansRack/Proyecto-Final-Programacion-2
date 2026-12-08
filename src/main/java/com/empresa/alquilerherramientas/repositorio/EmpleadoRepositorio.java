package com.empresa.alquilerherramientas.repositorio;

import com.empresa.alquilerherramientas.modelo.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface EmpleadoRepositorio extends JpaRepository<Empleado, Long> {
    Optional<Empleado> findByUsername(String username);
    Optional<Empleado> findByUsernameIgnoreCase(String username);
    // Serializa cambios de roles/bajas para conservar al menos un administrador activo.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select e from Empleado e order by e.id")
    java.util.List<Empleado> bloquearCuentas();
}
