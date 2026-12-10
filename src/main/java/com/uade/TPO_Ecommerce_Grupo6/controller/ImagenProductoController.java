package com.uade.TPO_Ecommerce_Grupo6.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.uade.TPO_Ecommerce_Grupo6.model.dto.imagen.ImagenProductoRequest;
import com.uade.TPO_Ecommerce_Grupo6.model.dto.imagen.ImagenProductoResponse;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.Usuario;
import com.uade.TPO_Ecommerce_Grupo6.service.ImagenProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Imágenes de Producto", description = "Endpoints para la gestión de imágenes de publicaciones")
@RestController
@RequestMapping("/api/productos")
public class ImagenProductoController {

    private final ImagenProductoService imagenProductoService;

    public ImagenProductoController(ImagenProductoService imagenProductoService) {
        this.imagenProductoService = imagenProductoService;
    }

    @Operation(summary = "Agregar una foto a una publicación propia")
    @PostMapping("/{id}/imagenes")
    public ResponseEntity<ImagenProductoResponse> agregarImagen(
            @PathVariable("id") Long productoId,
            @Valid @RequestBody ImagenProductoRequest request,
            @AuthenticationPrincipal Usuario usuario) {

        ImagenProductoResponse response = imagenProductoService.agregarImagen(productoId, request, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Quitar una foto de una publicación propia")
    @DeleteMapping("/{id}/imagenes/{imagenId}")
    public ResponseEntity<Void> eliminarImagen(
            @PathVariable("id") Long productoId,
            @PathVariable Long imagenId,
            @AuthenticationPrincipal Usuario usuario) {

        imagenProductoService.eliminarImagen(productoId, imagenId, usuario);
        return ResponseEntity.noContent().build();
    }
}