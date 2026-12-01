package com.alertatemp.usuarios.exception;

public class UsuarioDuplicadoException extends RuntimeException {
    public UsuarioDuplicadoException(String usuario) {
        super("Ya existe el usuario " + usuario);
    }
}
