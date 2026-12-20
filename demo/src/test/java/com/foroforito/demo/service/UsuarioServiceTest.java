package com.foroforito.demo.service;

import com.foroforito.demo.dto.LoginRequest;
import com.foroforito.demo.dto.UsuarioRequest;
import com.foroforito.demo.dto.UsuarioResponse;
import com.foroforito.demo.model.Rol;
import com.foroforito.demo.model.Usuario;
import com.foroforito.demo.repository.RolRepository;
import com.foroforito.demo.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.foroforito.demo.dto.UsuarioActualizarRequest;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RolRepository rolRepository;

    @InjectMocks
    private UsuarioService service;

    private UsuarioRequest peticion() {
        return new UsuarioRequest("Ana Perez", "ana@correo.cl", "Clave123!", 1L);
    }

    // Un usuario ya guardado, para las pruebas que lo necesitan
    private Usuario usuarioGuardado() {
        return Usuario.builder()
                .idUsuario(10L)
                .nombre("Ana Perez")
                .correo("ana@correo.cl")
                .contrasena("Clave123!")
                .rol(new Rol(1L, "USUARIO"))
                .build();
    }

    // ---------- crear ----------

    @Test
    void crearGuardaElUsuarioYDevuelveSusDatos() {
        Rol rol = new Rol(1L, "USUARIO");
        when(usuarioRepository.existsByCorreo("ana@correo.cl")).thenReturn(false);
        when(rolRepository.findById(1L)).thenReturn(Optional.of(rol));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setIdUsuario(10L);
            return u;
        });

        UsuarioResponse respuesta = service.crear(peticion());

        assertEquals(10L, respuesta.idUsuario());
        assertEquals("Ana Perez", respuesta.nombre());
        assertEquals("USUARIO", respuesta.rol());
    }

    @Test
    void crearConCorreoRepetidoLanzaConflicto() {
        when(usuarioRepository.existsByCorreo("ana@correo.cl")).thenReturn(true);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.crear(peticion()));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void crearConRolInexistenteLanzaBadRequest() {
        when(usuarioRepository.existsByCorreo("ana@correo.cl")).thenReturn(false);
        when(rolRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.crear(peticion()));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    // ---------- login ----------

    @Test
    void loginConClaveCorrectaDevuelveElUsuario() {
        when(usuarioRepository.findByCorreo("ana@correo.cl")).thenReturn(Optional.of(usuarioGuardado()));

        UsuarioResponse respuesta = service.login(new LoginRequest("ana@correo.cl", "Clave123!"));

        assertEquals("ana@correo.cl", respuesta.correo());
    }

    @Test
    void loginConClaveIncorrectaLanzaNoAutorizado() {
        when(usuarioRepository.findByCorreo("ana@correo.cl")).thenReturn(Optional.of(usuarioGuardado()));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.login(new LoginRequest("ana@correo.cl", "otraClave")));

        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
    }

    @Test
    void loginConCorreoInexistenteLanzaNoAutorizado() {
        when(usuarioRepository.findByCorreo("nadie@correo.cl")).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.login(new LoginRequest("nadie@correo.cl", "x")));

        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
    }

    // ---------- listar y buscar ----------

    @Test
    void listarDevuelveTodosLosUsuarios() {
        when(usuarioRepository.findAll()).thenReturn(List.of(usuarioGuardado()));

        List<UsuarioResponse> lista = service.listar();

        assertEquals(1, lista.size());
        assertEquals("Ana Perez", lista.get(0).nombre());
    }

    @Test
    void buscarPorIdDevuelveElUsuario() {
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(usuarioGuardado()));

        assertEquals("ana@correo.cl", service.buscarPorId(10L).correo());
    }

    @Test
    void buscarPorIdInexistenteLanzaNoEncontrado() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.buscarPorId(99L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void listarPorRolConvierteElNombreAMayusculas() {
        when(usuarioRepository.findByRolNombre("USUARIO")).thenReturn(List.of(usuarioGuardado()));

        assertEquals(1, service.listarPorRol("usuario").size());
    }

    // ---------- eliminar ----------

    @Test
    void eliminarBorraElUsuarioExistente() {
        Usuario u = usuarioGuardado();
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(u));

        service.eliminar(10L);

        verify(usuarioRepository).delete(u);
    }

    // ---------- actualizar ----------

    @Test
    void actualizarSinClaveNuevaConservaLaAnterior() {
        Usuario u = usuarioGuardado();
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(u));
        when(rolRepository.findById(1L)).thenReturn(Optional.of(new Rol(1L, "USUARIO")));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        UsuarioResponse respuesta = service.actualizar(10L,
                new UsuarioActualizarRequest("Ana Maria", "ana@correo.cl", null, 1L));

        assertEquals("Ana Maria", respuesta.nombre());
        assertEquals("Clave123!", u.getContrasena());
    }

    @Test
    void actualizarConClaveNuevaLaCambia() {
        Usuario u = usuarioGuardado();
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(u));
        when(rolRepository.findById(1L)).thenReturn(Optional.of(new Rol(1L, "USUARIO")));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        service.actualizar(10L,
                new UsuarioActualizarRequest("Ana Perez", "ana@correo.cl", "NuevaClave1!", 1L));

        assertEquals("NuevaClave1!", u.getContrasena());
    }

    @Test
    void actualizarConCorreoDeOtroUsuarioLanzaConflicto() {
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(usuarioGuardado()));
        when(usuarioRepository.existsByCorreo("otro@correo.cl")).thenReturn(true);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.actualizar(10L,
                        new UsuarioActualizarRequest("Ana Perez", "otro@correo.cl", null, 1L)));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }

    // ---------- recuperar ----------

    @Test
    void recuperarNoLanzaErrorAunqueElCorreoNoExista() {
        assertDoesNotThrow(() -> service.recuperar("nadie@correo.cl"));
    }
}