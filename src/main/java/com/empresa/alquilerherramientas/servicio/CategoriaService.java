package com.empresa.alquilerherramientas.servicio;

import com.empresa.alquilerherramientas.modelo.Categoria;
import java.util.List;

public interface CategoriaService {
    List<Categoria> listar();
    Categoria obtenerPorId(Long id);
    Categoria guardar(Categoria categoria);
    void eliminar(Long id);
}
