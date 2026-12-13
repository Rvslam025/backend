package cl.duoc.veterinaria.auth.controller;

import cl.duoc.veterinaria.auth.dto.InicioSesionSolicitud;
import cl.duoc.veterinaria.auth.dto.InicioSesionRespuesta;
import cl.duoc.veterinaria.auth.dto.PerfilSolicitud;
import cl.duoc.veterinaria.auth.dto.RegistroSolicitud;
import cl.duoc.veterinaria.auth.dto.UsuarioRespuesta;
import cl.duoc.veterinaria.auth.exception.ErrorRespuesta;
import cl.duoc.veterinaria.auth.model.Rol;
import cl.duoc.veterinaria.auth.security.UsuarioAutenticado;
import cl.duoc.veterinaria.auth.service.AutenticacionService;
import cl.duoc.veterinaria.auth.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Registro, inicio de sesión y datos de la sesión actual")
public class AutenticacionController {

    private final AutenticacionService autenticacionService;
    private final UsuarioService usuarioService;

    public AutenticacionController(AutenticacionService autenticacionService, UsuarioService usuarioService) {
        this.autenticacionService = autenticacionService;
        this.usuarioService = usuarioService;
    }

        @PostMapping("/registro")
        @ResponseStatus(HttpStatus.CREATED)
        @SecurityRequirements
        @Operation(summary = "Registrar usuario",
                description = "Registro público. El rol lo asigna el servidor: siempre CLIENTE (dueño de mascota).")
        @ApiResponse(responseCode = "201", description = "Usuario creado")
        @ApiResponse(responseCode = "400", description = "Datos inválidos",
                content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
        @ApiResponse(responseCode = "409", description = "El correo ya está registrado",
                content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
        public UsuarioRespuesta registrar(@Valid @RequestBody RegistroSolicitud solicitud) {
            return UsuarioRespuesta.desde(usuarioService.crear(solicitud.nombre(), solicitud.email(), solicitud.clave(), Rol.CLIENTE));
        }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Iniciar sesión",
            description = "Devuelve un JWT con vigencia limitada. Con credenciales incorrectas responde un error genérico.")
    @ApiResponse(responseCode = "200", description = "Sesión iniciada, incluye el token")
    @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "401", description = "Credenciales inválidas",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "429", description = "Demasiados intentos de inicio de sesión",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public InicioSesionRespuesta iniciarSesion(@Valid @RequestBody InicioSesionSolicitud solicitud) {
        return autenticacionService.iniciarSesion(solicitud);
    }

    @GetMapping("/perfil")
    @Operation(summary = "Datos del usuario autenticado",
            description = "Si la cuenta fue desactivada, el token deja de servir aquí.")
    @ApiResponse(responseCode = "200", description = "Usuario de la sesión actual")
    @ApiResponse(responseCode = "401", description = "Sin token, token alterado/vencido o cuenta desactivada",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public UsuarioRespuesta miPerfil(@AuthenticationPrincipal UsuarioAutenticado yo) {
        return UsuarioRespuesta.desde(usuarioService.perfil(yo.id()));
    }

    @PutMapping("/perfil")
    @Operation(summary = "Actualizar mi perfil",
            description = "Cambia solo nombre, teléfono y dirección. El correo, el rol y el estado no se pueden cambiar aquí.")
    @ApiResponse(responseCode = "200", description = "Perfil actualizado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "401", description = "Sin token, token vencido o cuenta desactivada",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public UsuarioRespuesta actualizarPerfil(@Valid @RequestBody PerfilSolicitud solicitud,
                                            @AuthenticationPrincipal UsuarioAutenticado yo) {
        return UsuarioRespuesta.desde(usuarioService.actualizarPerfil(yo.id(), solicitud));
    }

    @PostMapping("/renovar")
    @Operation(summary = "Renovar token",
            description = "Con un token todavía válido entrega uno nuevo con vigencia completa. "
                    + "Si la cuenta fue desactivada, no se renueva.")
    @ApiResponse(responseCode = "200", description = "Token nuevo")
    @ApiResponse(responseCode = "401", description = "Sin token, token vencido o cuenta desactivada",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public InicioSesionRespuesta renovar(@AuthenticationPrincipal UsuarioAutenticado yo) {
        return autenticacionService.renovar(yo.id());
    }
}
