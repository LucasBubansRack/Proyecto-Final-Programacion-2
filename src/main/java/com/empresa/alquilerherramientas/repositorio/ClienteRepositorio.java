package com.empresa.alquilerherramientas.repositorio;

import com.empresa.alquilerherramientas.modelo.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ClienteRepositorio extends JpaRepository<Cliente, Long> {

    List<Cliente> findByActivoTrue();

    List<Cliente> findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCaseOrCuilCuitContainingIgnoreCase(
            String nombre, String apellido, String cuilCuit);
}
