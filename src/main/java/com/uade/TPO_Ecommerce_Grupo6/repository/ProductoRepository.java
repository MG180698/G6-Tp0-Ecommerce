package com.uade.TPO_Ecommerce_Grupo6.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.Producto;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    // @EntityGraph trae imagenes y categoria en la misma consulta (evita N+1).
    // LOWER: H2 distingue mayusculas al ordenar ("ASUS" quedaba antes que "Amazon").
    @EntityGraph(attributePaths = {"imagenes", "categoria"})
    @Query("SELECT p FROM Producto p ORDER BY LOWER(p.nombre) ASC")
    List<Producto> findAllByOrderByNombreAsc();

    @EntityGraph(attributePaths = {"imagenes", "categoria"})
    @Query("SELECT p FROM Producto p WHERE p.categoria.id = ?1 ORDER BY LOWER(p.nombre) ASC")
    List<Producto> findByCategoriaIdOrderByNombreAsc(Long categoriaId);

    @EntityGraph(attributePaths = {"imagenes", "categoria"})
    @Query("SELECT p FROM Producto p WHERE p.usuario.id = ?1 ORDER BY LOWER(p.nombre) ASC")
    List<Producto> findByUsuarioIdOrderByNombreAsc(Long usuarioId);
}