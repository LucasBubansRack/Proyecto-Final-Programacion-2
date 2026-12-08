package com.empresa.alquilerherramientas.excepciones;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Manejo centralizado de excepciones para toda la capa web.
 * Evita mostrar stack traces tecnicos al usuario y presenta
 * mensajes claros en una vista de error.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public String recursoNoEncontrado(RecursoNoEncontradoException ex, Model model) {
        model.addAttribute("titulo", "Recurso no encontrado");
        model.addAttribute("mensaje", ex.getMessage());
        return "error";
    }

    @ExceptionHandler({StockInsuficienteException.class, ReglaNegocioException.class})
    public String reglaNegocio(RuntimeException ex, Model model) {
        model.addAttribute("titulo", "Operacion no permitida");
        model.addAttribute("mensaje", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String errorGeneral(Exception ex, Model model) {
        model.addAttribute("titulo", "Ocurrio un error inesperado");
        model.addAttribute("mensaje", "No se pudo completar la operacion. Intente nuevamente.");
        return "error";
    }
}
