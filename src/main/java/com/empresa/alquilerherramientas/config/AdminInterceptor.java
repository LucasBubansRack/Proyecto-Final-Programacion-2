package com.empresa.alquilerherramientas.config;

import com.empresa.alquilerherramientas.controlador.LoginController;
import com.empresa.alquilerherramientas.modelo.Empleado;
import com.empresa.alquilerherramientas.modelo.Rol;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** Protege la administracion de empleados y roles. */
@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession sesion = request.getSession(false);
        Empleado empleado = (sesion == null) ? null
                : (Empleado) sesion.getAttribute(LoginController.SESION_EMPLEADO);

        // El AuthInterceptor ya garantiza que haya alguien logueado,
        // aqui solo controlamos el rol.
        if (empleado != null && empleado.getRol() == Rol.ADMINISTRADOR) {
            return true; // es admin -> deja pasar
        }
        // No es admin -> acceso denegado
        response.sendRedirect(request.getContextPath() + "/acceso-denegado");
        return false;
    }
}
