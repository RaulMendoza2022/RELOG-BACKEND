package com.marcador.backend.exception;

public class EmpleadoNoExisteException extends RuntimeException {

    public EmpleadoNoExisteException(String mensaje) {
        super(mensaje);
    }
}
