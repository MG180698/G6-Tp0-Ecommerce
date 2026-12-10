package com.uade.TPO_Ecommerce_Grupo6.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.uade.TPO_Ecommerce_Grupo6.model.dto.usuario.UsuarioRequest;
import com.uade.TPO_Ecommerce_Grupo6.model.dto.usuario.UsuarioResponse;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.Usuario;
import com.uade.TPO_Ecommerce_Grupo6.service.UsuarioService;

import jakarta.validation.Valid;

/**
 * Modulo 1 — Usuarios: registro (publico) y datos de la propia cuenta.
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // Registro publico: siempre crea un CLIENTE.
    @PostMapping
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody UsuarioRequest request) {
        UsuarioResponse creado = usuarioService.registrar(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // El usuario del token. El front lo pide al cargar la pagina para saber si
    // hay sesion, porque no puede leer la cookie HttpOnly.
    @GetMapping("/me")
    public ResponseEntity<UsuarioResponse> miCuenta(@AuthenticationPrincipal Usuario usuarioAutenticado) {
        return ResponseEntity.ok(usuarioService.buscarPropio(usuarioAutenticado));
    }

    // Solo los datos propios: pedir los de otro usuario da 403.
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable Long id,
                                                       @AuthenticationPrincipal Usuario usuarioAutenticado) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id, usuarioAutenticado));
    }
}
