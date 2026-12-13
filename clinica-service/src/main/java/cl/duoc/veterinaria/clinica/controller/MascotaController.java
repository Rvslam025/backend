package cl.duoc.veterinaria.clinica.controller;

import cl.duoc.veterinaria.clinica.dto.AtencionRespuesta;
import cl.duoc.veterinaria.clinica.dto.AtencionSolicitud;
import cl.duoc.veterinaria.clinica.dto.DuenoRespuesta;
import cl.duoc.veterinaria.clinica.dto.HistorialClinicoRespuesta;
import cl.duoc.veterinaria.clinica.dto.MascotaRespuesta;
import cl.duoc.veterinaria.clinica.dto.MascotaSolicitud;
import cl.duoc.veterinaria.clinica.exception.ErrorRespuesta;
import cl.duoc.veterinaria.clinica.security.UsuarioAutenticado;
import cl.duoc.veterinaria.clinica.service.FichaClinicaService;
import cl.duoc.veterinaria.clinica.service.MascotaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mascotas")
@Tag(name = "Mascotas y ficha clínica", description = "Mascotas del dueño, fichas de pacientes y atenciones clínicas.")
public class MascotaController {

    private final MascotaService mascotaService;
    private final FichaClinicaService fichaClinicaService;

    public MascotaController(MascotaService mascotaService, FichaClinicaService fichaClinicaService) {
        this.mascotaService = mascotaService;
        this.fichaClinicaService = fichaClinicaService;
    }

    @GetMapping("/mias")
    @Operation(summary = "Mis mascotas (dueño)")
    @ApiResponse(responseCode = "200", description = "Mascotas del usuario del token")
    public List<MascotaRespuesta> mias(@AuthenticationPrincipal UsuarioAutenticado yo) {
        return mascotaService.listarMias(yo).stream().map(MascotaRespuesta::desde).toList();
    }

    @GetMapping
    @Operation(summary = "Fichas de pacientes (ADMIN y RECEPCIONISTA)")
    @ApiResponse(responseCode = "200", description = "Todas las mascotas registradas")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public List<MascotaRespuesta> todas(
            @Parameter(description = "Busca por nombre de la mascota o del dueño") @RequestParam(required = false) String texto) {
        return mascotaService.listarTodas(texto).stream().map(MascotaRespuesta::desde).toList();
    }

    @GetMapping("/duenos")
    @Operation(summary = "Dueños conocidos (ADMIN y RECEPCIONISTA)",
            description = "Dueños que ya tienen mascotas o citas, para crear una ficha desde recepción.")
    @ApiResponse(responseCode = "200", description = "Lista de dueños")
    public List<DuenoRespuesta> duenos() {
        return mascotaService.listarDuenos();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver mascota", description = "El dueño solo ve las suyas; el personal ve todas.")
    @ApiResponse(responseCode = "200", description = "Mascota encontrada")
    @ApiResponse(responseCode = "403", description = "La mascota es de otro dueño",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public MascotaRespuesta ver(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado yo) {
        return MascotaRespuesta.desde(mascotaService.ver(id, yo));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar mascota",
            description = "El dueño la registra a su nombre (el dueño sale del token). Recepción debe indicar duenoId y duenoNombre.")
    @ApiResponse(responseCode = "201", description = "Mascota registrada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public MascotaRespuesta crear(@Valid @RequestBody MascotaSolicitud solicitud,
                                  @AuthenticationPrincipal UsuarioAutenticado yo) {
        return MascotaRespuesta.desde(mascotaService.crear(solicitud, yo));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar ficha de la mascota", description = "El dueño edita las suyas; el personal, cualquiera.")
    @ApiResponse(responseCode = "200", description = "Ficha actualizada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "403", description = "La mascota es de otro dueño",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public MascotaRespuesta actualizar(@PathVariable Long id, @Valid @RequestBody MascotaSolicitud solicitud,
                                       @AuthenticationPrincipal UsuarioAutenticado yo) {
        return MascotaRespuesta.desde(mascotaService.actualizar(id, solicitud, yo));
    }

    @GetMapping("/{id}/historial")
    @Operation(summary = "Historial clínico y de vacunación",
            description = "Atenciones, vacunas y citas de la mascota. El dueño solo puede ver las suyas (403).")
    @ApiResponse(responseCode = "200", description = "Historial de la mascota")
    @ApiResponse(responseCode = "403", description = "La mascota es de otro dueño",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public HistorialClinicoRespuesta historial(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado yo) {
        return fichaClinicaService.historial(id, yo);
    }

    @PostMapping("/{id}/atenciones")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar atención clínica (ADMIN y RECEPCIONISTA)",
            description = "Diagnóstico, tratamiento, medicamentos, peso, próximo control y, si corresponde, la vacuna con su vencimiento.")
    @ApiResponse(responseCode = "201", description = "Atención registrada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o fechas no válidas",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "404", description = "No existe la mascota",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "409", description = "La ficha está inactiva",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public AtencionRespuesta registrarAtencion(@PathVariable Long id, @Valid @RequestBody AtencionSolicitud solicitud,
                                               @AuthenticationPrincipal UsuarioAutenticado yo) {
        return AtencionRespuesta.desde(fichaClinicaService.registrar(id, solicitud, yo));
    }
}
