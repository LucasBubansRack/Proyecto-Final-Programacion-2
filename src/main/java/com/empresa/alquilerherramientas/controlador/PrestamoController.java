package com.empresa.alquilerherramientas.controlador;

import com.empresa.alquilerherramientas.dto.PrestamoForm;
import com.empresa.alquilerherramientas.servicio.ClienteService;
import com.empresa.alquilerherramientas.servicio.HerramientaService;
import com.empresa.alquilerherramientas.servicio.PrestamoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;
    private final ClienteService clienteService;
    private final HerramientaService herramientaService;

    public PrestamoController(PrestamoService prestamoService,
                              ClienteService clienteService,
                              HerramientaService herramientaService) {
        this.prestamoService = prestamoService;
        this.clienteService = clienteService;
        this.herramientaService = herramientaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("prestamos", prestamoService.listarTodos());
        model.addAttribute("vista", "prestamos");
        return "prestamos/lista";
    }

    @GetMapping("/nuevo")
    public String formNuevo(Model model) {
        model.addAttribute("prestamoForm", new PrestamoForm());
        model.addAttribute("clientes", clienteService.listarActivos());
        model.addAttribute("herramientas", herramientaService.listarActivas());
        model.addAttribute("vista", "prestamos");
        return "prestamos/form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("prestamoForm") PrestamoForm form, RedirectAttributes flash) {
        prestamoService.registrarPrestamo(form);
        flash.addFlashAttribute("exito", "Prestamo registrado correctamente.");
        return "redirect:/prestamos";
    }

    @GetMapping("/ver/{id}")
    public String ver(@PathVariable Long id, Model model) {
        model.addAttribute("prestamo", prestamoService.obtenerPorId(id));
        model.addAttribute("vista", "prestamos");
        return "prestamos/detalle";
    }
}
