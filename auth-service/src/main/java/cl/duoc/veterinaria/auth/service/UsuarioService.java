package cl.duoc.veterinaria.auth.service;

import cl.duoc.veterinaria.auth.dto.PerfilSolicitud;
import cl.duoc.veterinaria.auth.dto.UsuarioEdicionSolicitud;
import cl.duoc.veterinaria.auth.exception.AccesoDenegadoException;
import cl.duoc.veterinaria.auth.exception.ConflictoException;
import cl.duoc.veterinaria.auth.exception.CredencialesInvalidasException;
import cl.duoc.veterinaria.auth.exception.CorreoYaRegistradoException;
import cl.duoc.veterinaria.auth.exception.RecursoNoEncontradoException;
import cl.duoc.veterinaria.auth.model.Rol;
import cl.duoc.veterinaria.auth.model.Usuario;
import cl.duoc.veterinaria.auth.repository.UsuarioRepository;
import cl.duoc.veterinaria.auth.security.UsuarioAutenticado;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class UsuarioService {

    private final UsuarioRepository repositorio;
    private final PasswordEncoder codificadorClave;

    public UsuarioService(UsuarioRepository repositorio, PasswordEncoder codificadorClave) {
        this.repositorio = repositorio;
        this.codificadorClave = codificadorClave;
    }

    @Transactional
    public Usuario crear(String nombre, String email, String clave, Rol rol) {
        String correo = email.trim().toLowerCase();
        if (repositorio.existsByEmail(correo)) {
            throw new CorreoYaRegistradoException();
        }
        Usuario u = new Usuario();
        u.setNombre(nombre.trim());
        u.setEmail(correo);
        u.setHashClave(codificadorClave.encode(clave));
        u.setRol(rol);
        return guardar(u);
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return repositorio.findAll();
    }

    @Transactional(readOnly = true)
    public Usuario perfil(Long id) {
        Usuario u = repositorio.findById(id).orElseThrow(CredencialesInvalidasException::new);
        if (!u.isActivo()) {
            throw new CredencialesInvalidasException();
        }
        return u;
    }

    @Transactional
    public Usuario actualizarPerfil(Long id, PerfilSolicitud solicitud) {
        Usuario u = perfil(id);
        u.setNombre(solicitud.nombre().trim());
        u.setTelefono(textoOpcional(solicitud.telefono()));
        u.setDireccion(textoOpcional(solicitud.direccion()));
        return repositorio.save(u);
    }

    private String textoOpcional(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }

    @Transactional(readOnly = true)
    public Usuario ver(Long id, UsuarioAutenticado yo) {
        verificarDuenoOAdmin(id, yo);
        return buscar(id);
    }

    @Transactional
    public Usuario actualizar(Long id, UsuarioEdicionSolicitud solicitud, UsuarioAutenticado yo) {
        verificarDuenoOAdmin(id, yo);
        if (!yo.esAdmin() && (solicitud.rol() != null || solicitud.activo() != null)) {
            throw new AccesoDenegadoException("Solo un administrador puede cambiar el rol o el estado de una cuenta");
        }
        boolean quitaSuRol = solicitud.rol() != null && solicitud.rol() != Rol.ADMIN;
        if (yo.esAdmin() && id.equals(yo.id()) && (quitaSuRol || Boolean.FALSE.equals(solicitud.activo()))) {
            throw new ConflictoException("Un administrador no puede quitarse su propio rol ni desactivarse");
        }

        Usuario u = buscar(id);
        String correo = solicitud.email().trim().toLowerCase();
        if (!correo.equals(u.getEmail()) && repositorio.existsByEmail(correo)) {
            throw new CorreoYaRegistradoException();
        }
        u.setNombre(solicitud.nombre().trim());
        u.setEmail(correo);
        if (solicitud.clave() != null) {
            u.setHashClave(codificadorClave.encode(solicitud.clave()));
        }
        if (solicitud.rol() != null) {
            u.setRol(solicitud.rol());
        }
        if (solicitud.activo() != null) {
            u.setActivo(solicitud.activo());
        }
        return guardar(u);
    }

    @Transactional
    public void desactivar(Long id, UsuarioAutenticado yo) {
        if (id.equals(yo.id())) {
            throw new ConflictoException("No puedes desactivar tu propia cuenta");
        }
        Usuario u = buscar(id);
        u.setActivo(false);
        repositorio.save(u);
    }

    private Usuario buscar(Long id) {
        return repositorio.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    private void verificarDuenoOAdmin(Long id, UsuarioAutenticado yo) {
        if (!yo.esAdmin() && !id.equals(yo.id())) {
            throw new AccesoDenegadoException("No puedes ver ni modificar la cuenta de otra persona");
        }
    }

    private Usuario guardar(Usuario u) {
        try {
            return repositorio.saveAndFlush(u);
        } catch (DataIntegrityViolationException excepcion) {
            throw new CorreoYaRegistradoException();
        }
    }

    @Transactional(readOnly = true)
    public Map<Rol, Long> resumen() {
        Map<Rol, Long> conteo = new EnumMap<>(Rol.class);
        for (Rol rol : Rol.values()) {
            conteo.put(rol, repositorio.countByActivoTrueAndRol(rol));
        }
        return conteo;
    }
}