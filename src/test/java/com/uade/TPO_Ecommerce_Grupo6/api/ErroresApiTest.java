package com.uade.TPO_Ecommerce_Grupo6.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

/** Los errores de la peticion responden JSON con el codigo correcto, nunca 500. */
class ErroresApiTest extends ApiTestBase {

    @Test
    void jsonMalFormadoResponde400() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void idNoNumericoResponde400() throws Exception {
        mvc.perform(get("/api/productos/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void rutaInexistenteResponde404() throws Exception {
        mvc.perform(get("/api/no-existe").header(HttpHeaders.AUTHORIZATION, tokenCliente()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void metodoNoPermitidoResponde405() throws Exception {
        mvc.perform(patch("/api/carrito").header(HttpHeaders.AUTHORIZATION, tokenCliente()))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));
    }

    @Test
    void contentTypeNoSoportadoResponde415() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("hola"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));
    }

    @Test
    void losErroresNoExponenLaTrazaDeJava() throws Exception {
        mvc.perform(get("/api/productos/999999"))
                .andExpect(jsonPath("$.trace").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }
}
