package cl.duoc.veterinaria.auth.config;

import cl.duoc.veterinaria.auth.model.Rol;
import cl.duoc.veterinaria.auth.repository.UsuarioRepository;
import cl.duoc.veterinaria.auth.service.UsuarioService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class InicializadorDatos implements CommandLineRunner {

    private final UsuarioRepository repositorio;
    private final UsuarioService usuarioService;
    private final String nombre;
    private final String correo;
    private final String clave;

    public InicializadorDatos(UsuarioRepository repositorio, UsuarioService usuarioService,
                           @Value("${app.admin.nombre}") String nombre,
                           @Value("${app.admin.correo}") String correo,
                           @Value("${app.admin.clave}") String clave) {
        this.repositorio = repositorio;
        this.usuarioService = usuarioService;
        this.nombre = nombre;
        this.correo = correo;
        this.clave = clave;
    }

    @Override
    public void run(String... argumentos) {
        if (correo == null || correo.isBlank() || clave == null || clave.isBlank()) {
            throw new IllegalStateException("Faltan ADMIN_EMAIL o ADMIN_PASSWORD en las variables de entorno");
        }
        if (!repositorio.existsByEmail(correo.trim().toLowerCase())) {
            usuarioService.crear(nombre, correo, clave, Rol.ADMIN);
        }
    }
}

