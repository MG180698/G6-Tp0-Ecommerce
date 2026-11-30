package com.uade.TPO_Ecommerce_Grupo6.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uade.TPO_Ecommerce_Grupo6.config.JwtUtil;
import com.uade.TPO_Ecommerce_Grupo6.model.dto.auth.LoginRequest;
import com.uade.TPO_Ecommerce_Grupo6.model.dto.auth.LoginResponse;
import com.uade.TPO_Ecommerce_Grupo6.model.dto.usuario.UsuarioResponse;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.Usuario;
import com.uade.TPO_Ecommerce_Grupo6.repository.UsuarioRepository;

/**
 * Módulo 2 — Autenticación.
 *
 * Delega la validación de credenciales en el AuthenticationManager de Spring
 * Security (como el modelo de la cátedra). Internamente usa el
 * CustomUserDetailsService para buscar al usuario por email y el PasswordEncoder
 * (BCrypt) para comparar la contraseña.
 */
@Service
@Transactional
public class AuthService {

    private static final String TIPO_TOKEN = "Bearer";

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final JwtUtil jwtUtil;

    public AuthService(AuthenticationManager authenticationManager,
                       UsuarioRepository usuarioRepository,
                       JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Login: valida email + password y devuelve el JWT junto con los datos
     * publicos del usuario.
     *
     * @param request LoginRequest con email y password
     * @return LoginResponse con el token y el usuario (sin password)
     * @throws BadCredentialsException si el email no existe o la password es inválida
     *         (GlobalExceptionHandler la convierte en 401)
     */
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        // Spring Security valida email + password. Si no coinciden, lanza
        // BadCredentialsException (tanto si el email no existe como si la
        // password es incorrecta: no revela cuál de las dos falló).
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        // Ya autenticado: se busca el usuario para armar la respuesta.
        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Email o contraseña incorrectos"));

        // Convertir a DTO (SIN password).
        UsuarioResponse usuarioResponse = new UsuarioResponse(
                usuario.getId(),
                // getNombreUsuario y no getUsername: desde que la entidad
                // implementa UserDetails, getUsername() devuelve el email.
                usuario.getNombreUsuario(),
                usuario.getEmail(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getFechaRegistro(),
                usuario.getRol()
        );

        String token = jwtUtil.generarToken(usuario);
        return new LoginResponse(token, TIPO_TOKEN, usuarioResponse);
    }
}
