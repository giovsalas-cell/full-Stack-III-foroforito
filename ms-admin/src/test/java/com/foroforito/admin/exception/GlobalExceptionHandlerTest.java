package com.foroforito.admin.exception;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    // Datos de mentira, solo para provocar errores de validación
    record Entrada(@NotBlank(message = "El nombre es obligatorio") String nombre) {
    }

    // Controlador de mentira, solo existe dentro de esta prueba
    @RestController
    static class ControladorDePrueba {
        @PostMapping("/prueba")
        public String recibir(@Valid @RequestBody Entrada entrada) {
            return entrada.nombre();
        }
    }

    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.standaloneSetup(new ControladorDePrueba())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void datosInvalidosDevuelven400ConElDetalleDelCampo() throws Exception {
        mvc.perform(post("/prueba").contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.nombre").value("El nombre es obligatorio"));
    }

    @Test
    void jsonMalFormadoDevuelve400() throws Exception {
        mvc.perform(post("/prueba").contentType(MediaType.APPLICATION_JSON).content("{esto no es json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Solicitud inválida"));
    }

    @Test
    void unChoqueConLaBaseDeDatosDevuelve409() {
        var respuesta = new GlobalExceptionHandler().integridad(new DataIntegrityViolationException("duplicado"));

        assertEquals(HttpStatus.CONFLICT, respuesta.getStatusCode());
    }
}