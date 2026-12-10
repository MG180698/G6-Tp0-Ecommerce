package com.uade.TPO_Ecommerce_Grupo6.config;

import java.io.IOException;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.uade.TPO_Ecommerce_Grupo6.model.dto.error.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ObjectMapper objectMapper;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter, ObjectMapper objectMapper) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.objectMapper = objectMapper;
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // CSRF deshabilitado: la cookie del token es SameSite=Lax (CookieSesion),
            // asi que el navegador no la manda en un POST/PUT/DELETE que nace en
            // otro sitio. Con el header Bearer no hay riesgo de CSRF.
            .csrf(csrf -> csrf.disable())

            // Stateless: no hay sesion en el servidor, cada request trae su token.
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // La consola de H2 usa frames: se permiten solo desde el mismo origen.
            .headers(h -> h.frameOptions(f -> f.sameOrigin()))

            // Gana la primera regla que coincide: las mas especificas van primero.
            .authorizeHttpRequests(auth -> auth
                // /error: adonde Spring reenvia los errores; si no es publico, todo error da 401.
                .requestMatchers("/error").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/productos/mios").hasRole("VENDEDOR")

                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/usuarios").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/productos/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/categorias/**").permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                // Productos (incluye sus imagenes) y categorias: solo VENDEDOR.
                .requestMatchers(HttpMethod.POST, "/api/productos", "/api/productos/**").hasRole("VENDEDOR")
                .requestMatchers(HttpMethod.PUT, "/api/productos/**").hasRole("VENDEDOR")
                .requestMatchers(HttpMethod.DELETE, "/api/productos/**").hasRole("VENDEDOR")
                .requestMatchers(HttpMethod.POST, "/api/categorias/**").hasRole("VENDEDOR")
                .requestMatchers(HttpMethod.PUT, "/api/categorias/**").hasRole("VENDEDOR")
                .requestMatchers(HttpMethod.DELETE, "/api/categorias/**").hasRole("VENDEDOR")

                .anyRequest().authenticated()
            )

            // 401 y 403 pasan en los filtros, antes del controller: el
            // @RestControllerAdvice no los ve, asi que se arman aca con el mismo JSON.
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(authenticationEntryPoint())
                .accessDeniedHandler(accessDeniedHandler())
            )

            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /** 401: ruta protegida sin token, o con uno invalido o vencido. */
    @Bean
    AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, authException) -> escribirError(
                request, response, HttpStatus.UNAUTHORIZED,
                "Tenés que iniciar sesión para acceder a este recurso");
    }

    /** 403: hay sesion, pero el rol no alcanza (por ejemplo, un CLIENTE creando productos). */
    @Bean
    AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) -> escribirError(
                request, response, HttpStatus.FORBIDDEN,
                "No tenés permisos para realizar esta acción");
    }

    private void escribirError(HttpServletRequest request, HttpServletResponse response,
                               HttpStatus status, String mensaje) throws IOException {
        ErrorResponse error = new ErrorResponse(mensaje, request.getRequestURI(), status.value());
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getOutputStream(), error);
    }

    /**
     * Lo usa AuthService para el login. Spring lo arma con el
     * CustomUserDetailsService y el PasswordEncoder de abajo.
     */
    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173", "http://127.0.0.1:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        // Necesario para que el navegador guarde y mande la cookie del login.
        // Con credenciales el origen tiene que estar escrito: "*" no se permite.
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    /** BCrypt: hash con sal, nunca se guarda la contraseña en texto plano. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
