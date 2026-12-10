package com.uade.TPO_Ecommerce_Grupo6.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.uade.TPO_Ecommerce_Grupo6.model.entity.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Spring Data arma la consulta a partir del nombre del metodo.
    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findByUsername(String username);
}
