package com.uade.TPO_Ecommerce_Grupo6.repository;

import com.uade.TPO_Ecommerce_Grupo6.model.entity.Carrito;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CarritoRepository extends JpaRepository<Carrito, Long> {

    // Trae el carrito con sus items y el producto de cada uno en una sola
    // consulta. Sin esto, armar el CarritoDTO hacia una consulta por item (N+1).
    @EntityGraph(attributePaths = {"items", "items.producto"})
    Optional<Carrito> findByUsuario_Id(Long usuarioId);

    boolean existsByUsuario_Id(Long usuarioId);
}
