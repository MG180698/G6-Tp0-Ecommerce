package com.uade.TPO_Ecommerce_Grupo6.config;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA_SEGURIDAD = "bearerAuth";

    @Bean
    public OpenAPI customOpenAPI() {
        // Sin addSecurityItem global: si no, Swagger muestra el candado hasta en
        // el login y el catalogo, que son publicos. El candado lo pone
        // candadoSoloEnRutasProtegidas, abajo.
        return new OpenAPI()
                .components(
                        new Components()
                                .addSecuritySchemes(
                                        ESQUEMA_SEGURIDAD,
                                        new SecurityScheme()
                                                .name(ESQUEMA_SEGURIDAD)
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT")
                                                .description(
                                                        "Ingresar el JWT obtenido en POST /api/auth/login")))
                .info(new Info()
                        .title("API REST E-Commerce - Grupo 6")
                        .version("1.0.0")
                        .description(
                                "Documentación de la API REST del e-commerce. "
                                + "Incluye autenticación JWT, catálogo, gestión "
                                + "de productos, imágenes, carrito y checkout.")
                        .contact(new Contact()
                                .name("Grupo 6 - Aplicaciones Interactivas")
                                .email("ecommerce-grupo6@uade.edu.ar"))
                        .license(new License()
                                .name("UADE Academic License")
                                .url("https://www.uade.edu.ar")));
    }

    /**
     * Agrega el candado (bearerAuth) solo a las operaciones que piden sesion.
     * Las publicas son las mismas que en SecurityConfig: login y logout,
     * registro, y los GET del catalogo y de categorias (menos /mios).
     */
    @Bean
    public OpenApiCustomizer candadoSoloEnRutasProtegidas() {
        return openApi -> openApi.getPaths().forEach((ruta, item) ->
                item.readOperationsMap().forEach((metodo, operacion) -> {
                    if (!esPublica(ruta, metodo)) {
                        operacion.addSecurityItem(new SecurityRequirement().addList(ESQUEMA_SEGURIDAD));
                    }
                }));
    }

    private static boolean esPublica(String ruta, PathItem.HttpMethod metodo) {
        if (ruta.startsWith("/api/auth/")) return true;
        if (metodo == PathItem.HttpMethod.POST && ruta.equals("/api/usuarios")) return true;
        boolean esGet = metodo.name().equals(HttpMethod.GET.name());
        return esGet && !ruta.equals("/api/productos/mios")
                && (ruta.startsWith("/api/productos") || ruta.startsWith("/api/categorias"));
    }
}
