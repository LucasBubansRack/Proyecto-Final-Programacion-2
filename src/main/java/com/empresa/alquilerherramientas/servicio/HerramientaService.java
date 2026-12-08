package com.empresa.alquilerherramientas.servicio;

import com.empresa.alquilerherramientas.modelo.Herramienta;
import java.util.List;

public interface HerramientaService {
    List<Herramienta> listarActivas();
    List<Herramienta> listarTodas();
    List<Herramienta> buscar(String termino);
    Herramienta obtenerPorId(Long id);
    Herramienta guardar(Herramienta herramienta);
    void darDeBaja(Long id);
}
