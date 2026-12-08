package com.empresa.alquilerherramientas.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Registra el interceptor de autenticacion y define que rutas NO necesitan
 * login (el propio login, los recursos estaticos y la pagina de error).
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;
    private final AdminInterceptor adminInterceptor;

    public WebConfig(AuthInterceptor authInterceptor, AdminInterceptor adminInterceptor) {
        this.authInterceptor = authInterceptor;
        this.adminInterceptor = adminInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 1) Autenticacion: todas las paginas requieren haber iniciado sesion.
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/logout", "/css/**", "/js/**", "/img/**", "/error");

        // La consigna permite al EMPLEADO gestionar clientes, herramientas y stock.
        // La administracion de cuentas y roles es exclusiva del ADMINISTRADOR.
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/empleados", "/empleados/**");
    }
}
