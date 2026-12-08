package com.empresa.alquilerherramientas.controlador;

import com.empresa.alquilerherramientas.modelo.EstadoPrestamo;
import com.empresa.alquilerherramientas.repositorio.ClienteRepositorio;
import com.empresa.alquilerherramientas.repositorio.HerramientaRepositorio;
import com.empresa.alquilerherramientas.repositorio.PrestamoRepositorio;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
/**
 * Pagina de inicio con un dashboard de indicadores.
 */
@Controller
public class HomeController {

    private final ClienteRepositorio clienteRepositorio;
    private final HerramientaRepositorio herramientaRepositorio;
    private final PrestamoRepositorio prestamoRepositorio;

    public HomeController(ClienteRepositorio clienteRepositorio,
                          HerramientaRepositorio herramientaRepositorio,
                          PrestamoRepositorio prestamoRepositorio) {
        this.clienteRepositorio = clienteRepositorio;
        this.herramientaRepositorio = herramientaRepositorio;
        this.prestamoRepositorio = prestamoRepositorio;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("totalClientes", clienteRepositorio.findByActivoTrue().size());
        model.addAttribute("totalHerramientas", herramientaRepositorio.findByActivoTrue().size());
        model.addAttribute("prestamosActivos", prestamoRepositorio.countByEstado(EstadoPrestamo.ACTIVO));
        model.addAttribute("prestamosDevueltos", prestamoRepositorio.countByEstado(EstadoPrestamo.DEVUELTO));
        model.addAttribute("vista", "inicio");
        return "index";
    }

    /** Pagina que se muestra cuando un empleado comun intenta entrar a una
     *  seccion exclusiva del administrador. */
    @GetMapping("/acceso-denegado")
    public String accesoDenegado(Model model) {
        model.addAttribute("titulo", "Acceso denegado");
        model.addAttribute("mensaje",
            "No tenes permisos para esta seccion. Solo el administrador puede gestionar "
            + "clientes y el stock de herramientas.");
        return "error";
    }
}
