package cl.duoc.veterinaria.clinica.controller;

import cl.duoc.veterinaria.clinica.dto.ServicioSolicitud;
import cl.duoc.veterinaria.clinica.dto.ServicioRespuesta;
import cl.duoc.veterinaria.clinica.exception.ErrorRespuesta;
import cl.duoc.veterinaria.clinica.service.ServicioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/servicios")
@Tag(name = "Servicios", description = "Catálogo de servicios veterinarios. Consultar es público; crear, modificar y eliminar: solo ADMIN.")
public class ServicioController {

    private final ServicioService servicioService;

    public ServicioController(ServicioService servicioService) {
        this.servicioService = servicioService;
    }

    @GetMapping
    @SecurityRequirements
    @Operation(summary = "Listar servicios", description = "Se puede filtrar por nombre de categoría o pedir solo los destacados.")
    @ApiResponse(responseCode = "200", description = "Lista de servicios")
    public List<ServicioRespuesta> listar(
            @Parameter(description = "Nombre de la categoría, ej. Vacunación") @RequestParam(required = false) String categoria,
            @Parameter(description = "Solo servicios destacados") @RequestParam(defaultValue = "false") boolean destacados) {
        return servicioService.listar(categoria, destacados).stream().map(ServicioRespuesta::desde).toList();
    }

    @GetMapping("/{codigo}")
    @SecurityRequirements
    @Operation(summary = "Ver servicio")
    @ApiResponse(responseCode = "200", description = "Servicio encontrado")
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public ServicioRespuesta ver(@PathVariable String codigo) {
        return ServicioRespuesta.desde(servicioService.buscar(codigo));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear servicio (ADMIN)")
    @ApiResponse(responseCode = "201", description = "Servicio creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o categoría inexistente/desactivada",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "409", description = "Código repetido",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public ServicioRespuesta crear(@Valid @RequestBody ServicioSolicitud solicitud) {
        return ServicioRespuesta.desde(servicioService.crear(solicitud));
    }

    @PutMapping("/{codigo}")
    @Operation(summary = "Modificar servicio (ADMIN)", description = "El código no cambia.")
    @ApiResponse(responseCode = "200", description = "Servicio actualizado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public ServicioRespuesta actualizar(@PathVariable String codigo, @Valid @RequestBody ServicioSolicitud solicitud) {
        return ServicioRespuesta.desde(servicioService.actualizar(codigo, solicitud));
    }

    @DeleteMapping("/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar servicio (ADMIN)", description = "Solo si no tiene citas asociadas.")
    @ApiResponse(responseCode = "204", description = "Servicio eliminado")
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "409", description = "Tiene citas asociadas",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public void eliminar(@PathVariable String codigo) {
        servicioService.eliminar(codigo);
    }
}
