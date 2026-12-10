package com.uade.TPO_Ecommerce_Grupo6.model.dto.producto;
import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public class ImagenProductoResponse {
    private Long id;
    private String url;
    private Integer orden;
}
