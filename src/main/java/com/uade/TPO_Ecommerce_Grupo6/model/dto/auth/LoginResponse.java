package com.uade.TPO_Ecommerce_Grupo6.model.dto.auth;

import com.uade.TPO_Ecommerce_Grupo6.model.dto.usuario.UsuarioResponse;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** El usuario va incluido para que el front no tenga que pedirlo despues del login. */
@Getter
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private String tipo;
    private UsuarioResponse usuario;
}
