package com.alertatemp.usuarios.exception;

// clave actual mala al cambiarla (403, para no confundirlo con el 401 del login)
public class ClaveIncorrectaException extends RuntimeException {
    public ClaveIncorrectaException() {
        super("La clave actual no es correcta");
    }
}
