package com.foroforito.foroforito.controller;

import com.foroforito.foroforito.dto.CategoriaResponse;
import com.foroforito.foroforito.dto.ComentarioResponse;
import com.foroforito.foroforito.dto.TemaResponse;
import com.foroforito.foroforito.exception.GlobalExceptionHandler;
import com.foroforito.foroforito.service.CategoriaService;
import com.foroforito.foroforito.service.ComentarioService;
import com.foroforito.foroforito.service.TemaService;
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
class ForoControllersTest {

    @Mock
    private TemaService temaService;

    @Mock
    private ComentarioService comentarioService;

    @Mock
    private CategoriaService categoriaService;

    @InjectMocks
    private TemaController temaController;

    @InjectMocks
    private ComentarioController comentarioController;

    @InjectMocks
    private CategoriaController categoriaController;

    private MockMvc mvc;

    private static final String JSON_TEMA = "{\"titulo\":\"Mejor pelicula de terror\",\"contenido\":\"Cuentenme cual es su favorita\","
            + "\"idUsuario\":7,\"idCategoria\":2}";

    private TemaResponse tema() {
        return new TemaResponse(5L, "Mejor pelicula de terror", "Cuentenme cual es su favorita",
                null, "ACTIVO", 7L, "Terror", 0);
    }

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.standaloneSetup(temaController, comentarioController, categoriaController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // ---------- temas ----------

    @Test
    void postTemaDevuelve201() throws Exception {
        when(temaService.crear(any())).thenReturn(tema());

        mvc.perform(post("/api/temas").contentType(MediaType.APPLICATION_JSON).content(JSON_TEMA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idTema").value(5));
    }

    @Test
    void postTemaConDatosInvalidosDevuelve400() throws Exception {
        String malo = "{\"titulo\":\"\",\"contenido\":\"corto\",\"idUsuario\":7,\"idCategoria\":2}";

        mvc.perform(post("/api/temas").contentType(MediaType.APPLICATION_JSON).content(malo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.titulo").exists());
    }

    @Test
    void getTemasDevuelveLaLista() throws Exception {
        when(temaService.listar()).thenReturn(List.of(tema()));

        mvc.perform(get("/api/temas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categoria").value("Terror"));
    }

    @Test
    void getTemaPorIdDevuelveElTema() throws Exception {
        when(temaService.buscarPorId(5L)).thenReturn(tema());

        mvc.perform(get("/api/temas/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Mejor pelicula de terror"));
    }

    @Test
    void getTemaInexistenteDevuelve404() throws Exception {
        when(temaService.buscarPorId(99L)).thenThrow(
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Tema no encontrado"));

        mvc.perform(get("/api/temas/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getBuscarPorTextoDevuelveLosQueCoinciden() throws Exception {
        when(temaService.buscarPorTitulo("terror")).thenReturn(List.of(tema()));

        mvc.perform(get("/api/temas/buscar").param("texto", "terror"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idTema").value(5));
    }

    @Test
    void getPorCategoriaDevuelveLaLista() throws Exception {
        when(temaService.porCategoria(2L)).thenReturn(List.of(tema()));

        mvc.perform(get("/api/temas/categoria/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categoria").value("Terror"));
    }

    @Test
    void getPorUsuarioDevuelveLaLista() throws Exception {
        when(temaService.porUsuario(7L)).thenReturn(List.of(tema()));

        mvc.perform(get("/api/temas/usuario/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idUsuario").value(7));
    }

    @Test
    void getPopularesDevuelveLaLista() throws Exception {
        when(temaService.populares()).thenReturn(List.of(tema()));

        mvc.perform(get("/api/temas/populares"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idTema").value(5));
    }

    @Test
    void putTemaDevuelveElTemaModificado() throws Exception {
        when(temaService.actualizar(any(), any())).thenReturn(tema());

        mvc.perform(put("/api/temas/5").contentType(MediaType.APPLICATION_JSON).content(JSON_TEMA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idTema").value(5));
    }

    @Test
    void deleteTemaDevuelve204() throws Exception {
        mvc.perform(delete("/api/temas/5"))
                .andExpect(status().isNoContent());

        verify(temaService).eliminar(5L);
    }

    // ---------- comentarios ----------

    @Test
    void postComentarioDevuelve201() throws Exception {
        when(comentarioService.crear(any(), any())).thenReturn(
                new ComentarioResponse(1L, "Muy buena", null, "ACTIVO", 7L, 5L));

        mvc.perform(post("/api/temas/5/comentarios").contentType(MediaType.APPLICATION_JSON)
                .content("{\"contenido\":\"Muy buena\",\"idUsuario\":7}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idComentario").value(1));
    }

    @Test
    void postComentarioVacioDevuelve400() throws Exception {
        mvc.perform(post("/api/temas/5/comentarios").contentType(MediaType.APPLICATION_JSON)
                .content("{\"contenido\":\"\",\"idUsuario\":7}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getComentariosDelTemaDevuelveLaLista() throws Exception {
        when(comentarioService.listarPorTema(5L)).thenReturn(List.of(
                new ComentarioResponse(1L, "Muy buena", null, "ACTIVO", 7L, 5L)));

        mvc.perform(get("/api/temas/5/comentarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].contenido").value("Muy buena"));
    }

    @Test
    void deleteComentarioDevuelve204() throws Exception {
        mvc.perform(delete("/api/comentarios/1"))
                .andExpect(status().isNoContent());

        verify(comentarioService).eliminar(1L);
    }

    // ---------- categorias ----------

    @Test
    void getCategoriasDevuelveLaLista() throws Exception {
        when(categoriaService.listar()).thenReturn(List.of(new CategoriaResponse(2L, "Terror", "Miedo")));

        mvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Terror"));
    }

    // ---------- manejador de errores ----------

    @Test
    void jsonMalFormadoDevuelve400() throws Exception {
        mvc.perform(post("/api/temas").contentType(MediaType.APPLICATION_JSON).content("{esto no es json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unErrorInesperadoDevuelve500() throws Exception {
        when(temaService.listar()).thenThrow(new RuntimeException("falla inventada"));

        mvc.perform(get("/api/temas"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Error interno"));
    }

    @Test
    void elManejadorTraduceUnChoqueConLaBaseDeDatosA409() {
        var respuesta = new GlobalExceptionHandler().integridad(new DataIntegrityViolationException("duplicado"));

        assertEquals(HttpStatus.CONFLICT, respuesta.getStatusCode());
    }
}