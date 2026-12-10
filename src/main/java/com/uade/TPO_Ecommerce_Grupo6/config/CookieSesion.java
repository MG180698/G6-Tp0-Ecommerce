package com.uade.TPO_Ecommerce_Grupo6.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Cookie con el JWT que deja el login. El navegador la manda sola en cada
 * request y el front nunca ve el token.
 *
 * - HttpOnly: JavaScript no la puede leer, asi que un XSS no la roba.
 * - Secure: solo por HTTPS. Se activa con JWT_COOKIE_SECURE=true en produccion;
 *   en desarrollo va apagado porque Safari no guarda cookies Secure en localhost.
 * - SameSite=Lax: no se manda en un POST/PUT/DELETE que nace en otro sitio
 *   (defensa contra CSRF). localhost:5173 y :8080 son el mismo sitio.
 * - Max-Age igual a la duracion del JWT: vencen juntos.
 */
@Component
public class CookieSesion {

    public static final String NOMBRE = "access_token";

    private final boolean segura;
    private final Duration duracion;

    public CookieSesion(@Value("${jwt.cookie.secure:false}") boolean segura,
                        @Value("${jwt.expiration-ms}") long expiracionMs) {
        this.segura = segura;
        this.duracion = Duration.ofMillis(expiracionMs);
    }

    public ResponseCookie crear(String token) {
        return base(token).maxAge(duracion).build();
    }

    /** Logout: JavaScript no puede borrar una cookie HttpOnly, la pisa el servidor con Max-Age=0. */
    public ResponseCookie borrar() {
        return base("").maxAge(Duration.ZERO).build();
    }

    /** El token de la cookie, o null. */
    public static String leer(HttpServletRequest request) {
        Cookie cookie = WebUtils.getCookie(request, NOMBRE);
        return (cookie != null && !cookie.getValue().isBlank()) ? cookie.getValue() : null;
    }

    private ResponseCookie.ResponseCookieBuilder base(String valor) {
        return ResponseCookie.from(NOMBRE, valor)
                .httpOnly(true)
                .secure(segura)
                .sameSite("Lax")
                .path("/");
    }
}
