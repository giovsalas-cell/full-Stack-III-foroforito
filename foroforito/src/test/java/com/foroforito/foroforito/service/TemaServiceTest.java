package com.foroforito.foroforito.service;

import com.foroforito.foroforito.dto.TemaRequest;
import com.foroforito.foroforito.dto.TemaResponse;
import com.foroforito.foroforito.model.Categoria;
import com.foroforito.foroforito.model.Comentario;
import com.foroforito.foroforito.model.Tema;
import com.foroforito.foroforito.repository.CategoriaRepository;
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
class TemaServiceTest {

    @Mock
    private TemaRepository temaRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private ComentarioRepository comentarioRepository;

    @InjectMocks
    private TemaService service;

    private Categoria categoria() {
        return new Categoria(2L, "Terror", "Peliculas de miedo");
    }

    // Un tema activo ya guardado
    private Tema tema(Long id, String estado) {
        Tema t = new Tema();
        t.setIdTema(id);
        t.setTitulo("Mejor pelicula de terror");
        t.setContenido("Cuentenme cual es su favorita");
        t.setEstado(estado);
        t.setIdUsuario(7L);
        t.setCategoria(categoria());
        return t;
    }

    private TemaRequest peticion() {
        return new TemaRequest("Mejor pelicula de terror", "Cuentenme cual es su favorita", 7L, 2L);
    }

    // ---------- crear ----------

    @Test
    void crearGuardaElTemaConSuCategoria() {
        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(categoria()));
        when(temaRepository.save(any(Tema.class))).thenAnswer(inv -> {
            Tema t = inv.getArgument(0);
            t.setIdTema(5L);
            return t;
        });

        TemaResponse respuesta = service.crear(peticion());

        assertEquals(5L, respuesta.idTema());
        assertEquals("Terror", respuesta.categoria());
        assertEquals(7L, respuesta.idUsuario());
    }

    @Test
    void crearConCategoriaInexistenteLanzaBadRequest() {
        when(categoriaRepository.findById(2L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.crear(peticion()));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    // ---------- listar y buscar ----------

    @Test
    void listarDevuelveLosTemasActivosConSuTotalDeComentarios() {
        when(temaRepository.findByEstadoOrderByFechaDesc("ACTIVO")).thenReturn(List.of(tema(5L, "ACTIVO")));
        when(comentarioRepository.countByTemaIdTemaAndEstado(5L, "ACTIVO")).thenReturn(3L);

        List<TemaResponse> lista = service.listar();

        assertEquals(1, lista.size());
        assertEquals(3, lista.get(0).totalComentarios());
    }

    @Test
    void buscarPorIdDevuelveElTema() {
        when(temaRepository.findById(5L)).thenReturn(Optional.of(tema(5L, "ACTIVO")));

        assertEquals("Mejor pelicula de terror", service.buscarPorId(5L).titulo());
    }

    @Test
    void buscarPorIdInexistenteLanzaNoEncontrado() {
        when(temaRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.buscarPorId(99L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void buscarPorIdDeUnTemaBaneadoLanzaNoEncontrado() {
        when(temaRepository.findById(5L)).thenReturn(Optional.of(tema(5L, "BANEADO")));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.buscarPorId(5L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void buscarPorTituloDevuelveLosQueCoinciden() {
        when(temaRepository.findByTituloContainingIgnoreCaseAndEstado("terror", "ACTIVO"))
                .thenReturn(List.of(tema(5L, "ACTIVO")));

        assertEquals(1, service.buscarPorTitulo("terror").size());
    }

    @Test
    void porCategoriaDevuelveLosTemasDeEsaCategoria() {
        when(categoriaRepository.existsById(2L)).thenReturn(true);
        when(temaRepository.findByCategoriaIdCategoriaAndEstado(2L, "ACTIVO"))
                .thenReturn(List.of(tema(5L, "ACTIVO")));

        assertEquals(1, service.porCategoria(2L).size());
    }

    @Test
    void porCategoriaInexistenteLanzaNoEncontrado() {
        when(categoriaRepository.existsById(99L)).thenReturn(false);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.porCategoria(99L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void porUsuarioDevuelveLosTemasDeEseUsuario() {
        when(temaRepository.findByIdUsuarioAndEstado(7L, "ACTIVO")).thenReturn(List.of(tema(5L, "ACTIVO")));

        assertEquals(1, service.porUsuario(7L).size());
    }

    @Test
    void popularesOrdenaPorMasComentarios() {
        when(temaRepository.findByEstadoOrderByFechaDesc("ACTIVO"))
                .thenReturn(List.of(tema(1L, "ACTIVO"), tema(2L, "ACTIVO")));
        when(comentarioRepository.countByTemaIdTemaAndEstado(1L, "ACTIVO")).thenReturn(1L);
        when(comentarioRepository.countByTemaIdTemaAndEstado(2L, "ACTIVO")).thenReturn(9L);

        List<TemaResponse> lista = service.populares();

        assertEquals(2L, lista.get(0).idTema());
        assertEquals(1L, lista.get(1).idTema());
    }

    // ---------- actualizar y eliminar ----------

    @Test
    void actualizarCambiaLosDatosDelTema() {
        Tema t = tema(5L, "ACTIVO");
        when(temaRepository.findById(5L)).thenReturn(Optional.of(t));
        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(categoria()));
        when(temaRepository.save(any(Tema.class))).thenAnswer(inv -> inv.getArgument(0));

        TemaRequest nueva = new TemaRequest("Titulo nuevo del tema", "Contenido nuevo del tema", 7L, 2L);
        TemaResponse respuesta = service.actualizar(5L, nueva);

        assertEquals("Titulo nuevo del tema", respuesta.titulo());
    }

    @Test
    void eliminarBorraElTemaYSusComentarios() {
        Tema t = tema(5L, "ACTIVO");
        List<Comentario> comentarios = List.of();
        when(temaRepository.findById(5L)).thenReturn(Optional.of(t));
        when(comentarioRepository.findByTemaIdTema(5L)).thenReturn(comentarios);

        service.eliminar(5L);

        verify(comentarioRepository).deleteAll(comentarios);
        verify(temaRepository).delete(t);
    }
}