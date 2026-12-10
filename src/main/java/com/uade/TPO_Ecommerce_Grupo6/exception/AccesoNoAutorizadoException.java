package com.uade.TPO_Ecommerce_Grupo6.exception;

/**
 * 403: el usuario esta identificado pero no es el dueño del recurso.
 * (401 es "no se quien sos"; 403 es "se quien sos y no podes hacer esto".)
 */
public class AccesoNoAutorizadoException extends RuntimeException {

    public AccesoNoAutorizadoException(String mensaje) {
        super(mensaje);
    }
}
