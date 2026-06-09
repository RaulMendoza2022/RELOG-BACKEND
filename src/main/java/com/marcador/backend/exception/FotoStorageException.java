package com.marcador.backend.exception;

public class FotoStorageException extends RuntimeException {

    private final String errorCode;

    public FotoStorageException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
