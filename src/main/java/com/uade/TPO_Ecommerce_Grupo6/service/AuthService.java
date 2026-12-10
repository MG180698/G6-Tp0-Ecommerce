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
 * Login. Las credenciales las valida el AuthenticationManager de Spring
 * Security, que usa CustomUserDetailsService (busca por email) y BCrypt.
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

    /** @throws BadCredentialsException si el email no existe o la contraseña no coincide (401) */
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        String email = UsuarioService.normalizarEmail(request.getEmail());
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.getPassword()));

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Email o contraseña incorrectos"));

        UsuarioResponse usuarioResponse = new UsuarioResponse(
                usuario.getId(),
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
