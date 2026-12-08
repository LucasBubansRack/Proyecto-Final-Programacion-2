package com.empresa.alquilerherramientas.config;

import com.empresa.alquilerherramientas.modelo.*;
import com.empresa.alquilerherramientas.repositorio.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;

/**
 * Carga datos de ejemplo la primera vez que arranca la app (si la base esta vacia).
 * Util para probar el sistema sin cargar todo a mano.
 */
@Configuration
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(name="app.datos-iniciales", havingValue="true")
public class DataInitializer {

    @Bean
    CommandLineRunner initData(CategoriaRepositorio categoriaRepo,
                               HerramientaRepositorio herramientaRepo,
                               ClienteRepositorio clienteRepo,
                               EmpleadoRepositorio empleadoRepo,
                               com.empresa.alquilerherramientas.servicio.EmpleadoService empleadoService) {
        return args -> {
            if (empleadoRepo.count() == 0) {
                empleadoService.guardar(new Empleado("Admin", "Sistema", "admin", "admin123", Rol.ADMINISTRADOR));
                empleadoService.guardar(new Empleado("Carlos", "Lopez", "clopez", "1234", Rol.EMPLEADO));
            }
            if (categoriaRepo.count() > 0) {
                return; // ya hay datos
            }

            Categoria electricas = categoriaRepo.save(new Categoria("Electricas", "Herramientas con motor electrico"));
            Categoria manuales = categoriaRepo.save(new Categoria("Manuales", "Herramientas de uso manual"));
            Categoria construccion = categoriaRepo.save(new Categoria("Construccion", "Equipos para obra"));

            herramientaRepo.save(new Herramienta("Taladro percutor", "Taladro 750W con percusion",
                    electricas, "Bosch", "GSB 550", new BigDecimal("1500.00"), 5));
            herramientaRepo.save(new Herramienta("Amoladora angular", "Amoladora 115mm",
                    electricas, "DeWalt", "DWE4120", new BigDecimal("1200.00"), 4));
            herramientaRepo.save(new Herramienta("Martillo", "Martillo de carpintero",
                    manuales, "Stanley", "STHT51512", new BigDecimal("300.00"), 10));
            herramientaRepo.save(new Herramienta("Juego de llaves", "Set de llaves combinadas",
                    manuales, "Bahco", "111M", new BigDecimal("450.00"), 6));
            herramientaRepo.save(new Herramienta("Hormigonera", "Mezcladora de 130L",
                    construccion, "Lusqtoff", "LHA130", new BigDecimal("3500.00"), 2));
            herramientaRepo.save(new Herramienta("Andamio tubular", "Modulo de andamio 2m",
                    construccion, "Generico", "AT-2", new BigDecimal("800.00"), 8));

            clienteRepo.save(new Cliente("Juan", "Perez", "20-30111222-3", "11-5555-1111",
                    "juan.perez@mail.com", "Av. Siempreviva 742", "PARTICULAR"));
            clienteRepo.save(new Cliente("Maria", "Gomez", "27-28999888-4", "11-5555-2222",
                    "maria.gomez@mail.com", "Calle Falsa 123", "PARTICULAR"));
            Cliente empresa = new Cliente("Constructora", "del Sur", "30-71234567-8", "11-4444-0000",
                    "contacto@constructoradelsur.com", "Parque Industrial Lote 5", "EMPRESA");
            empresa.setRazonSocial("Constructora del Sur S.A.");
            clienteRepo.save(empresa);


        };
    }
}
