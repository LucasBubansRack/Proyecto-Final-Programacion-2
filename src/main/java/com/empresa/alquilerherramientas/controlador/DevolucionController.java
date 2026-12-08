package com.empresa.alquilerherramientas.controlador;

import com.empresa.alquilerherramientas.modelo.EstadoPrestamo;
import com.empresa.alquilerherramientas.servicio.PrestamoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Gestiona la devolucion de prestamos activos. Al confirmar la devolucion,
 * el servicio restituye el stock de cada herramienta y marca el prestamo
 * como DEVUELTO.
 */
@Controller
@RequestMapping("/devoluciones")
public class DevolucionController {

    private final PrestamoService prestamoService;

    public DevolucionController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @GetMapping
    public String listarActivos(Model model) {
        model.addAttribute("prestamos", prestamoService.listarPorEstado(EstadoPrestamo.ACTIVO));
        model.addAttribute("vista", "devoluciones");
        return "devoluciones/lista";
    }

    @PostMapping("/registrar/{id}")
    public String registrar(@PathVariable Long id, RedirectAttributes flash) {
        prestamoService.registrarDevolucion(id);
        flash.addFlashAttribute("exito", "Devolucion registrada. El stock fue restituido.");
        return "redirect:/devoluciones";
    }
}
