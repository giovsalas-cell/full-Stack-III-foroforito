package com.foroforito.admin.service;

import com.foroforito.admin.model.Comentario;
import com.foroforito.admin.model.Tema;
import com.foroforito.admin.repository.ComentarioRepository;
import com.foroforito.admin.repository.TemaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private TemaRepository temaRepository;

    @Mock
    private ComentarioRepository comentarioRepository;

    @InjectMocks
    private AdminService service;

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

    // ---------- consultas ----------

    @Test
    void listarTemasFiltraPorEstado() {
        when(temaRepository.findByEstado("BANEADO")).thenReturn(List.of(tema("BANEADO")));

        assertEquals(1, service.listarTemas("BANEADO").size());
    }

    @Test
    void listarComentariosFiltraPorEstado() {
        when(comentarioRepository.findByEstado("ACTIVO")).thenReturn(List.of(comentario("ACTIVO")));

        assertEquals(1, service.listarComentarios("ACTIVO").size());
    }

    @Test
    void comentariosDeTemaDevuelveLosDeEseTema() {
        when(comentarioRepository.findByIdTema(5L)).thenReturn(List.of(comentario("ACTIVO")));

        assertEquals(5L, service.comentariosDeTema(5L).get(0).getIdTema());
    }

    // ---------- temas ----------

    @Test
    void banearTemaCambiaElEstadoABaneado() {
        when(temaRepository.findById(5L)).thenReturn(Optional.of(tema("ACTIVO")));
        when(temaRepository.save(any(Tema.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals("BANEADO", service.banearTema(5L).getEstado());
    }

    @Test
    void reactivarTemaCambiaElEstadoAActivo() {
        when(temaRepository.findById(5L)).thenReturn(Optional.of(tema("BANEADO")));
        when(temaRepository.save(any(Tema.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals("ACTIVO", service.reactivarTema(5L).getEstado());
    }

    @Test
    void banearTemaInexistenteLanzaNoEncontrado() {
        when(temaRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.banearTema(99L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    // ---------- comentarios ----------

    @Test
    void banearComentarioCambiaElEstadoABaneado() {
        when(comentarioRepository.findById(1L)).thenReturn(Optional.of(comentario("ACTIVO")));
        when(comentarioRepository.save(any(Comentario.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals("BANEADO", service.banearComentario(1L).getEstado());
    }

    @Test
    void reactivarComentarioCambiaElEstadoAActivo() {
        when(comentarioRepository.findById(1L)).thenReturn(Optional.of(comentario("BANEADO")));
        when(comentarioRepository.save(any(Comentario.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals("ACTIVO", service.reactivarComentario(1L).getEstado());
    }

    @Test
    void banearComentarioInexistenteLanzaNoEncontrado() {
        when(comentarioRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.banearComentario(99L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }
}