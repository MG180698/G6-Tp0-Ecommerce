package com.uade.TPO_Ecommerce_Grupo6.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.uade.TPO_Ecommerce_Grupo6.config.CookieSesion;
import com.uade.TPO_Ecommerce_Grupo6.model.dto.auth.LoginRequest;
import com.uade.TPO_Ecommerce_Grupo6.model.dto.auth.LoginResponse;
import com.uade.TPO_Ecommerce_Grupo6.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Autenticación", description = "Endpoints de login y gestión de sesión")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final CookieSesion cookieSesion;

    public AuthController(AuthService authService, CookieSesion cookieSesion) {
        this.authService = authService;
        this.cookieSesion = cookieSesion;
    }

    // El token va en la cookie HttpOnly (la usa el front) y tambien en el body,
    // para probar desde Swagger o Postman con Authorization: Bearer.
    @Operation(
            summary = "Autenticar usuario con email y contraseña",
            description = "Deja el JWT en una cookie HttpOnly y tambien lo devuelve en el body "
                    + "para usarlo como Authorization: Bearer <token>")
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse respuesta = authService.login(request);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookieSesion.crear(respuesta.getToken()).toString())
                .body(respuesta);
    }

    // Publico: aunque la sesion ya haya vencido, la cookie se tiene que poder borrar.
    @Operation(summary = "Cerrar sesión (borra la cookie del token)")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookieSesion.borrar().toString())
                .build();
    }
}
