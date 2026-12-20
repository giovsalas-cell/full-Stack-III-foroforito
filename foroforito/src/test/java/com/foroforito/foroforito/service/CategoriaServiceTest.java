package com.foroforito.foroforito.service;

import com.foroforito.foroforito.dto.CategoriaResponse;
import com.foroforito.foroforito.model.Categoria;
import com.foroforito.foroforito.repository.CategoriaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService service;

    @Test
    void listarConvierteLasCategoriasARespuesta() {
        when(categoriaRepository.findAll()).thenReturn(List.of(new Categoria(2L, "Terror", "Peliculas de miedo")));

        List<CategoriaResponse> lista = service.listar();

        assertEquals(1, lista.size());
        assertEquals("Terror", lista.get(0).nombre());
        assertEquals("Peliculas de miedo", lista.get(0).descripcion());
    }
}