package com.empresa.alquilerherramientas.controlador;

import com.empresa.alquilerherramientas.dto.EmpleadoForm;
import com.empresa.alquilerherramientas.modelo.*;
import com.empresa.alquilerherramientas.excepciones.ReglaNegocioException;
import com.empresa.alquilerherramientas.servicio.EmpleadoService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.UUID;

@Controller
@RequestMapping("/empleados")
public class EmpleadoController {
    private final EmpleadoService servicio;
    public EmpleadoController(EmpleadoService servicio) { this.servicio=servicio; }
    @ModelAttribute("tokenEmpleados")
    public String token(HttpSession sesion) {
        if (sesion.getAttribute("tokenEmpleados") == null)
            sesion.setAttribute("tokenEmpleados", UUID.randomUUID().toString());
        return (String) sesion.getAttribute("tokenEmpleados");
    }
    private void verificarToken(String token, HttpSession sesion) {
        if (token == null || !token.equals(sesion.getAttribute("tokenEmpleados")))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Formulario no valido. Recargue la pagina.");
    }
    private Long operador(HttpSession sesion) {
        return ((Empleado) sesion.getAttribute(LoginController.SESION_EMPLEADO)).getId();
    }
    private String formulario(Model model) {
        model.addAttribute("roles", Rol.values());
        model.addAttribute("vista", "empleados");
        return "empleados/form";
    }
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("empleados", servicio.listar());
        model.addAttribute("vista", "empleados");
        return "empleados/lista";
    }
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("empleadoForm", new EmpleadoForm());
        return formulario(model);
    }
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Empleado e=servicio.obtenerPorId(id);
        EmpleadoForm f=new EmpleadoForm();
        f.setId(e.getId()); f.setNombre(e.getNombre()); f.setApellido(e.getApellido());
        f.setUsername(e.getUsername()); f.setRol(e.getRol()); f.setActivo(Boolean.TRUE.equals(e.getActivo()));
        model.addAttribute("empleadoForm", f);
        return formulario(model);
    }
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("empleadoForm") EmpleadoForm form, BindingResult result,
            @RequestParam(required=false) String tokenEmpleados, HttpSession sesion, Model model, RedirectAttributes flash) {
        verificarToken(tokenEmpleados, sesion);
        if (!result.hasErrors()) {
            try {
                servicio.administrar(form, operador(sesion));
                flash.addFlashAttribute("exito", "Cuenta guardada correctamente.");
                return "redirect:/empleados";
            } catch (ReglaNegocioException ex) {
                result.reject("regla", ex.getMessage());
            } catch (DataIntegrityViolationException ex) {
                result.reject("duplicado", "No se pudo guardar: el usuario ya existe o los datos no son validos.");
            }
        }
        form.setPassword(null);
        return formulario(model);
    }
    @PostMapping("/baja/{id}")
    public String baja(@PathVariable Long id, @RequestParam(required=false) String tokenEmpleados,
            HttpSession sesion, RedirectAttributes flash) {
        verificarToken(tokenEmpleados, sesion);
        try {
            servicio.darDeBaja(id, operador(sesion));
            flash.addFlashAttribute("exito", "Cuenta dada de baja. Ya no puede iniciar sesion.");
        } catch (ReglaNegocioException ex) { flash.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/empleados";
    }
}
