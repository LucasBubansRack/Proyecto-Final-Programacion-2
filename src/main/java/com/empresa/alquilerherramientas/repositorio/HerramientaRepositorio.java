package com.empresa.alquilerherramientas.repositorio;

import com.empresa.alquilerherramientas.modelo.Herramienta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HerramientaRepositorio extends JpaRepository<Herramienta, Long> {

    List<Herramienta> findByActivoTrue();

    List<Herramienta> findByNombreContainingIgnoreCaseOrMarcaContainingIgnoreCase(String nombre, String marca);

    List<Herramienta> findByCategoria_Id(Long idCategoria);
}
