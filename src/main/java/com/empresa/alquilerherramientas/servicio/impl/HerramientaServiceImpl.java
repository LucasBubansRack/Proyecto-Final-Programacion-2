package com.empresa.alquilerherramientas.servicio.impl;

import com.empresa.alquilerherramientas.excepciones.RecursoNoEncontradoException;
import com.empresa.alquilerherramientas.excepciones.ReglaNegocioException;
import com.empresa.alquilerherramientas.modelo.EstadoHerramienta;
import com.empresa.alquilerherramientas.modelo.Herramienta;
import com.empresa.alquilerherramientas.repositorio.HerramientaRepositorio;
import com.empresa.alquilerherramientas.servicio.HerramientaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class HerramientaServiceImpl implements HerramientaService {

    private final HerramientaRepositorio herramientaRepositorio;

    public HerramientaServiceImpl(HerramientaRepositorio herramientaRepositorio) {
        this.herramientaRepositorio = herramientaRepositorio;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Herramienta> listarActivas() {
        return herramientaRepositorio.findByActivoTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Herramienta> listarTodas() {
        return herramientaRepositorio.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Herramienta> buscar(String termino) {
        if (termino == null || termino.isBlank()) {
            return listarActivas();
        }
        return herramientaRepositorio.findByNombreContainingIgnoreCaseOrMarcaContainingIgnoreCase(termino, termino);
    }

    @Override
    @Transactional(readOnly = true)
    public Herramienta obtenerPorId(Long id) {
        return herramientaRepositorio.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe la herramienta con id " + id));
    }

    @Override
    @Transactional
    public Herramienta guardar(Herramienta h) {
        // Reglas 2, 3 y 4
        if (h.getNombre() == null || h.getNombre().isBlank()) {
            throw new ReglaNegocioException("La herramienta debe tener un nombre.");
        }
        if (h.getPrecioPorDia() == null || h.getPrecioPorDia().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReglaNegocioException("El precio por dia debe ser mayor que cero.");
        }
        if (h.getCantidadTotal() == null || h.getCantidadTotal() < 0) {
            throw new ReglaNegocioException("La cantidad de stock no puede ser negativa.");
        }

        if (h.getId() == null) {
            // Alta: todo el stock esta disponible
            h.setCantidadDisponible(h.getCantidadTotal());
            h.setCantidadPrestada(0);
            h.setActivo(true);
        } else {
            // Edicion: recalcular disponible respetando lo que ya esta prestado
            Herramienta actual = obtenerPorId(h.getId());
            int prestadas = actual.getCantidadPrestada() == null ? 0 : actual.getCantidadPrestada();
            if (h.getCantidadTotal() < prestadas) {
                throw new ReglaNegocioException(
                    "La cantidad total no puede ser menor a las " + prestadas + " unidades prestadas.");
            }
            h.setCantidadPrestada(prestadas);
            h.setCantidadDisponible(h.getCantidadTotal() - prestadas);
        }
        actualizarEstadoSegunStock(h);
        return herramientaRepositorio.save(h);
    }

    @Override
    @Transactional
    public void darDeBaja(Long id) {
        Herramienta h = obtenerPorId(id);
        if (h.getCantidadPrestada() != null && h.getCantidadPrestada() > 0) {
            throw new ReglaNegocioException(
                "No se puede dar de baja: la herramienta tiene unidades actualmente prestadas.");
        }
        h.setActivo(false);
        h.setEstado(EstadoHerramienta.DADA_DE_BAJA);
        herramientaRepositorio.save(h);
    }

    /** Mantiene coherente el estado respecto del stock disponible. */
    private void actualizarEstadoSegunStock(Herramienta h) {
        if (Boolean.FALSE.equals(h.getActivo())) {
            h.setEstado(EstadoHerramienta.DADA_DE_BAJA);
        } else if (h.getCantidadDisponible() != null && h.getCantidadDisponible() > 0) {
            h.setEstado(EstadoHerramienta.DISPONIBLE);
        } else {
            h.setEstado(EstadoHerramienta.NO_DISPONIBLE);
        }
    }
}
