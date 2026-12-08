package com.empresa.alquilerherramientas.controlador;

import com.empresa.alquilerherramientas.modelo.Cliente;
import com.empresa.alquilerherramientas.servicio.ClienteService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("clientes", clienteService.buscar(q));
        model.addAttribute("q", q);
        model.addAttribute("vista", "clientes");
        return "clientes/lista";
    }

    @GetMapping("/nuevo")
    public String formNuevo(Model model) {
        model.addAttribute("cliente", new Cliente());
        model.addAttribute("vista", "clientes");
        return "clientes/form";
    }

    @GetMapping("/editar/{id}")
    public String formEditar(@PathVariable Long id, Model model) {
        model.addAttribute("cliente", clienteService.obtenerPorId(id));
        model.addAttribute("vista", "clientes");
        return "clientes/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("cliente") Cliente cliente,
                          BindingResult result, RedirectAttributes flash, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("vista", "clientes");
            return "clientes/form";
        }
        clienteService.guardar(cliente);
        flash.addFlashAttribute("exito", "Cliente guardado correctamente.");
        return "redirect:/clientes";
    }

    @GetMapping("/baja/{id}")
    public String baja(@PathVariable Long id, RedirectAttributes flash) {
        clienteService.bajaLogica(id);
        flash.addFlashAttribute("exito", "Cliente dado de baja.");
        return "redirect:/clientes";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        clienteService.eliminar(id);
        flash.addFlashAttribute("exito", "Cliente eliminado.");
        return "redirect:/clientes";
    }
}
