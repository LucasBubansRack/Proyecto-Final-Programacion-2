package com.empresa.alquilerherramientas.config;

import com.empresa.alquilerherramientas.controlador.LoginController;
import com.empresa.alquilerherramientas.modelo.Empleado;
import com.empresa.alquilerherramientas.repositorio.EmpleadoRepositorio;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** Refresca el rol y el estado en cada solicitud; una baja revoca la sesion. */
@Component
public class AuthInterceptor implements HandlerInterceptor {
    private final EmpleadoRepositorio repositorio;
    public AuthInterceptor(EmpleadoRepositorio repositorio) { this.repositorio=repositorio; }
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession sesion=request.getSession(false);
        Empleado previo=sesion == null ? null : (Empleado) sesion.getAttribute(LoginController.SESION_EMPLEADO);
        Empleado actual=previo == null || previo.getId() == null ? null : repositorio.findById(previo.getId()).orElse(null);
        if (actual != null && Boolean.TRUE.equals(actual.getActivo())) {
            sesion.setAttribute(LoginController.SESION_EMPLEADO, actual);
            return true;
        }
        if (sesion != null) sesion.invalidate();
        response.sendRedirect(request.getContextPath()+"/login");
        return false;
    }
}
