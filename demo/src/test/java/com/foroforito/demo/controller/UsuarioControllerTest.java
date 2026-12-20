package com.foroforito.demo.controller;

import com.foroforito.demo.dto.UsuarioResponse;
import com.foroforito.demo.exception.GlobalExceptionHandler;
import com.foroforito.demo.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    @Mock
    private UsuarioService service;

    @InjectMocks
    private UsuarioController controller;

    private MockMvc mvc;

    private static final String JSON_USUARIO = "{\"nombre\":\"Ana Perez\",\"correo\":\"ana@correo.cl\",\"contrasena\":\"Clave123!\",\"idRol\":1}";

    private UsuarioResponse respuesta() {
        return new UsuarioResponse(10L, "Ana Perez", "ana@correo.cl", "USUARIO", null);
    }

    @BeforeEach
    void preparar() {
        // Armamos el controlador con su manejador de errores, sin levantar el servidor
        mvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void postCrearDevuelve201() throws Exception {
        when(service.crear(any())).thenReturn(respuesta());

        mvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(JSON_USUARIO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idUsuario").value(10))
                .andExpect(jsonPath("$.rol").value("USUARIO"));
    }

    @Test
    void postCrearConDatosInvalidosDevuelve400() throws Exception {
        String malo = "{\"nombre\":\"\",\"correo\":\"no-es-correo\",\"contrasena\":\"123\",\"idRol\":1}";

        mvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(malo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.correo").exists());
    }

    @Test
    void postCrearConJsonMalFormadoDevuelve400() throws Exception {
        mvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content("{esto no es json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postCrearConCorreoRepetidoDevuelve409() throws Exception {
        when(service.crear(any())).thenThrow(
                new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese correo"));

        mvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(JSON_USUARIO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("Ya existe un usuario con ese correo"));
    }

    @Test
    void getListarDevuelveLaLista() throws Exception {
        when(service.listar()).thenReturn(List.of(respuesta()));

        mvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].correo").value("ana@correo.cl"));
    }

    @Test
    void getBuscarPorIdDevuelveElUsuario() throws Exception {
        when(service.buscarPorId(10L)).thenReturn(respuesta());

        mvc.perform(get("/api/usuarios/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana Perez"));
    }

    @Test
    void getBuscarPorIdInexistenteDevuelve404() throws Exception {
        when(service.buscarPorId(99L)).thenThrow(
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        mvc.perform(get("/api/usuarios/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getPorRolDevuelveLaLista() throws Exception {
        when(service.listarPorRol("USUARIO")).thenReturn(List.of(respuesta()));

        mvc.perform(get("/api/usuarios/rol/USUARIO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].rol").value("USUARIO"));
    }

    @Test
    void putActualizarDevuelveElUsuarioModificado() throws Exception {
        when(service.actualizar(any(), any())).thenReturn(respuesta());

        mvc.perform(put("/api/usuarios/10").contentType(MediaType.APPLICATION_JSON).content(JSON_USUARIO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idUsuario").value(10));
    }

    @Test
    void postRecuperarDevuelve204() throws Exception {
        mvc.perform(post("/api/usuarios/recuperar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"ana@correo.cl\"}"))
                .andExpect(status().isNoContent());

        verify(service).recuperar("ana@correo.cl");
    }

    @Test
    void deleteEliminarDevuelve204() throws Exception {
        mvc.perform(delete("/api/usuarios/10"))
                .andExpect(status().isNoContent());

        verify(service).eliminar(10L);
    }

    @Test
    void postLoginCorrectoDevuelve200() throws Exception {
        when(service.login(any())).thenReturn(respuesta());

        mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"ana@correo.cl\",\"contrasena\":\"Clave123!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("ana@correo.cl"));
    }

    @Test
    void postLoginIncorrectoDevuelve401() throws Exception {
        when(service.login(any())).thenThrow(
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));

        mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"ana@correo.cl\",\"contrasena\":\"mala\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unErrorInesperadoDevuelve500() throws Exception {
        when(service.listar()).thenThrow(new RuntimeException("falla inventada"));

        mvc.perform(get("/api/usuarios"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Error interno"));
    }

    @Test
    void elManejadorTraduceUnChoqueConLaBaseDeDatosA409() {
        var respuesta = new GlobalExceptionHandler().integridad(new DataIntegrityViolationException("duplicado"));

        assertEquals(HttpStatus.CONFLICT, respuesta.getStatusCode());
    }
}