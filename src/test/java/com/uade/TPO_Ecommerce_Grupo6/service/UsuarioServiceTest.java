package com.uade.TPO_Ecommerce_Grupo6.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.uade.TPO_Ecommerce_Grupo6.exception.AccesoNoAutorizadoException;
import com.uade.TPO_Ecommerce_Grupo6.exception.DatoDuplicadoException;
import com.uade.TPO_Ecommerce_Grupo6.model.dto.usuario.UsuarioRequest;
import com.uade.TPO_Ecommerce_Grupo6.model.dto.usuario.UsuarioResponse;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.RolUsuario;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.Usuario;
import com.uade.TPO_Ecommerce_Grupo6.repository.UsuarioRepository;

/** Reglas del registro, con el repository y el encoder simulados (sin base). */
@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void registraUnClienteConElEmailNormalizadoYLaPasswordHasheada() {
        when(passwordEncoder.encode("secreta1")).thenReturn("HASH");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        UsuarioResponse respuesta = usuarioService.registrar(request("  Ana@Mail.COM "));

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(guardado.capture());
        assertThat(guardado.getValue().getEmail()).isEqualTo("ana@mail.com");
        assertThat(guardado.getValue().getPassword()).isEqualTo("HASH");
        assertThat(guardado.getValue().getRol()).isEqualTo(RolUsuario.CLIENTE);
        assertThat(guardado.getValue().getFechaRegistro()).isNotNull();
        assertThat(respuesta.getEmail()).isEqualTo("ana@mail.com");
    }

    @Test
    void noRegistraUnEmailRepetido() {
        when(usuarioRepository.existsByEmail("ana@mail.com")).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.registrar(request("Ana@mail.com")))
                .isInstanceOf(DatoDuplicadoException.class);
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void noRegistraUnNombreDeUsuarioRepetido() {
        when(usuarioRepository.existsByUsername("ana")).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.registrar(request("ana@mail.com")))
                .isInstanceOf(DatoDuplicadoException.class);
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void soloSePuedenVerLosDatosPropios() {
        Usuario ana = Usuario.builder().id(1L).email("ana@mail.com").rol(RolUsuario.CLIENTE).build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(ana));

        assertThat(usuarioService.buscarPropio(ana).getEmail()).isEqualTo("ana@mail.com");
        assertThatThrownBy(() -> usuarioService.buscarPorId(2L, ana))
                .isInstanceOf(AccesoNoAutorizadoException.class);
    }

    @Test
    void normalizarEmailSacaEspaciosYMayusculas() {
        assertThat(UsuarioService.normalizarEmail(" Ana@Mail.COM ")).isEqualTo("ana@mail.com");
        assertThat(UsuarioService.normalizarEmail(null)).isNull();
    }

    private UsuarioRequest request(String email) {
        UsuarioRequest request = new UsuarioRequest();
        request.setUsername("ana");
        request.setEmail(email);
        request.setPassword("secreta1");
        request.setNombre("Ana");
        request.setApellido("Perez");
        return request;
    }
}
