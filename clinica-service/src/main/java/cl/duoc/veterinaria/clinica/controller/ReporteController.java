package cl.duoc.veterinaria.clinica.controller;

import cl.duoc.veterinaria.clinica.dto.ReporteRespuesta;
import cl.duoc.veterinaria.clinica.exception.ErrorRespuesta;
import cl.duoc.veterinaria.clinica.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reportes")
@Tag(name = "Reportes", description = "Reportes calculados con consultas a la base de datos. Solo ADMIN.")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping("/atenciones")
    @Operation(summary = "Atenciones por período (ADMIN)", description = "Total, atenciones por día y por especie.")
    @ApiResponse(responseCode = "200", description = "Reporte de atenciones")
    @ApiResponse(responseCode = "400", description = "Período no válido",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public ReporteRespuesta atenciones(
            @Parameter(description = "Desde YYYY-MM-DD") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Hasta YYYY-MM-DD") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return reporteService.atenciones(desde, hasta);
    }

    @GetMapping("/pacientes-nuevos")
    @Operation(summary = "Pacientes nuevos por período (ADMIN)", description = "Mascotas registradas, por día y por especie.")
    @ApiResponse(responseCode = "200", description = "Reporte de pacientes nuevos")
    @ApiResponse(responseCode = "400", description = "Período no válido",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public ReporteRespuesta pacientesNuevos(
            @Parameter(description = "Desde YYYY-MM-DD") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Hasta YYYY-MM-DD") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return reporteService.pacientesNuevos(desde, hasta);
    }

    @GetMapping("/citas")
    @Operation(summary = "Citas por período y estado (ADMIN)", description = "Total, citas por día y por estado.")
    @ApiResponse(responseCode = "200", description = "Reporte de citas")
    @ApiResponse(responseCode = "400", description = "Período no válido",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public ReporteRespuesta citas(
            @Parameter(description = "Desde YYYY-MM-DD") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Hasta YYYY-MM-DD") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return reporteService.citas(desde, hasta);
    }
}
