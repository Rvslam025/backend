package cl.duoc.veterinaria.auth.service;

import cl.duoc.veterinaria.auth.dto.InicioSesionSolicitud;
import cl.duoc.veterinaria.auth.dto.InicioSesionRespuesta;
import cl.duoc.veterinaria.auth.dto.UsuarioRespuesta;
import cl.duoc.veterinaria.auth.exception.CredencialesInvalidasException;
import cl.duoc.veterinaria.auth.model.Usuario;
import cl.duoc.veterinaria.auth.repository.UsuarioRepository;
import cl.duoc.veterinaria.auth.security.JwtService;
import cl.duoc.veterinaria.auth.security.LimiteIntentosSesion;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AutenticacionService {

    private final UsuarioRepository repositorio;
    private final PasswordEncoder codificadorClave;
    private final JwtService jwtService;
    private final LimiteIntentosSesion limiteIntentos;
    private final String hashFalso;

    public AutenticacionService(UsuarioRepository repositorio, PasswordEncoder codificadorClave, JwtService jwtService,
                       LimiteIntentosSesion limiteIntentos) {
        this.repositorio = repositorio;
        this.codificadorClave = codificadorClave;
        this.jwtService = jwtService;
        this.limiteIntentos = limiteIntentos;
        this.hashFalso = codificadorClave.encode("clave-falsa-para-igualar-tiempos");
    }

    public InicioSesionRespuesta iniciarSesion(InicioSesionSolicitud solicitud) {
        String correo = solicitud.email().trim().toLowerCase();
        limiteIntentos.verificar(correo);

        Usuario u = repositorio.findByEmail(correo).orElse(null);
        String hash = (u != null) ? u.getHashClave() : hashFalso;
        boolean claveCorrecta = codificadorClave.matches(solicitud.clave(), hash);

        if (u == null || !claveCorrecta || !u.isActivo()) {
            limiteIntentos.registrarFallo(correo);
            throw new CredencialesInvalidasException();
        }
        limiteIntentos.limpiar(correo);
        return respuesta(u);
    }

    public InicioSesionRespuesta renovar(Long idUsuario) {
        Usuario u = repositorio.findById(idUsuario).orElseThrow(CredencialesInvalidasException::new);
        if (!u.isActivo()) {
            throw new CredencialesInvalidasException();
        }
        return respuesta(u);
    }

    private InicioSesionRespuesta respuesta(Usuario u) {
        return new InicioSesionRespuesta(jwtService.generarToken(u), "Bearer",
                jwtService.getExpiracionSegundos(), UsuarioRespuesta.desde(u));
    }
}