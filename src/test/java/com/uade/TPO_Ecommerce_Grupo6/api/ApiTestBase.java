package com.uade.TPO_Ecommerce_Grupo6.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;

/**
 * Base de los tests de punta a punta: controller + service + seguridad + H2,
 * con los datos que carga DatosIniciales.
 *
 * Sin @Transactional a proposito: cada request hace commit como en la app
 * real. Todas las clases comparten el mismo contexto (y la misma base), asi
 * que los tests que cambian datos crean su propio cliente o producto.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class ApiTestBase {

    protected static final String VENDEDOR = "vendedor@demo.com";
    protected static final String CLIENTE = "cliente@demo.com";
    protected static final String PASSWORD = "Demo1234";

    @Autowired
    protected MockMvc mvc;

    protected MvcResult login(String email, String password) throws Exception {
        return mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("email", email, "password", password)))
                .andExpect(status().isOk())
                .andReturn();
    }

    /** "Bearer eyJ..." listo para el header Authorization. */
    protected String token(String email, String password) throws Exception {
        return "Bearer " + JsonPath.read(login(email, password).getResponse().getContentAsString(), "$.token");
    }

    protected String tokenVendedor() throws Exception {
        return token(VENDEDOR, PASSWORD);
    }

    protected String tokenCliente() throws Exception {
        return token(CLIENTE, PASSWORD);
    }

    /** Registra un cliente con email unico y devuelve su token. */
    protected String clienteNuevo() throws Exception {
        String sufijo = UUID.randomUUID().toString().substring(0, 8);
        String email = "test-" + sufijo + "@mail.com";
        mvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("username", "test-" + sufijo, "email", email, "password", "secreta1",
                                "nombre", "Te", "apellido", "St")))
                .andExpect(status().isCreated());
        return token(email, "secreta1");
    }

    /** Publica un producto del vendedor demo en la categoria 1 y devuelve su id. */
    protected long crearProducto(String nombre, int stock) throws Exception {
        String cuerpo = mvc.perform(post("/api/productos")
                        .header(HttpHeaders.AUTHORIZATION, tokenVendedor())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"" + nombre + "\",\"descripcion\":\"Producto de prueba\","
                                + "\"precio\":1000,\"stock\":" + stock + ",\"categoriaId\":1}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(cuerpo, "$.id")).longValue();
    }

    protected void agregarAlCarrito(String token, long productoId, int cantidad) throws Exception {
        mvc.perform(post("/api/carrito/items")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productoId\":" + productoId + ",\"cantidad\":" + cantidad + "}"))
                .andExpect(status().isOk());
    }

    /** {"clave1":"valor1","clave2":"valor2",...} con valores de texto. */
    protected static String json(String... clavesYValores) {
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < clavesYValores.length; i += 2) {
            if (i > 0) sb.append(',');
            sb.append('"').append(clavesYValores[i]).append("\":\"").append(clavesYValores[i + 1]).append('"');
        }
        return sb.append('}').toString();
    }
}
