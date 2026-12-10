package com.uade.TPO_Ecommerce_Grupo6.model.dto.imagen;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ImagenProductoRequest {

    @NotBlank(message = "La url de la imagen es obligatoria")
    @Size(max = 500, message = "La url no puede superar los 500 caracteres")
    private String url;

    // Opcional: define cual imagen es la principal (la de menor orden)
    @Min(value = 0, message = "El orden no puede ser negativo")
    private Integer orden;
}