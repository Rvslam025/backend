package cl.duoc.veterinaria.auth.service;

import cl.duoc.veterinaria.auth.dto.InicioSesionRespuesta;
import cl.duoc.veterinaria.auth.dto.PerfilSolicitud;
import cl.duoc.veterinaria.auth.exception.CredencialesInvalidasException;
import cl.duoc.veterinaria.auth.model.Rol;
import cl.duoc.veterinaria.auth.model.Usuario;
import cl.duoc.veterinaria.auth.repository.UsuarioRepository;
import cl.duoc.veterinaria.auth.security.JwtService;
import cl.duoc.veterinaria.auth.security.LimiteIntentosSesion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PerfilYRenovacionTest {

    @Mock
    private UsuarioRepository repositorio;

    private final JwtService jwt = new JwtService("clave-de-prueba-con-mas-de-32-caracteres!!", 60,
            "veterinaria-san-marcos", "veterinaria-frontend");
    private UsuarioService usuarioService;
    private AutenticacionService autenticacionService;

    @BeforeEach
    void crearServicios() {
        var codificador = new BCryptPasswordEncoder(4);
        usuarioService = new UsuarioService(repositorio, codificador);
        autenticacionService = new AutenticacionService(repositorio, codificador, jwt, new LimiteIntentosSesion());
    }

    private Usuario ana(boolean activo) {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNombre("Ana");
        u.setEmail("ana@correo.cl");
        u.setHashClave("hash");
        u.setRol(Rol.CLIENTE);
        u.setActivo(activo);
        return u;
    }

    @Test
    void actualizaSoloLosDatosPermitidosDelPerfil() {
        Usuario ana = ana(true);
        when(repositorio.findById(1L)).thenReturn(Optional.of(ana));
        when(repositorio.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));

        Usuario actualizado = usuarioService.actualizarPerfil(1L,
                new PerfilSolicitud(" Ana Pérez ", "+56 9 1234 5678", "  "));

        assertEquals("Ana Pérez", actualizado.getNombre());
        assertEquals("+56 9 1234 5678", actualizado.getTelefono());
        assertNull(actualizado.getDireccion());
        assertEquals(Rol.CLIENTE, actualizado.getRol());
        assertEquals("ana@correo.cl", actualizado.getEmail());
    }

    @Test
    void unaCuentaDesactivadaNoPuedeEditarSuPerfil() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(ana(false)));

        assertThrows(CredencialesInvalidasException.class,
                () -> usuarioService.actualizarPerfil(1L, new PerfilSolicitud("Ana", "", "")));
        verify(repositorio, never()).save(any());
    }

    @Test
    void renovarEntregaUnTokenNuevoValido() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(ana(true)));

        InicioSesionRespuesta respuesta = autenticacionService.renovar(1L);

        assertEquals("1", jwt.leer(respuesta.token()).getSubject());
        assertEquals(3600, respuesta.expiraEnSegundos());
    }

    @Test
    void noSeRenuevaElTokenDeUnaCuentaDesactivada() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(ana(false)));

        assertThrows(CredencialesInvalidasException.class, () -> autenticacionService.renovar(1L));
    }
}
