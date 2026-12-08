package com.empresa.alquilerherramientas.servicio.impl;

import com.empresa.alquilerherramientas.excepciones.RecursoNoEncontradoException;
import com.empresa.alquilerherramientas.modelo.Categoria;
import com.empresa.alquilerherramientas.repositorio.CategoriaRepositorio;
import com.empresa.alquilerherramientas.servicio.CategoriaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepositorio categoriaRepositorio;

    public CategoriaServiceImpl(CategoriaRepositorio categoriaRepositorio) {
        this.categoriaRepositorio = categoriaRepositorio;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Categoria> listar() {
        return categoriaRepositorio.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Categoria obtenerPorId(Long id) {
        return categoriaRepositorio.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe la categoria con id " + id));
    }

    @Override
    @Transactional
    public Categoria guardar(Categoria categoria) {
        return categoriaRepositorio.save(categoria);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        categoriaRepositorio.delete(obtenerPorId(id));
    }
}
