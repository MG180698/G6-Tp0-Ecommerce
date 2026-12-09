package com.uade.TPO_Ecommerce_Grupo6.config;

import java.io.IOException;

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

import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.uade.TPO_Ecommerce_Grupo6.model.dto.error.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    // El ObjectMapper de Spring ya sabe serializar LocalDateTime (el timestamp de ErrorResponse).
    private final ObjectMapper objectMapper;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter, ObjectMapper objectMapper) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.objectMapper = objectMapper;
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // CORS: permite que el frontend (Vite en localhost:5173) llame a la API desde el navegador.
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // CSRF se deshabilita en APIs REST stateless: el cliente manda el token en cada request.
            .csrf(csrf -> csrf.disable())

            // Sin sesiones en el servidor. Cada request trae toda su informacion.
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Permite el frame para la consola de H2.
            .headers(h -> h.frameOptions(f -> f.disable()))

            // Reglas de autorización (Tarea 5)
            .authorizeHttpRequests(auth -> auth
                // Rutas públicas de autenticación y documentación
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/usuarios").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/productos/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/categorias/**").permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                // Gestión de productos: restringido a usuarios con rol VENDEDOR
                .requestMatchers(HttpMethod.POST, "/api/productos").hasRole("VENDEDOR")
                .requestMatchers(HttpMethod.PUT, "/api/productos/**").hasRole("VENDEDOR")
                .requestMatchers(HttpMethod.DELETE, "/api/productos/**").hasRole("VENDEDOR")

                // Gestión de categorías: también solo VENDEDOR (verlas, GET, es público)
                .requestMatchers(HttpMethod.POST, "/api/categorias/**").hasRole("VENDEDOR")
                .requestMatchers(HttpMethod.PUT, "/api/categorias/**").hasRole("VENDEDOR")
                .requestMatchers(HttpMethod.DELETE, "/api/categorias/**").hasRole("VENDEDOR")

                // Cualquier otra petición requiere autenticación
                .anyRequest().authenticated()
            )

            // Errores de seguridad en JSON, con el mismo formato que GlobalExceptionHandler.
            // Estos errores pasan en los filtros, ANTES de llegar al controller,
            // por eso el @RestControllerAdvice no los puede atrapar.
            .exceptionHandling(ex -> ex
                // 401: no hay token, o el token es invalido/vencido.
                .authenticationEntryPoint(authenticationEntryPoint())
                // 403: hay token valido, pero el rol no alcanza (ej. CLIENTE creando productos).
                .accessDeniedHandler(accessDeniedHandler())
            )

            // Registro del filtro JWT antes del filtro de usuario/contraseña estándar
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Responde 401 cuando se pide una ruta protegida sin estar autenticado.
     */
    @Bean
    AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, authException) -> escribirError(
                request, response, HttpStatus.UNAUTHORIZED,
                "Tenés que iniciar sesión para acceder a este recurso");
    }

    /**
     * Responde 403 cuando el usuario esta autenticado pero no tiene permiso.
     */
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
     * AuthenticationManager que usa AuthService para el login.
     * Spring lo arma solo con el CustomUserDetailsService (unico UserDetailsService)
     * y el PasswordEncoder definido abajo: busca al usuario por email y compara
     * la contraseña con BCrypt.
     */
    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /**
     * Configuracion CORS: que origen, metodos y headers acepta la API.
     */
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    /**
     * BCrypt para hashear las contrasenias.
     */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
