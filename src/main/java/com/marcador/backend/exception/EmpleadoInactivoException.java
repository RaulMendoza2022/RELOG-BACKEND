package com.marcador.backend.exception;

public class EmpleadoInactivoException extends RuntimeException {

    public EmpleadoInactivoException(String mensaje) {
        super(mensaje);
    }
}
