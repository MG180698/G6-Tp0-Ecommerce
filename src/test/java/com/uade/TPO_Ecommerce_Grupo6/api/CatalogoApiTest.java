package com.uade.TPO_Ecommerce_Grupo6.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import com.jayway.jsonpath.JsonPath;

/** Catalogo publico, ABM de productos y categorias, e imagenes. */
class CatalogoApiTest extends ApiTestBase {

    // ===== Catalogo publico =====

    @Test
    void elCatalogoEsPublicoYVieneOrdenadoAlfabeticamente() throws Exception {
        String cuerpo = mvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(32)))
                .andReturn().getResponse().getContentAsString();

        List<String> nombres = JsonPath.read(cuerpo, "$[*].nombre");
        List<String> ordenados = new ArrayList<>(nombres);
        ordenados.sort(String.CASE_INSENSITIVE_ORDER);
        assertThat(nombres).isEqualTo(ordenados);
    }

    @Test
    void elListadoNoExponeLaDescripcionNiAlVendedor() throws Exception {
        mvc.perform(get("/api/productos"))
                .andExpect(jsonPath("$[0].descripcion").doesNotExist())
                .andExpect(jsonPath("$[0].usuario").doesNotExist())
                .andExpect(jsonPath("$[0].imagenPrincipalUrl").exists());
    }

    @Test
    void elFiltroPorCategoriaDevuelveSoloEsaCategoria() throws Exception {
        String cuerpo = mvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nombre", hasItems("Celulares", "Notebooks", "Audio",
                        "Gaming", "Tablets", "Accesorios")))
                .andReturn().getResponse().getContentAsString();
        long tablets = ((Number) JsonPath.<List<Object>>read(cuerpo, "$[?(@.nombre == 'Tablets')].id")
                .get(0)).longValue();

        mvc.perform(get("/api/productos").param("categoriaId", String.valueOf(tablets)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[*].categoriaNombre", everyItem(is("Tablets"))));
    }

    @Test
    void elDetalleTraeDescripcionFotosOrdenadasYSoloElNombreDelVendedor() throws Exception {
        long id = idDelProducto("iPad mini 2021 64GB");

        mvc.perform(get("/api/productos/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descripcion").isNotEmpty())
                .andExpect(jsonPath("$.imagenes.length()").value(4))
                .andExpect(jsonPath("$.imagenes[0].orden").value(1))
                .andExpect(jsonPath("$.imagenes[0].url").value("/img/productos/ipad-mini-2021-starlight/1.webp"))
                .andExpect(jsonPath("$.vendedorNombre").isNotEmpty())
                .andExpect(jsonPath("$.usuario").doesNotExist());
    }

    @Test
    void unProductoInexistenteResponde404() throws Exception {
        mvc.perform(get("/api/productos/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/productos/999999"));
    }

    // ===== ABM de productos =====

    @Test
    void elVendedorCreaEditaYBorraUnProducto() throws Exception {
        String vendedor = tokenVendedor();
        long id = crearProducto("Producto ABM", 5);

        mvc.perform(put("/api/productos/" + id)
                        .header(HttpHeaders.AUTHORIZATION, vendedor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Producto ABM editado\",\"descripcion\":\"Nueva\","
                                + "\"precio\":2500.50,\"stock\":7,\"categoriaId\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Producto ABM editado"))
                .andExpect(jsonPath("$.stock").value(7))
                .andExpect(jsonPath("$.categoriaNombre").value("Notebooks"));

        mvc.perform(delete("/api/productos/" + id).header(HttpHeaders.AUTHORIZATION, vendedor))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/productos/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void unClienteNoPuedeCrearProductos() throws Exception {
        mvc.perform(post("/api/productos")
                        .header(HttpHeaders.AUTHORIZATION, tokenCliente())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"X\",\"descripcion\":\"X\",\"precio\":1,\"stock\":1,\"categoriaId\":1}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void sinSesionNoSePuedeCrearUnProducto() throws Exception {
        mvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"X\",\"descripcion\":\"X\",\"precio\":1,\"stock\":1,\"categoriaId\":1}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void misProductosDevuelveLasPublicacionesDelVendedor() throws Exception {
        mvc.perform(get("/api/productos/mios").header(HttpHeaders.AUTHORIZATION, tokenVendedor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(32)));
    }

    @Test
    void misProductosEsSoloParaVendedores() throws Exception {
        mvc.perform(get("/api/productos/mios").header(HttpHeaders.AUTHORIZATION, tokenCliente()))
                .andExpect(status().isForbidden());
    }

    @Test
    void camposInvalidosResponden400ConElDetalle() throws Exception {
        mvc.perform(post("/api/productos")
                        .header(HttpHeaders.AUTHORIZATION, tokenVendedor())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\",\"descripcion\":\"x\",\"precio\":123456789012.5,\"stock\":-1,\"categoriaId\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", org.hamcrest.Matchers.containsString("nombre")))
                .andExpect(jsonPath("$.error", org.hamcrest.Matchers.containsString("precio")))
                .andExpect(jsonPath("$.error", org.hamcrest.Matchers.containsString("stock")));
    }

    @Test
    void elVendedorPuedeBorrarUnProductoQueEstaEnUnCarrito() throws Exception {
        String cliente = clienteNuevo();
        long producto = crearProducto("Producto en un carrito", 3);
        agregarAlCarrito(cliente, producto, 1);

        mvc.perform(delete("/api/productos/" + producto).header(HttpHeaders.AUTHORIZATION, tokenVendedor()))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/carrito").header(HttpHeaders.AUTHORIZATION, cliente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(0));
    }

    // ===== Imagenes =====

    @Test
    void elVendedorAgregaYQuitaUnaFoto() throws Exception {
        String vendedor = tokenVendedor();
        long producto = crearProducto("Producto con foto", 1);

        String alta = mvc.perform(post("/api/productos/" + producto + "/imagenes")
                        .header(HttpHeaders.AUTHORIZATION, vendedor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://ejemplo.com/foto.jpg\",\"orden\":1}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long imagen = ((Number) JsonPath.read(alta, "$.id")).longValue();

        mvc.perform(get("/api/productos/" + producto))
                .andExpect(jsonPath("$.imagenes.length()").value(1));

        mvc.perform(delete("/api/productos/" + producto + "/imagenes/" + imagen)
                        .header(HttpHeaders.AUTHORIZATION, vendedor))
                .andExpect(status().isNoContent());
        mvc.perform(delete("/api/productos/" + producto + "/imagenes/" + imagen)
                        .header(HttpHeaders.AUTHORIZATION, vendedor))
                .andExpect(status().isNotFound());
    }

    @Test
    void unClienteNoPuedeAgregarFotos() throws Exception {
        long producto = idDelProducto("iPhone X 64GB");
        mvc.perform(post("/api/productos/" + producto + "/imagenes")
                        .header(HttpHeaders.AUTHORIZATION, tokenCliente())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://ejemplo.com/foto.jpg\",\"orden\":9}"))
                .andExpect(status().isForbidden());
    }

    // ===== Categorias =====

    @Test
    void elVendedorAdministraCategoriasYNoSeRepitenNombres() throws Exception {
        String vendedor = tokenVendedor();

        String alta = mvc.perform(post("/api/categorias")
                        .header(HttpHeaders.AUTHORIZATION, vendedor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("nombre", "Drones", "descripcion", "Para volar")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(alta, "$.id")).longValue();

        // Mismo nombre con otras mayusculas: 409.
        mvc.perform(post("/api/categorias")
                        .header(HttpHeaders.AUTHORIZATION, vendedor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("nombre", "DRONES", "descripcion", "Repetida")))
                .andExpect(status().isConflict());

        mvc.perform(put("/api/categorias/" + id)
                        .header(HttpHeaders.AUTHORIZATION, vendedor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("nombre", "Drones y camaras", "descripcion", "Editada")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Drones y camaras"));

        mvc.perform(delete("/api/categorias/" + id).header(HttpHeaders.AUTHORIZATION, vendedor))
                .andExpect(status().isNoContent());
    }

    @Test
    void noSePuedeBorrarUnaCategoriaConProductos() throws Exception {
        mvc.perform(delete("/api/categorias/1").header(HttpHeaders.AUTHORIZATION, tokenVendedor()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("No se puede eliminar una categoría que tiene productos"));
    }

    @Test
    void unClienteNoPuedeCrearCategorias() throws Exception {
        mvc.perform(post("/api/categorias")
                        .header(HttpHeaders.AUTHORIZATION, tokenCliente())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("nombre", "Colada", "descripcion", "x")))
                .andExpect(status().isForbidden());
    }

    private long idDelProducto(String nombre) throws Exception {
        String cuerpo = mvc.perform(get("/api/productos")).andReturn().getResponse().getContentAsString();
        List<Number> ids = JsonPath.read(cuerpo, "$[?(@.nombre == '" + nombre + "')].id");
        assertThat(ids).as("producto %s", nombre).hasSize(1);
        return ids.get(0).longValue();
    }
}
