package com.uade.TPO_Ecommerce_Grupo6.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import com.jayway.jsonpath.JsonPath;

/** Carrito y checkout. */
class CarritoApiTest extends ApiTestBase {

    @Test
    void elCarritoRequiereSesion() throws Exception {
        mvc.perform(get("/api/carrito")).andExpect(status().isUnauthorized());
    }

    @Test
    void agregarCreaElCarritoSiNoExiste() throws Exception {
        String cliente = clienteNuevo();
        long producto = crearProducto("Producto carrito nuevo", 5);

        mvc.perform(get("/api/carrito").header(HttpHeaders.AUTHORIZATION, cliente))
                .andExpect(status().isNotFound());

        agregarAlCarrito(cliente, producto, 2);

        mvc.perform(get("/api/carrito").header(HttpHeaders.AUTHORIZATION, cliente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidadProductos").value(2))
                .andExpect(jsonPath("$.items[0].subtotal").value(2000.0))
                .andExpect(jsonPath("$.total").value(2000.0));
    }

    @Test
    void agregarElMismoProductoSumaLaCantidad() throws Exception {
        String cliente = clienteNuevo();
        long producto = crearProducto("Producto que se suma", 5);

        agregarAlCarrito(cliente, producto, 1);
        agregarAlCarrito(cliente, producto, 2);

        mvc.perform(get("/api/carrito").header(HttpHeaders.AUTHORIZATION, cliente))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].cantidad").value(3));
    }

    @Test
    void cambiarQuitarYVaciar() throws Exception {
        String cliente = clienteNuevo();
        long a = crearProducto("Producto A", 5);
        long b = crearProducto("Producto B", 5);
        agregarAlCarrito(cliente, a, 1);
        agregarAlCarrito(cliente, b, 1);

        mvc.perform(put("/api/carrito/items/" + a)
                        .header(HttpHeaders.AUTHORIZATION, cliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cantidad\":4}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidadProductos").value(5));

        mvc.perform(delete("/api/carrito/items/" + b).header(HttpHeaders.AUTHORIZATION, cliente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1));

        mvc.perform(delete("/api/carrito/items").header(HttpHeaders.AUTHORIZATION, cliente))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/carrito").header(HttpHeaders.AUTHORIZATION, cliente))
                .andExpect(jsonPath("$.items.length()").value(0));
    }

    @Test
    void noSePuedeAgregarMasQueElStock() throws Exception {
        String cliente = clienteNuevo();
        long producto = crearProducto("Producto con poco stock", 2);

        mvc.perform(post("/api/carrito/items")
                        .header(HttpHeaders.AUTHORIZATION, cliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productoId\":" + producto + ",\"cantidad\":3}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.containsString("Stock insuficiente")));
    }

    @Test
    void sumarCantidadesEnormesNoDesbordaElEntero() throws Exception {
        String cliente = clienteNuevo();
        long producto = crearProducto("Producto overflow", 5);
        agregarAlCarrito(cliente, producto, 1);

        // 1 + Integer.MAX_VALUE en int da negativo: antes pasaba la validacion de stock.
        mvc.perform(post("/api/carrito/items")
                        .header(HttpHeaders.AUTHORIZATION, cliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productoId\":" + producto + ",\"cantidad\":" + Integer.MAX_VALUE + "}"))
                .andExpect(status().isConflict());

        mvc.perform(get("/api/carrito").header(HttpHeaders.AUTHORIZATION, cliente))
                .andExpect(jsonPath("$.items[0].cantidad").value(1));
        mvc.perform(get("/api/productos/" + producto)).andExpect(jsonPath("$.stock").value(5));
    }

    @Test
    void unaCantidadInvalidaResponde400() throws Exception {
        String cliente = clienteNuevo();
        long producto = crearProducto("Producto cantidad cero", 2);

        mvc.perform(post("/api/carrito/items")
                        .header(HttpHeaders.AUTHORIZATION, cliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productoId\":" + producto + ",\"cantidad\":0}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void elCheckoutDescuentaElStockYVaciaElCarrito() throws Exception {
        String cliente = clienteNuevo();
        long producto = crearProducto("Producto para comprar", 5);
        agregarAlCarrito(cliente, producto, 2);

        mvc.perform(post("/api/carrito/checkout").header(HttpHeaders.AUTHORIZATION, cliente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidadItemsComprados").value(2))
                .andExpect(jsonPath("$.montoTotal").value(2000.0))
                .andExpect(jsonPath("$.mensaje").value("Checkout realizado con éxito"));

        mvc.perform(get("/api/productos/" + producto)).andExpect(jsonPath("$.stock").value(3));
        mvc.perform(get("/api/carrito").header(HttpHeaders.AUTHORIZATION, cliente))
                .andExpect(jsonPath("$.items.length()").value(0));
    }

    @Test
    void elCheckoutConElCarritoVacioResponde400() throws Exception {
        String cliente = clienteNuevo();
        long producto = crearProducto("Producto que se quita", 5);
        agregarAlCarrito(cliente, producto, 1);
        mvc.perform(delete("/api/carrito/items").header(HttpHeaders.AUTHORIZATION, cliente));

        mvc.perform(post("/api/carrito/checkout").header(HttpHeaders.AUTHORIZATION, cliente))
                .andExpect(status().isBadRequest());
    }

    @Test
    void siUnProductoSeQuedoSinStockNoSeDescuentaNinguno() throws Exception {
        String cliente = clienteNuevo();
        long conStock = crearProducto("Producto que alcanza", 5);
        long sinStock = crearProducto("Producto que no alcanza", 1);
        agregarAlCarrito(cliente, conStock, 2);
        agregarAlCarrito(cliente, sinStock, 1);

        // Otro cliente compra la ultima unidad antes.
        String otro = clienteNuevo();
        agregarAlCarrito(otro, sinStock, 1);
        mvc.perform(post("/api/carrito/checkout").header(HttpHeaders.AUTHORIZATION, otro))
                .andExpect(status().isOk());

        mvc.perform(post("/api/carrito/checkout").header(HttpHeaders.AUTHORIZATION, cliente))
                .andExpect(status().isConflict());

        // Todo o nada: el que tenia stock no se toco y el carrito sigue igual.
        mvc.perform(get("/api/productos/" + conStock)).andExpect(jsonPath("$.stock").value(5));
        mvc.perform(get("/api/carrito").header(HttpHeaders.AUTHORIZATION, cliente))
                .andExpect(jsonPath("$.items.length()").value(2));
    }

    @Test
    void dosCheckoutsSimultaneosNoVendenMasQueElStock() throws Exception {
        int stock = 3;
        int compradores = 4;
        long producto = crearProducto("Ultimas unidades", stock);

        List<String> tokens = new ArrayList<>();
        for (int i = 0; i < compradores; i++) {
            String token = clienteNuevo();
            agregarAlCarrito(token, producto, stock);
            tokens.add(token);
        }

        // Todos aprietan "Comprar" a la vez.
        CountDownLatch largada = new CountDownLatch(1);
        ExecutorService hilos = Executors.newFixedThreadPool(compradores);
        List<Future<Integer>> resultados = new ArrayList<>();
        for (String token : tokens) {
            resultados.add(hilos.submit(() -> {
                largada.await();
                return mvc.perform(post("/api/carrito/checkout").header(HttpHeaders.AUTHORIZATION, token))
                        .andReturn().getResponse().getStatus();
            }));
        }
        largada.countDown();

        List<Integer> estados = new ArrayList<>();
        for (Future<Integer> resultado : resultados) {
            estados.add(resultado.get());
        }
        hilos.shutdown();

        // Una sola compra sale bien; el resto, 409 (sin stock o por @Version).
        assertThat(estados).containsOnly(200, 409);
        assertThat(estados).filteredOn(e -> e == 200).hasSize(1);
        String detalle = mvc.perform(get("/api/productos/" + producto)).andReturn().getResponse().getContentAsString();
        assertThat((Integer) JsonPath.read(detalle, "$.stock")).isZero();
    }
}
