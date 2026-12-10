package com.uade.TPO_Ecommerce_Grupo6.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.uade.TPO_Ecommerce_Grupo6.model.entity.ImagenProducto;

@Repository
public interface ImagenProductoRepository extends JpaRepository<ImagenProducto, Long> {

    List<ImagenProducto> findByProductoIdOrderByOrdenAsc(Long productoId);

    // Busca la imagen dentro del producto: /productos/1/imagenes/99 no puede tocar la de otro.
    Optional<ImagenProducto> findByIdAndProductoId(Long id, Long productoId);
}