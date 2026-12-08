package com.empresa.alquilerherramientas.servicio.impl;

import com.empresa.alquilerherramientas.excepciones.RecursoNoEncontradoException;
import com.empresa.alquilerherramientas.excepciones.ReglaNegocioException;
import com.empresa.alquilerherramientas.modelo.Cliente;
import com.empresa.alquilerherramientas.repositorio.ClienteRepositorio;
import com.empresa.alquilerherramientas.servicio.ClienteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepositorio clienteRepositorio;

    // Inyeccion por constructor (recomendada para DIP y testeo).
    public ClienteServiceImpl(ClienteRepositorio clienteRepositorio) {
        this.clienteRepositorio = clienteRepositorio;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cliente> listarActivos() {
        return clienteRepositorio.findByActivoTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cliente> buscar(String termino) {
        if (termino == null || termino.isBlank()) {
            return listarActivos();
        }
        return clienteRepositorio
            .findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCaseOrCuilCuitContainingIgnoreCase(
                termino, termino, termino);
    }

    @Override
    @Transactional(readOnly = true)
    public Cliente obtenerPorId(Long id) {
        return clienteRepositorio.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe el cliente con id " + id));
    }

    @Override
    @Transactional
    public Cliente guardar(Cliente cliente) {
        // Regla 1: datos obligatorios
        if (cliente.getNombre() == null || cliente.getNombre().isBlank()
                || cliente.getApellido() == null || cliente.getApellido().isBlank()) {
            throw new ReglaNegocioException("El nombre y el apellido del cliente son obligatorios.");
        }
        if (cliente.getActivo() == null) {
            cliente.setActivo(true);
        }
        return clienteRepositorio.save(cliente);
    }

    @Override
    @Transactional
    public void bajaLogica(Long id) {
        Cliente cliente = obtenerPorId(id);
        cliente.setActivo(false);
        clienteRepositorio.save(cliente);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Cliente cliente = obtenerPorId(id);
        if (cliente.getPrestamos() != null && !cliente.getPrestamos().isEmpty()) {
            throw new ReglaNegocioException(
                "No se puede eliminar el cliente porque tiene prestamos asociados. Realice una baja logica.");
        }
        clienteRepositorio.delete(cliente);
    }
}
