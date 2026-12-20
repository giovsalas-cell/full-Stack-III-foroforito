package com.foroforito.admin.controller;

import com.foroforito.admin.exception.GlobalExceptionHandler;
import com.foroforito.admin.model.Comentario;
import com.foroforito.admin.model.Tema;
import com.foroforito.admin.service.AdminService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    @Mock
    private AdminService service;

    @InjectMocks
    private AdminController controller;

    private MockMvc mvc;

    private Tema tema(String estado) {
        Tema t = new Tema();
        t.setIdTema(5L);
        t.setTitulo("Mejor pelicula de terror");
        t.setEstado(estado);
        return t;
    }

    private Comentario comentario(String estado) {
        Comentario c = new Comentario();
        c.setIdComentario(1L);
        c.setContenido("Muy buena");
        c.setEstado(estado);
        c.setIdTema(5L);
        return c;
    }

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getTemasSinParametroUsaElEstadoActivo() throws Exception {
        when(service.listarTemas("ACTIVO")).thenReturn(List.of(tema("ACTIVO")));

        mvc.perform(get("/api/admin/temas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").value("ACTIVO"));
    }

    @Test
    void getTemasConEstadoBaneadoFiltraPorEse() throws Exception {
        when(service.listarTemas("BANEADO")).thenReturn(List.of(tema("BANEADO")));

        mvc.perform(get("/api/admin/temas").param("estado", "BANEADO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").value("BANEADO"));
    }

    @Test
    void getComentariosDevuelveLaLista() throws Exception {
        when(service.listarComentarios("ACTIVO")).thenReturn(List.of(comentario("ACTIVO")));

        mvc.perform(get("/api/admin/comentarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].contenido").value("Muy buena"));
    }

    @Test
    void getComentariosDeUnTemaDevuelveLaLista() throws Exception {
        when(service.comentariosDeTema(5L)).thenReturn(List.of(comentario("ACTIVO")));

        mvc.perform(get("/api/admin/temas/5/comentarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idTema").value(5));
    }

    @Test
    void putBanearTemaDevuelveElTemaBaneado() throws Exception {
        when(service.banearTema(5L)).thenReturn(tema("BANEADO"));

        mvc.perform(put("/api/admin/temas/5/banear"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("BANEADO"));
    }

    @Test
    void putReactivarTemaDevuelveElTemaActivo() throws Exception {
        when(service.reactivarTema(5L)).thenReturn(tema("ACTIVO"));

        mvc.perform(put("/api/admin/temas/5/reactivar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }

    @Test
    void putBanearComentarioDevuelveElComentarioBaneado() throws Exception {
        when(service.banearComentario(1L)).thenReturn(comentario("BANEADO"));

        mvc.perform(put("/api/admin/comentarios/1/banear"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("BANEADO"));
    }

    @Test
    void putReactivarComentarioDevuelveElComentarioActivo() throws Exception {
        when(service.reactivarComentario(1L)).thenReturn(comentario("ACTIVO"));

        mvc.perform(put("/api/admin/comentarios/1/reactivar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }

    @Test
    void banearUnTemaInexistenteDevuelve404() throws Exception {
        when(service.banearTema(99L)).thenThrow(
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Tema no encontrado"));

        mvc.perform(put("/api/admin/temas/99/banear"))
                .andExpect(status().isNotFound());
    }

    @Test
    void unErrorInesperadoDevuelve500() throws Exception {
        when(service.listarTemas("ACTIVO")).thenThrow(new RuntimeException("falla inventada"));

        mvc.perform(get("/api/admin/temas"))
                .andExpect(status().isInternalServerError());
    }
}
