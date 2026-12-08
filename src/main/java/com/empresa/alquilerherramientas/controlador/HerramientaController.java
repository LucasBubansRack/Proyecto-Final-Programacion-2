package com.empresa.alquilerherramientas.controlador;

import com.empresa.alquilerherramientas.modelo.Herramienta;
import com.empresa.alquilerherramientas.servicio.CategoriaService;
import com.empresa.alquilerherramientas.servicio.HerramientaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/herramientas")
public class HerramientaController {

    private final HerramientaService herramientaService;
    private final CategoriaService categoriaService;

    public HerramientaController(HerramientaService herramientaService, CategoriaService categoriaService) {
        this.herramientaService = herramientaService;
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("herramientas", herramientaService.buscar(q));
        model.addAttribute("q", q);
        model.addAttribute("vista", "herramientas");
        return "herramientas/lista";
    }

    @GetMapping("/nueva")
    public String formNueva(Model model) {
        model.addAttribute("herramienta", new Herramienta());
        model.addAttribute("categorias", categoriaService.listar());
        model.addAttribute("vista", "herramientas");
        return "herramientas/form";
    }

    @GetMapping("/editar/{id}")
    public String formEditar(@PathVariable Long id, Model model) {
        model.addAttribute("herramienta", herramientaService.obtenerPorId(id));
        model.addAttribute("categorias", categoriaService.listar());
        model.addAttribute("vista", "herramientas");
        return "herramientas/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("herramienta") Herramienta herramienta,
                          BindingResult result, RedirectAttributes flash, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categorias", categoriaService.listar());
            model.addAttribute("vista", "herramientas");
            return "herramientas/form";
        }
        herramientaService.guardar(herramienta);
        flash.addFlashAttribute("exito", "Herramienta guardada correctamente.");
        return "redirect:/herramientas";
    }

    @GetMapping("/baja/{id}")
    public String baja(@PathVariable Long id, RedirectAttributes flash) {
        herramientaService.darDeBaja(id);
        flash.addFlashAttribute("exito", "Herramienta dada de baja.");
        return "redirect:/herramientas";
    }
}
