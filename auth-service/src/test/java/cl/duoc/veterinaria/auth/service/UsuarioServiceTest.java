package cl.duoc.veterinaria.auth.service;

import cl.duoc.veterinaria.auth.dto.UsuarioEdicionSolicitud;
import cl.duoc.veterinaria.auth.exception.AccesoDenegadoException;
import cl.duoc.veterinaria.auth.exception.ConflictoException;
import cl.duoc.veterinaria.auth.exception.CorreoYaRegistradoException;
import cl.duoc.veterinaria.auth.model.Rol;
import cl.duoc.veterinaria.auth.repository.UsuarioRepository;
import cl.duoc.veterinaria.auth.security.UsuarioAutenticado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repositorio;

    private UsuarioService usuarioService;

    private final UsuarioAutenticado cliente = new UsuarioAutenticado(1L, "Ana", "CLIENTE");
    private final UsuarioAutenticado admin = new UsuarioAutenticado(9L, "Administrador", "ADMIN");

    @BeforeEach
    void crearServicio() {
        usuarioService = new UsuarioService(repositorio, new BCryptPasswordEncoder(4));
    }

    @Test
    void registroConCorreoRepetidoDa409() {
        when(repositorio.existsByEmail("ana@correo.cl")).thenReturn(true);

        assertThrows(CorreoYaRegistradoException.class,
                () -> usuarioService.crear("Ana", "ANA@correo.cl", "clave-segura", Rol.CLIENTE));
        verify(repositorio, never()).saveAndFlush(any());
    }

    @Test
    void clienteNoPuedeVerLaCuentaDeOtroCambiandoElId() {
        assertThrows(AccesoDenegadoException.class, () -> usuarioService.ver(2L, cliente));
        verifyNoInteractions(repositorio);
    }

    @Test
    void clienteNoPuedeDarseElRolAdmin() {
        var solicitud = new UsuarioEdicionSolicitud("Ana", "ana@correo.cl", null, Rol.ADMIN, null);

        assertThrows(AccesoDenegadoException.class, () -> usuarioService.actualizar(1L, solicitud, cliente));
    }

    @Test
    void adminNoPuedeQuitarseSuPropioRol() {
        var solicitud = new UsuarioEdicionSolicitud("Administrador", "admin@correo.cl", null, Rol.CLIENTE, null);

        assertThrows(ConflictoException.class, () -> usuarioService.actualizar(9L, solicitud, admin));
    }
}
