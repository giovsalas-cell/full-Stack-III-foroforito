package com.foroforito.foroforito.service;

import com.foroforito.foroforito.dto.ComentarioRequest;
import com.foroforito.foroforito.dto.ComentarioResponse;
import com.foroforito.foroforito.model.Comentario;
import com.foroforito.foroforito.model.Tema;
import com.foroforito.foroforito.repository.ComentarioRepository;
import com.foroforito.foroforito.repository.TemaRepository;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ComentarioServiceTest {

    @Mock
    private ComentarioRepository comentarioRepository;

    @Mock
    private TemaRepository temaRepository;

    @InjectMocks
    private ComentarioService service;

    private Tema tema(String estado) {
        Tema t = new Tema();
        t.setIdTema(5L);
        t.setEstado(estado);
        return t;
    }

    private Comentario comentario() {
        Comentario c = new Comentario();
        c.setIdComentario(1L);
        c.setContenido("Muy buena pelicula");
        c.setEstado("ACTIVO");
        c.setIdUsuario(7L);
        c.setTema(tema("ACTIVO"));
        return c;
    }

    @Test
    void crearGuardaElComentarioEnElTema() {
        when(temaRepository.findById(5L)).thenReturn(Optional.of(tema("ACTIVO")));
        when(comentarioRepository.save(any(Comentario.class))).thenAnswer(inv -> {
            Comentario c = inv.getArgument(0);
            c.setIdComentario(1L);
            return c;
        });

        ComentarioResponse respuesta = service.crear(5L, new ComentarioRequest("Muy buena pelicula", 7L));

        assertEquals(1L, respuesta.idComentario());
        assertEquals(5L, respuesta.idTema());
        assertEquals("Muy buena pelicula", respuesta.contenido());
    }

    @Test
    void crearEnUnTemaInexistenteLanzaNoEncontrado() {
        when(temaRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.crear(99L, new ComentarioRequest("Hola", 7L)));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void crearEnUnTemaBaneadoLanzaNoEncontrado() {
        when(temaRepository.findById(5L)).thenReturn(Optional.of(tema("BANEADO")));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.crear(5L, new ComentarioRequest("Hola", 7L)));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void listarPorTemaDevuelveLosComentariosActivos() {
        when(temaRepository.findById(5L)).thenReturn(Optional.of(tema("ACTIVO")));
        when(comentarioRepository.findByTemaIdTemaAndEstadoOrderByFechaAsc(5L, "ACTIVO"))
                .thenReturn(List.of(comentario()));

        List<ComentarioResponse> lista = service.listarPorTema(5L);

        assertEquals(1, lista.size());
        assertEquals("Muy buena pelicula", lista.get(0).contenido());
    }

    @Test
    void eliminarBorraElComentarioExistente() {
        Comentario c = comentario();
        when(comentarioRepository.findById(1L)).thenReturn(Optional.of(c));

        service.eliminar(1L);

        verify(comentarioRepository).delete(c);
    }

    @Test
    void eliminarInexistenteLanzaNoEncontrado() {
        when(comentarioRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.eliminar(99L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }
}