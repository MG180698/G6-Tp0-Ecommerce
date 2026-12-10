package com.uade.TPO_Ecommerce_Grupo6.service;

import java.time.LocalDateTime;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uade.TPO_Ecommerce_Grupo6.exception.AccesoNoAutorizadoException;
import com.uade.TPO_Ecommerce_Grupo6.exception.DatoDuplicadoException;
import com.uade.TPO_Ecommerce_Grupo6.exception.UsuarioNoEncontradoException;
import com.uade.TPO_Ecommerce_Grupo6.model.dto.usuario.UsuarioRequest;
import com.uade.TPO_Ecommerce_Grupo6.model.dto.usuario.UsuarioResponse;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.RolUsuario;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.Usuario;
import com.uade.TPO_Ecommerce_Grupo6.repository.UsuarioRepository;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UsuarioResponse registrar(UsuarioRequest request) {
        // Se valida antes de guardar: si no, el duplicado sale como error crudo de SQL.
        String email = normalizarEmail(request.getEmail());
        if (usuarioRepository.existsByEmail(email)) {
            throw new DatoDuplicadoException("email", email);
        }
        if (usuarioRepository.existsByUsername(request.getUsername())) {
            throw new DatoDuplicadoException("nombre de usuario", request.getUsername());
        }

        Usuario usuario = Usuario.builder()
                .username(request.getUsername())
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .nombre(request.getNombre())
                .apellido(request.getApellido())
                .fechaRegistro(LocalDateTime.now())
                // El rol no lo elige quien se registra: si pudiera, cualquiera seria VENDEDOR.
                .rol(RolUsuario.CLIENTE)
                .build();

        return convertirAResponse(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id, Usuario solicitante) {
        if (!solicitante.getId().equals(id)) {
            throw new AccesoNoAutorizadoException("Solo podés ver los datos de tu propia cuenta");
        }
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException(id));

        return convertirAResponse(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPropio(Usuario solicitante) {
        return buscarPorId(solicitante.getId(), solicitante);
    }

    // "Ana@Mail.com " y "ana@mail.com" son el mismo email (registro y login).
    public static String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private UsuarioResponse convertirAResponse(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombreUsuario(),
                usuario.getEmail(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getFechaRegistro(),
                usuario.getRol());
    }
}
