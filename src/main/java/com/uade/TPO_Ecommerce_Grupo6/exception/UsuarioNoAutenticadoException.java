package com.uade.TPO_Ecommerce_Grupo6.exception;

public class UsuarioNoAutenticadoException extends RuntimeException {

    public UsuarioNoAutenticadoException(String mensaje) {
        super(mensaje);
    }
}
