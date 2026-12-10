package com.uade.TPO_Ecommerce_Grupo6.exception;

/** Un dato que tiene que ser unico ya existe (email, username, nombre de categoria): 409. */
public class DatoDuplicadoException extends RuntimeException {

    public DatoDuplicadoException(String campo, String valor) {
        super("Ya existe un usuario con el " + campo + " '" + valor + "'");
    }

    public DatoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
