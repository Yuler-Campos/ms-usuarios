package com.alertatemp.usuarios.exception;

// código de recuperación malo, vencido o con demasiados intentos (400)
public class CodigoInvalidoException extends RuntimeException {
    public CodigoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
