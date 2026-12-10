package com.uade.TPO_Ecommerce_Grupo6.repository;

import com.uade.TPO_Ecommerce_Grupo6.model.entity.ItemCarrito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ItemCarritoRepository extends JpaRepository<ItemCarrito, Long> {

    Optional<ItemCarrito> findByCarrito_IdAndProducto_Id(
            Long carritoId,
            Long productoId
    );

    // Saca el producto de todos los carritos en un solo DELETE (antes de borrarlo).
    @Modifying
    @Query("DELETE FROM ItemCarrito i WHERE i.producto.id = :productoId")
    int eliminarPorProducto(@Param("productoId") Long productoId);
}
