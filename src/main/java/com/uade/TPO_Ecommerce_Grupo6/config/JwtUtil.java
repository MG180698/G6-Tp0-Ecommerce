package com.uade.TPO_Ecommerce_Grupo6.config;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

/**
 * Genera y valida los JWT (jjwt 0.11.5).
 *
 * Un JWT es header.payload.firma. El payload (email, rol, vencimiento) viaja en
 * Base64 y cualquiera lo puede leer, por eso nunca lleva la contraseña. Lo que
 * lo hace confiable es la firma: si alguien cambia el payload (por ejemplo,
 * CLIENTE por VENDEDOR), la firma deja de coincidir y el token se rechaza.
 */
@Component
public class JwtUtil {

    private static final String CLAIM_ROL = "rol";
    private static final String PREFIJO_ROL = "ROLE_";

    private final SecretKey clave;
    private final JwtParser parser;
    private final long expiracionMs;

    /**
     * @param secretoBase64 clave en Base64, de 256 bits o mas (si no, la app no arranca)
     * @param expiracionMs  duracion del token en milisegundos
     */
    public JwtUtil(@Value("${jwt.secret}") String secretoBase64,
                   @Value("${jwt.expiration-ms}") long expiracionMs) {
        this.clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretoBase64));
        this.expiracionMs = expiracionMs;
        this.parser = Jwts.parserBuilder().setSigningKey(clave).build();
    }

    /** Token con subject = email, claim "rol", emision y vencimiento, firmado con HS256. */
    public String generarToken(UserDetails userDetails) {
        Date ahora = new Date();
        return Jwts.builder()
                .setSubject(userDetails.getUsername())
                .claim(CLAIM_ROL, rolDe(userDetails))
                .setIssuedAt(ahora)
                .setExpiration(new Date(ahora.getTime() + expiracionMs))
                .signWith(clave, SignatureAlgorithm.HS256)
                .compact();
    }

    /** @throws JwtException si el token esta vencido, mal formado o mal firmado */
    public String extraerEmail(String token) {
        return parsear(token).getSubject();
    }

    /** El rol sin el prefijo ROLE_ (por ejemplo "VENDEDOR"). */
    public String extraerRol(String token) {
        return parsear(token).get(CLAIM_ROL, String.class);
    }

    /** true si la firma es correcta y no vencio. Nunca lanza excepcion. */
    public boolean esTokenValido(String token) {
        try {
            parsear(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /** Igual que el anterior, y ademas el token tiene que ser de este usuario. */
    public boolean esTokenValido(String token, UserDetails userDetails) {
        try {
            return userDetails.getUsername().equals(parsear(token).getSubject());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // Unico lugar donde se lee un token: siempre verifica firma y vencimiento.
    private Claims parsear(String token) {
        return parser.parseClaimsJws(token).getBody();
    }

    private String rolDe(UserDetails userDetails) {
        return userDetails.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.startsWith(PREFIJO_ROL) ? a.substring(PREFIJO_ROL.length()) : a)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El usuario " + userDetails.getUsername() + " no tiene ningun rol asignado"));
    }
}
