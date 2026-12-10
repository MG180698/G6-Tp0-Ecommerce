package com.uade.TPO_Ecommerce_Grupo6.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import com.uade.TPO_Ecommerce_Grupo6.config.JwtUtil;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.RolUsuario;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.Usuario;

import jakarta.servlet.http.Cookie;

/** Registro, login, cookie HttpOnly, logout, /me, 401/403 y CORS. */
class SesionApiTest extends ApiTestBase {

    @Autowired
    private JwtUtil jwtUtil;

    // ===== Registro =====

    @Test
    void elRegistroIgnoraElRolYSiempreCreaUnCliente() throws Exception {
        mvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"colado","email":"Colado@Mail.com","password":"secreta1",
                                 "nombre":"Co","apellido":"Lado","rol":"VENDEDOR"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("CLIENTE"))
                .andExpect(jsonPath("$.email").value("colado@mail.com"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void unEmailRepetidoResponde409() throws Exception {
        mvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("username", "otro", "email", "CLIENTE@demo.com", "password", "secreta1",
                                "nombre", "Otro", "apellido", "Mas")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void unRegistroIncompletoResponde400() throws Exception {
        mvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("username", "", "email", "no-es-un-email", "password", "123")))
                .andExpect(status().isBadRequest());
    }

    // ===== Login y cookie =====

    @Test
    void elLoginDejaElTokenEnUnaCookieHttpOnly() throws Exception {
        String setCookie = login(CLIENTE, PASSWORD).getResponse().getHeader(HttpHeaders.SET_COOKIE);

        assertThat(setCookie)
                .startsWith("access_token=")
                .contains("HttpOnly", "SameSite=Lax", "Path=/", "Max-Age=3600")
                // En desarrollo (jwt.cookie.secure=false) no es Secure, para que ande en http://localhost.
                .doesNotContain("Secure");
    }

    @Test
    void elLoginDevuelveElUsuarioSinPassword() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("email", CLIENTE, "password", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.email").value(CLIENTE))
                .andExpect(jsonPath("$.usuario.rol").value("CLIENTE"))
                .andExpect(jsonPath("$.usuario.password").doesNotExist());
    }

    @Test
    void elLoginNoDistingueMayusculasEnElEmail() throws Exception {
        login("Cliente@Demo.COM", PASSWORD);
    }

    @Test
    void conPasswordIncorrectaResponde401SinCookie() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("email", CLIENTE, "password", "incorrecta")))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE))
                .andExpect(jsonPath("$.error").value("Email o contraseña incorrectos"));
    }

    @Test
    void conUnEmailQueNoExisteResponde401ConElMismoMensaje() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("email", "nadie@demo.com", "password", PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Email o contraseña incorrectos"));
    }

    @Test
    void conLaCookieSolaYaHaySesion() throws Exception {
        mvc.perform(get("/api/usuarios/me").cookie(cookieDe(CLIENTE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(CLIENTE));
    }

    @Test
    void conElHeaderBearerTambienHaySesion() throws Exception {
        mvc.perform(get("/api/usuarios/me").header(HttpHeaders.AUTHORIZATION, tokenCliente()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(CLIENTE));
    }

    @Test
    void sinSesionMeResponde401() throws Exception {
        mvc.perform(get("/api/usuarios/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void unaCookieAdulteradaNoAutentica() throws Exception {
        Cookie cookie = cookieDe(CLIENTE);
        cookie.setValue(cookie.getValue() + "x");
        mvc.perform(get("/api/usuarios/me").cookie(cookie))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void elLogoutBorraLaCookie() throws Exception {
        String setCookie = mvc.perform(post("/api/auth/logout"))
                .andExpect(status().isNoContent())
                .andReturn().getResponse().getHeader(HttpHeaders.SET_COOKIE);

        assertThat(setCookie).startsWith("access_token=;").contains("Max-Age=0", "HttpOnly");
    }

    @Test
    void unTokenDeUnUsuarioQueYaNoExisteNoRompeElCatalogo() throws Exception {
        // Pasa al reiniciar el back con H2 y alguien logueado en el navegador.
        Usuario fantasma = Usuario.builder()
                .email("fantasma@demo.com").password("x").rol(RolUsuario.CLIENTE).build();
        String token = "Bearer " + jwtUtil.generarToken(fantasma);

        mvc.perform(get("/api/productos").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isOk());
        mvc.perform(get("/api/carrito").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isUnauthorized());
    }

    // ===== Datos de usuario =====

    @Test
    void unUsuarioNoPuedeVerLosDatosDeOtro() throws Exception {
        String cuerpo = login(VENDEDOR, PASSWORD).getResponse().getContentAsString();
        Number idVendedor = com.jayway.jsonpath.JsonPath.read(cuerpo, "$.usuario.id");

        mvc.perform(get("/api/usuarios/" + idVendedor).header(HttpHeaders.AUTHORIZATION, tokenCliente()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/usuarios/" + idVendedor).header(HttpHeaders.AUTHORIZATION, tokenVendedor()))
                .andExpect(status().isOk());
    }

    // ===== CORS =====

    @Test
    void elFrontPuedeMandarCredencialesDesdeSuOrigen() throws Exception {
        mvc.perform(options("/api/carrito/items")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, containsString("DELETE")));
    }

    @Test
    void otroOrigenNoEstaAutorizado() throws Exception {
        mvc.perform(options("/api/productos")
                        .header(HttpHeaders.ORIGIN, "http://sitio-malicioso.com")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    private Cookie cookieDe(String email) throws Exception {
        Cookie cookie = login(email, PASSWORD).getResponse().getCookie("access_token");
        assertThat(cookie).isNotNull();
        return cookie;
    }
}
