package com.empresa.alquilerherramientas.servicio.impl;

import com.empresa.alquilerherramientas.dto.DetalleForm;
import com.empresa.alquilerherramientas.dto.PrestamoForm;
import com.empresa.alquilerherramientas.excepciones.RecursoNoEncontradoException;
import com.empresa.alquilerherramientas.excepciones.ReglaNegocioException;
import com.empresa.alquilerherramientas.excepciones.StockInsuficienteException;
import com.empresa.alquilerherramientas.modelo.*;
import com.empresa.alquilerherramientas.repositorio.ClienteRepositorio;
import com.empresa.alquilerherramientas.repositorio.HerramientaRepositorio;
import com.empresa.alquilerherramientas.repositorio.PrestamoRepositorio;
import com.empresa.alquilerherramientas.servicio.PrestamoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

/**
 * Logica de negocio de prestamos. Aqui viven las reglas exigidas por la catedra:
 *  - control de stock (reglas 5, 8, 11, 13)
 *  - calculo automatico del importe (reglas 9, 10)
 *  - devolucion y restitucion de stock (regla 12)
 * Ningun calculo ni validacion vive en el controlador.
 */
@Service
public class PrestamoServiceImpl implements PrestamoService {

    private final PrestamoRepositorio prestamoRepositorio;
    private final ClienteRepositorio clienteRepositorio;
    private final HerramientaRepositorio herramientaRepositorio;

    public PrestamoServiceImpl(PrestamoRepositorio prestamoRepositorio,
                               ClienteRepositorio clienteRepositorio,
                               HerramientaRepositorio herramientaRepositorio) {
        this.prestamoRepositorio = prestamoRepositorio;
        this.clienteRepositorio = clienteRepositorio;
        this.herramientaRepositorio = herramientaRepositorio;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Prestamo> listarTodos() {
        return prestamoRepositorio.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Prestamo> listarPorEstado(EstadoPrestamo estado) {
        return prestamoRepositorio.findByEstado(estado);
    }

    @Override
    @Transactional(readOnly = true)
    public Prestamo obtenerPorId(Long id) {
        return prestamoRepositorio.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe el prestamo con id " + id));
    }

    @Override
    @Transactional
    public Prestamo registrarPrestamo(PrestamoForm form) {
        // Regla 6: el prestamo debe estar asociado a un cliente
        if (form.getIdCliente() == null) {
            throw new ReglaNegocioException("Debe seleccionar un cliente para el prestamo.");
        }
        Cliente cliente = clienteRepositorio.findById(form.getIdCliente())
            .orElseThrow(() -> new RecursoNoEncontradoException("Cliente inexistente."));

        // Regla 9: la cantidad de dias debe ser mayor que cero
        if (form.getCantidadDias() == null || form.getCantidadDias() <= 0) {
            throw new ReglaNegocioException("La cantidad de dias debe ser mayor que cero.");
        }

        Prestamo prestamo = new Prestamo();
        prestamo.setCliente(cliente);
        prestamo.setFechaInicio(form.getFechaInicio());
        prestamo.setCantidadDias(form.getCantidadDias());
        prestamo.setFechaDevolucionPrevista(form.getFechaInicio().plusDays(form.getCantidadDias()));
        prestamo.setEstado(EstadoPrestamo.ACTIVO);

        BigDecimal importeTotal = BigDecimal.ZERO;
        BigDecimal dias = BigDecimal.valueOf(form.getCantidadDias());
        int lineasValidas = 0;

        for (DetalleForm d : form.getDetalles()) {
            if (d.getIdHerramienta() == null) {
                continue; // fila vacia del formulario
            }
            // Regla 8: la cantidad solicitada debe ser mayor que cero
            if (d.getCantidad() == null || d.getCantidad() <= 0) {
                throw new ReglaNegocioException("La cantidad solicitada de cada herramienta debe ser mayor que cero.");
            }

            Herramienta h = herramientaRepositorio.findById(d.getIdHerramienta())
                .orElseThrow(() -> new RecursoNoEncontradoException("Herramienta inexistente."));

            // Regla 5 y 13: controlar stock suficiente
            if (h.getCantidadDisponible() < d.getCantidad()) {
                throw new StockInsuficienteException(
                    "Stock insuficiente de '" + h.getNombre() + "'. Disponible: "
                    + h.getCantidadDisponible() + ", solicitado: " + d.getCantidad() + ".");
            }

            // Importe de la linea = cantidad x precioPorDia x dias
            BigDecimal subtotal = h.getPrecioPorDia()
                .multiply(BigDecimal.valueOf(d.getCantidad()))
                .multiply(dias);

            DetallePrestamo detalle = new DetallePrestamo(h, d.getCantidad(), h.getPrecioPorDia());
            detalle.setSubtotal(subtotal);
            prestamo.agregarDetalle(detalle);

            // Regla 11: actualizar stock al prestar
            h.setCantidadDisponible(h.getCantidadDisponible() - d.getCantidad());
            h.setCantidadPrestada(h.getCantidadPrestada() + d.getCantidad());
            if (h.getCantidadDisponible() == 0) {
                h.setEstado(EstadoHerramienta.NO_DISPONIBLE);
            }
            herramientaRepositorio.save(h);

            importeTotal = importeTotal.add(subtotal);
            lineasValidas++;
        }

        // Regla 7: el prestamo debe contener al menos una herramienta
        if (lineasValidas == 0) {
            throw new ReglaNegocioException("El prestamo debe incluir al menos una herramienta.");
        }

        // Regla 10: el importe total se calcula automaticamente
        prestamo.setImporteTotal(importeTotal);
        return prestamoRepositorio.save(prestamo);
    }

    @Override
    @Transactional
    public Prestamo registrarDevolucion(Long idPrestamo) {
        Prestamo prestamo = obtenerPorId(idPrestamo);

        if (prestamo.getEstado() == EstadoPrestamo.DEVUELTO) {
            throw new ReglaNegocioException("El prestamo ya fue devuelto.");
        }

        // Regla 12: restituir el stock de cada herramienta
        for (DetallePrestamo detalle : prestamo.getDetalles()) {
            Herramienta h = detalle.getHerramienta();
            h.setCantidadDisponible(h.getCantidadDisponible() + detalle.getCantidad());
            h.setCantidadPrestada(Math.max(0, h.getCantidadPrestada() - detalle.getCantidad()));
            if (Boolean.TRUE.equals(h.getActivo()) && h.getCantidadDisponible() > 0) {
                h.setEstado(EstadoHerramienta.DISPONIBLE);
            }
            herramientaRepositorio.save(h);
        }

        prestamo.setEstado(EstadoPrestamo.DEVUELTO);
        prestamo.setFechaDevolucionReal(java.time.LocalDate.now());
        return prestamoRepositorio.save(prestamo);
    }
}
