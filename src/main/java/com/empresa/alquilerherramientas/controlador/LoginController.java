package com.empresa.alquilerherramientas.controlador;

import com.empresa.alquilerherramientas.modelo.Empleado;
import com.empresa.alquilerherramientas.servicio.EmpleadoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Maneja el inicio y cierre de sesion.
 * Guardamos el empleado logueado en la sesion web (HttpSession) con la clave
 * "empleado". Es un login simple basado en sesion (sin Spring Security),
 * pensado para que sea facil de entender.
 */
@Controller
public class LoginController {

    public static final String SESION_EMPLEADO = "empleado";

    private final EmpleadoService empleadoService;

    public LoginController(EmpleadoService empleadoService) {
        this.empleadoService = empleadoService;
    }

    // Muestra el formulario de login
    @GetMapping("/login")
    public String mostrarLogin(Model model) {
        return "login";
    }

    // Procesa el formulario de login
    @PostMapping("/login")
    public String procesarLogin(@RequestParam String username,
                                @RequestParam String password,
                                HttpServletRequest request,
                                Model model) {
        Empleado empleado = empleadoService.autenticar(username, password);
        if (empleado == null) {
            model.addAttribute("error", "Usuario o contrasena incorrectos.");
            return "login";
        }
        // Guardamos al empleado en la sesion -> queda "logueado"
        HttpSession sesion = request.getSession(true);
        request.changeSessionId();
        sesion.setAttribute(SESION_EMPLEADO, empleado);
        return "redirect:/";
    }

    // Cierra la sesion
    @GetMapping("/logout")
    public String logout(HttpSession sesion) {
        sesion.invalidate();
        return "redirect:/login";
    }
}
