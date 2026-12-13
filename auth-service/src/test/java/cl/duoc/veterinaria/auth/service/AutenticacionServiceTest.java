package cl.duoc.veterinaria.auth.service;

import cl.duoc.veterinaria.auth.dto.InicioSesionSolicitud;
import cl.duoc.veterinaria.auth.dto.InicioSesionRespuesta;
import cl.duoc.veterinaria.auth.exception.CredencialesInvalidasException;
import cl.duoc.veterinaria.auth.exception.DemasiadosIntentosException;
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
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AutenticacionServiceTest {

    @Mock
    private UsuarioRepository repositorio;

    private final PasswordEncoder codificador = new BCryptPasswordEncoder(4);
    private final JwtService jwt = new JwtService("clave-de-prueba-con-mas-de-32-caracteres!!", 60,
            "veterinaria-san-marcos", "veterinaria-frontend");
    private AutenticacionService autenticacionService;

    @BeforeEach
    void crearServicio() {
        autenticacionService = new AutenticacionService(repositorio, codificador, jwt, new LimiteIntentosSesion());
    }

    private Usuario ana(boolean activo) {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNombre("Ana");
        u.setEmail("ana@correo.cl");
        u.setHashClave(codificador.encode("clave-segura"));
        u.setRol(Rol.CLIENTE);
        u.setActivo(activo);
        return u;
    }

    @Test
    void inicioSesionCorrectoEntregaUnTokenBearer() {
        when(repositorio.findByEmail("ana@correo.cl")).thenReturn(Optional.of(ana(true)));

        InicioSesionRespuesta respuesta = autenticacionService.iniciarSesion(new InicioSesionSolicitud("  ANA@correo.cl ", "clave-segura"));

        assertEquals("Bearer", respuesta.tipo());
        assertNotNull(respuesta.token());
        assertEquals(Rol.CLIENTE, respuesta.usuario().rol());
    }

    @Test
    void claveIncorrectaYCorreoInexistenteDanElMismoMensaje() {
        when(repositorio.findByEmail("ana@correo.cl")).thenReturn(Optional.of(ana(true)));
        when(repositorio.findByEmail("nadie@correo.cl")).thenReturn(Optional.empty());

        var claveMala = assertThrows(CredencialesInvalidasException.class,
                () -> autenticacionService.iniciarSesion(new InicioSesionSolicitud("ana@correo.cl", "otra-clave")));
        var noExiste = assertThrows(CredencialesInvalidasException.class,
                () -> autenticacionService.iniciarSesion(new InicioSesionSolicitud("nadie@correo.cl", "clave-segura")));

        assertEquals(claveMala.getMessage(), noExiste.getMessage());
    }

    @Test
    void usuarioDesactivadoNoPuedeIniciarSesion() {
        when(repositorio.findByEmail("ana@correo.cl")).thenReturn(Optional.of(ana(false)));

        assertThrows(CredencialesInvalidasException.class,
                () -> autenticacionService.iniciarSesion(new InicioSesionSolicitud("ana@correo.cl", "clave-segura")));
    }

    @Test
    void bloqueaElCorreoDespuesDeCincoIntentosFallidos() {
        when(repositorio.findByEmail(anyString())).thenReturn(Optional.empty());
        InicioSesionSolicitud intento = new InicioSesionSolicitud("ana@correo.cl", "adivinando");

        for (int i = 0; i < 5; i++) {
            assertThrows(CredencialesInvalidasException.class, () -> autenticacionService.iniciarSesion(intento));
        }
        assertThrows(DemasiadosIntentosException.class, () -> autenticacionService.iniciarSesion(intento));
    }
}
