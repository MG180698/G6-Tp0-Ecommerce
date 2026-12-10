package com.uade.TPO_Ecommerce_Grupo6.exception;

public class ImagenNoEncontradaException extends RuntimeException {

    public ImagenNoEncontradaException(Long imagenId, Long productoId) {
        super("No se encontró la imagen con id " + imagenId + " en el producto " + productoId);
    }
}
