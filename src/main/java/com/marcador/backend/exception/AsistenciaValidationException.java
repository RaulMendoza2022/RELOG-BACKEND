package com.marcador.backend.exception;

public class AsistenciaValidationException extends RuntimeException {

    private final String errorCode;

    public AsistenciaValidationException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
