package com.empresa.alquilerherramientas.config;

import com.empresa.alquilerherramientas.modelo.Categoria;
import com.empresa.alquilerherramientas.repositorio.CategoriaRepositorio;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

/**
 * Convierte el id (String) que llega del combo del formulario a una entidad
 * Categoria, para poder usar th:field="*{categoria}" directamente.
 */
@Component
public class StringToCategoriaConverter implements Converter<String, Categoria> {

    private final CategoriaRepositorio categoriaRepositorio;

    public StringToCategoriaConverter(CategoriaRepositorio categoriaRepositorio) {
        this.categoriaRepositorio = categoriaRepositorio;
    }

    @Override
    public Categoria convert(String source) {
        if (source == null || source.isBlank() || "null".equals(source)) {
            return null;
        }
        try {
            return categoriaRepositorio.findById(Long.valueOf(source)).orElse(null);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
