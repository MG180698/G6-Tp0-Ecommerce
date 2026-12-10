package com.uade.TPO_Ecommerce_Grupo6.exception;

public class StockInsuficienteException extends RuntimeException {

    public StockInsuficienteException(String producto, long solicitado, int disponible) {
        super(
                "Stock insuficiente para '" + producto +
                        "'. Solicitado: " + solicitado +
                        ", disponible: " + disponible
        );
    }
}
