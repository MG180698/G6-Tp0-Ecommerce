package com.uade.TPO_Ecommerce_Grupo6.model.dto.producto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import com.uade.TPO_Ecommerce_Grupo6.model.dto.imagen.ImagenProductoResponse;

/** Detalle del producto. Del vendedor solo va el nombre: nunca la entidad Usuario. */

@Getter
@AllArgsConstructor
public class ProductoDetalleResponse {
    private Long id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private Integer stock;
    private LocalDateTime fechaPublicacion;
    private String categoriaNombre;
    private String vendedorNombre;

    // La principal primero.
    private List<ImagenProductoResponse> imagenes;
}
