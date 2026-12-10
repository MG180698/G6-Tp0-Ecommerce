package com.uade.TPO_Ecommerce_Grupo6.model.entity;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Implementa UserDetails (lo que Spring Security necesita para autenticar), asi
 * CustomUserDetailsService devuelve la entidad directamente.
 */
@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Se lee con getNombreUsuario(): getUsername() es de UserDetails y devuelve el email.
    @Getter(AccessLevel.NONE)
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(nullable = false, length = 50)
    private String apellido;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    // STRING guarda "CLIENTE"/"VENDEDOR" y no la posicion del enum, que
    // cambiaria si se agrega un rol en el medio.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RolUsuario rol;

    public String getNombreUsuario() {
        return username;
    }

    // UserDetails. El login es con email, asi que el identificador es el email.
    @Override
    public String getUsername() {
        return email;
    }

    // hasRole("VENDEDOR") busca la authority "ROLE_VENDEDOR". Sin rol, el mas restrictivo.
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        RolUsuario rolEfectivo = (rol != null) ? rol : RolUsuario.CLIENTE;

        return List.of(new SimpleGrantedAuthority("ROLE_" + rolEfectivo.name()));
    }

    // No se manejan cuentas vencidas ni bloqueadas.

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
