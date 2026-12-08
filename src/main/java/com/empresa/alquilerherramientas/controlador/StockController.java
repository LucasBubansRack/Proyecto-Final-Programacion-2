package com.empresa.alquilerherramientas.controlador;

import com.empresa.alquilerherramientas.servicio.HerramientaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Vista de control de stock: muestra totales, disponibles y prestadas
 * de cada herramienta para que el operador controle el inventario.
 */
@Controller
@RequestMapping("/stock")
public class StockController {

    private final HerramientaService herramientaService;

    public StockController(HerramientaService herramientaService) {
        this.herramientaService = herramientaService;
    }

    @GetMapping
    public String verStock(Model model) {
        model.addAttribute("herramientas", herramientaService.listarTodas());
        model.addAttribute("vista", "stock");
        return "stock/lista";
    }
}
