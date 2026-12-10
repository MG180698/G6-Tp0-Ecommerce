package com.uade.TPO_Ecommerce_Grupo6.exception;

public class CategoriaConProductosException extends RuntimeException {

    public CategoriaConProductosException() {
        super("No se puede eliminar una categoría que tiene productos");
    }
}
