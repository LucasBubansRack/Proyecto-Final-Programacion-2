package com.empresa.alquilerherramientas.excepciones;

/**
 * Se lanza al violar una regla de negocio (datos invalidos, operacion no permitida, etc.).
 */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
