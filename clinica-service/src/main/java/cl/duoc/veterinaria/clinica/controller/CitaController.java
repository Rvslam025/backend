package cl.duoc.veterinaria.clinica.controller;

import cl.duoc.veterinaria.clinica.dto.CitaRespuesta;
import cl.duoc.veterinaria.clinica.dto.CitaSolicitud;
import cl.duoc.veterinaria.clinica.dto.ComprobanteRespuesta;
import cl.duoc.veterinaria.clinica.dto.DisponibilidadDiaRespuesta;
import cl.duoc.veterinaria.clinica.dto.HistorialCitaRespuesta;
import cl.duoc.veterinaria.clinica.dto.ReprogramarSolicitud;
import cl.duoc.veterinaria.clinica.exception.ErrorRespuesta;
import cl.duoc.veterinaria.clinica.model.Cita;
import cl.duoc.veterinaria.clinica.security.UsuarioAutenticado;
import cl.duoc.veterinaria.clinica.service.CitaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/citas")
@Tag(name = "Citas", description = "Solicitud de citas del dueño y agenda de recepción.")
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Solicitar cita (dueño)",
            description = "La mascota debe pertenecer al usuario del token. El precio y el estado PENDIENTE los pone el servidor.")
    @ApiResponse(responseCode = "201", description = "Cita creada con su comprobante")
    @ApiResponse(responseCode = "400", description = "Datos inválidos, fecha pasada u hora fuera del horario",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "403", description = "La mascota no es del usuario",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "404", description = "No existe el servicio o la mascota",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "409", description = "Horario ocupado: la cita no se crea",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public CitaRespuesta crear(@Valid @RequestBody CitaSolicitud solicitud, @AuthenticationPrincipal UsuarioAutenticado yo) {
        return CitaRespuesta.desde(citaService.crear(solicitud, yo));
    }

    @GetMapping("/mias")
    @Operation(summary = "Mis citas (dueño)")
    @ApiResponse(responseCode = "200", description = "Citas del usuario del token")
    public List<CitaRespuesta> mias(@AuthenticationPrincipal UsuarioAutenticado yo) {
        return lista(citaService.listarMias(yo));
    }

    @GetMapping
    @Operation(summary = "Agenda de citas (ADMIN y RECEPCIONISTA)",
            description = "Filtra por estado. Con usuarioId entrega el historial de citas de ese usuario (solo ADMIN).")
    @ApiResponse(responseCode = "200", description = "Citas ordenadas por fecha y hora")
    @ApiResponse(responseCode = "400", description = "Estado no válido",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public List<CitaRespuesta> todas(
            @Parameter(description = "pendiente, confirmada, reprogramada, rechazada o cancelada")
            @RequestParam(required = false) String estado,
            @Parameter(description = "Id del dueño para ver su historial (solo ADMIN)")
            @RequestParam(required = false) Long usuarioId,
            @AuthenticationPrincipal UsuarioAutenticado yo) {
        return lista(citaService.listarTodas(estado, usuarioId, yo));
    }

    @GetMapping("/disponibilidad")
    @Operation(summary = "Horas libres de un día",
            description = "Descuenta las citas activas y las horas que ya pasaron. Si se indica el servicio usa su horario.")
    @ApiResponse(responseCode = "200", description = "Horas libres en formato HH:mm")
    @ApiResponse(responseCode = "404", description = "No existe el servicio",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public List<String> disponibilidad(
            @Parameter(description = "Fecha YYYY-MM-DD") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @Parameter(description = "Código del servicio") @RequestParam(required = false) String codigoServicio) {
        return citaService.disponibilidad(fecha, codigoServicio);
    }

    @GetMapping("/criticos")
    @Operation(summary = "Ítems críticos de disponibilidad (ADMIN y RECEPCIONISTA)",
            description = "Los próximos 7 días con sus bloques libres; un día es crítico si le quedan 3 o menos.")
    @ApiResponse(responseCode = "200", description = "Disponibilidad por día calculada con las citas registradas")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public List<DisponibilidadDiaRespuesta> criticos() {
        return citaService.criticos();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver cita", description = "El dueño solo puede ver las suyas; el personal ve todas.")
    @ApiResponse(responseCode = "200", description = "Cita encontrada")
    @ApiResponse(responseCode = "403", description = "La cita es de otro usuario",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public CitaRespuesta ver(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado yo) {
        return CitaRespuesta.desde(citaService.ver(id, yo));
    }

    @GetMapping("/{id}/comprobante")
    @Operation(summary = "Comprobante de la cita",
            description = "Resumen de la cita con su número de comprobante y el historial de cambios de estado.")
    @ApiResponse(responseCode = "200", description = "Comprobante")
    @ApiResponse(responseCode = "403", description = "La cita es de otro usuario",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public ComprobanteRespuesta comprobante(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado yo) {
        Cita cita = citaService.ver(id, yo);
        List<HistorialCitaRespuesta> historial = citaService.historial(id, yo).stream()
                .map(HistorialCitaRespuesta::desde).toList();
        String especie = cita.getPaciente() == null ? null : cita.getPaciente().getEspecie();
        return new ComprobanteRespuesta(CitaRespuesta.desde(cita), especie, historial);
    }

    @PatchMapping("/{id}/confirmar")
    @Operation(summary = "Confirmar cita (ADMIN y RECEPCIONISTA)")
    @ApiResponse(responseCode = "200", description = "Cita confirmada")
    @ApiResponse(responseCode = "409", description = "El estado actual no permite confirmarla",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public CitaRespuesta confirmar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado yo) {
        return CitaRespuesta.desde(citaService.confirmar(id, yo));
    }

    @PatchMapping("/{id}/rechazar")
    @Operation(summary = "Rechazar cita (ADMIN y RECEPCIONISTA)")
    @ApiResponse(responseCode = "200", description = "Cita rechazada")
    @ApiResponse(responseCode = "409", description = "El estado actual no permite rechazarla",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public CitaRespuesta rechazar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado yo) {
        return CitaRespuesta.desde(citaService.rechazar(id, yo));
    }

    @PatchMapping("/{id}/reprogramar")
    @Operation(summary = "Proponer otro horario (ADMIN y RECEPCIONISTA)",
            description = "La cita queda REPROGRAMADA y el dueño ve el nuevo horario.")
    @ApiResponse(responseCode = "200", description = "Nuevo horario propuesto")
    @ApiResponse(responseCode = "400", description = "Fecha u hora no válidas",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "409", description = "Horario ocupado",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public CitaRespuesta reprogramar(@PathVariable Long id, @Valid @RequestBody ReprogramarSolicitud solicitud,
                                     @AuthenticationPrincipal UsuarioAutenticado yo) {
        return CitaRespuesta.desde(citaService.reprogramar(id, solicitud, yo));
    }

    @PatchMapping("/{id}/aceptar")
    @Operation(summary = "Aceptar el horario propuesto (dueño)", description = "Pasa la cita de REPROGRAMADA a CONFIRMADA.")
    @ApiResponse(responseCode = "200", description = "Cita confirmada")
    @ApiResponse(responseCode = "403", description = "La cita es de otro usuario",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "409", description = "La cita no tiene un horario propuesto",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public CitaRespuesta aceptar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado yo) {
        return CitaRespuesta.desde(citaService.aceptar(id, yo));
    }

    @PatchMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar mi cita (dueño)")
    @ApiResponse(responseCode = "200", description = "Cita cancelada")
    @ApiResponse(responseCode = "403", description = "La cita es de otro usuario",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public CitaRespuesta cancelar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado yo) {
        return CitaRespuesta.desde(citaService.cancelar(id, yo));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cambiar fecha y hora (ADMIN y RECEPCIONISTA)")
    public CitaRespuesta actualizar(@PathVariable Long id, @Valid @RequestBody ReprogramarSolicitud solicitud,
                                    @AuthenticationPrincipal UsuarioAutenticado yo) {
        return CitaRespuesta.desde(citaService.reprogramar(id, solicitud, yo));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar mi cita (dueño)")
    public CitaRespuesta eliminar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado yo) {
        return CitaRespuesta.desde(citaService.cancelar(id, yo));
    }

    private List<CitaRespuesta> lista(List<Cita> citas) {
        return citas.stream().map(CitaRespuesta::desde).toList();
    }
}
