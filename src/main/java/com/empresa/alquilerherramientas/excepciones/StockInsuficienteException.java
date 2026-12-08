package com.empresa.alquilerherramientas.excepciones;

/**
 * Se lanza cuando no hay stock disponible suficiente para realizar un prestamo.
 */
public class StockInsuficienteException extends RuntimeException {
    public StockInsuficienteException(String mensaje) {
        super(mensaje);
    }
}
