package cl.duoc.veterinaria.clinica.controller;

import cl.duoc.veterinaria.clinica.dto.VacunaRespuesta;
import cl.duoc.veterinaria.clinica.exception.ErrorRespuesta;
import cl.duoc.veterinaria.clinica.security.UsuarioAutenticado;
import cl.duoc.veterinaria.clinica.service.FichaClinicaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/vacunas")
@Tag(name = "Vacunas", description = "Avisos de vacunas próximas a vencer.")
public class VacunaController {

    private final FichaClinicaService fichaClinicaService;

    public VacunaController(FichaClinicaService fichaClinicaService) {
        this.fichaClinicaService = fichaClinicaService;
    }

    @GetMapping("/por-vencer")
    @Operation(summary = "Vacunas por vencer",
            description = "Vacunas que vencen entre hoy y los próximos días indicados. El dueño ve solo las de sus mascotas; el personal ve todas.")
    @ApiResponse(responseCode = "200", description = "Vacunas ordenadas por fecha de vencimiento")
    @ApiResponse(responseCode = "400", description = "Días fuera de rango",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public List<VacunaRespuesta> porVencer(
            @Parameter(description = "Días hacia adelante (1 a 365)") @RequestParam(defaultValue = "30") int dias,
            @AuthenticationPrincipal UsuarioAutenticado yo) {
        return fichaClinicaService.vacunasPorVencer(dias, yo);
    }
}
