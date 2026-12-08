package com.empresa.alquilerherramientas.repositorio;

import com.empresa.alquilerherramientas.modelo.DetallePrestamo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DetallePrestamoRepositorio extends JpaRepository<DetallePrestamo, Long> {
}
