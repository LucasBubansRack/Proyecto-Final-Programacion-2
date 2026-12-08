package com.empresa.alquilerherramientas.servicio;

import com.empresa.alquilerherramientas.dto.PrestamoForm;
import com.empresa.alquilerherramientas.modelo.EstadoPrestamo;
import com.empresa.alquilerherramientas.modelo.Prestamo;
import java.util.List;

/**
 * Contrato de la logica de negocio de prestamos: registro, calculo de importe,
 * control de stock y devoluciones.
 */
public interface PrestamoService {
    List<Prestamo> listarTodos();
    List<Prestamo> listarPorEstado(EstadoPrestamo estado);
    Prestamo obtenerPorId(Long id);
    Prestamo registrarPrestamo(PrestamoForm form);
    Prestamo registrarDevolucion(Long idPrestamo);
}
