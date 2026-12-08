package com.empresa.alquilerherramientas.servicio;

import com.empresa.alquilerherramientas.modelo.Cliente;
import java.util.List;

/**
 * Contrato de la logica de negocio de clientes.
 * (Interface -> permite aplicar DIP: los controladores dependen de la abstraccion.)
 */
public interface ClienteService {
    List<Cliente> listarActivos();
    List<Cliente> buscar(String termino);
    Cliente obtenerPorId(Long id);
    Cliente guardar(Cliente cliente);
    void bajaLogica(Long id);
    void eliminar(Long id);
}
