package com.empresa.alquilerherramientas.excepciones;

/**
 * Se lanza cuando no se encuentra una entidad por su identificador.
 */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
