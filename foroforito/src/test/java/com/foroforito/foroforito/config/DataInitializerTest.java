package com.foroforito.foroforito.config;

import com.foroforito.foroforito.model.Categoria;
import com.foroforito.foroforito.repository.CategoriaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DataInitializerTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private DataInitializer inicializador;

    @Test
    void creaLasCincoCategoriasSiNoExisten() {
        when(categoriaRepository.findByNombre(anyString())).thenReturn(Optional.empty());

        inicializador.run();

        verify(categoriaRepository, times(5)).save(any(Categoria.class));
    }

    @Test
    void noDuplicaLasCategoriasQueYaExisten() {
        when(categoriaRepository.findByNombre(anyString()))
                .thenReturn(Optional.of(new Categoria(1L, "Existente", "Ya estaba")));

        inicializador.run();

        verify(categoriaRepository, never()).save(any(Categoria.class));
    }
}