package com.empresa.alquilerherramientas.repositorio;

import com.empresa.alquilerherramientas.modelo.EstadoPrestamo;
import com.empresa.alquilerherramientas.modelo.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PrestamoRepositorio extends JpaRepository<Prestamo, Long> {

    List<Prestamo> findByEstado(EstadoPrestamo estado);

    List<Prestamo> findByCliente_IdOrderByFechaInicioDesc(Long idCliente);

    long countByEstado(EstadoPrestamo estado);
}
