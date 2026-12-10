package com.uade.TPO_Ecommerce_Grupo6.model.dto.producto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** Producto en el listado: sin descripcion ni todas las fotos, solo la principal. */

@Getter
@AllArgsConstructor
public class ProductoResumenResponse {
    private Long id;
    private String nombre;
    private BigDecimal precio;
    private Integer stock;
    private String categoriaNombre;

    // null si no tiene fotos.
    private String imagenPrincipalUrl;
}
