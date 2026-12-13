package cl.duoc.veterinaria.clinica.controller;

import cl.duoc.veterinaria.clinica.dto.CategoriaSolicitud;
import cl.duoc.veterinaria.clinica.dto.CategoriaRespuesta;
import cl.duoc.veterinaria.clinica.exception.ErrorRespuesta;
import cl.duoc.veterinaria.clinica.model.Categoria;
import cl.duoc.veterinaria.clinica.service.CategoriaService;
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
@RequestMapping("/api/categorias")
@Tag(name = "Categorías", description = "Categorías del catálogo. Consultar es público; crear, modificar y eliminar: solo ADMIN.")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    @SecurityRequirements
    @Operation(summary = "Listar categorías",
            description = "Por defecto solo las activas. Con todas=true incluye las inactivas (panel de administración).")
    @ApiResponse(responseCode = "200", description = "Lista de categorías con la cantidad de servicios de cada una")
    public List<CategoriaRespuesta> listar(
            @Parameter(description = "Incluir categorías inactivas") @RequestParam(defaultValue = "false") boolean todas) {
        return categoriaService.listar(todas).stream().map(this::respuesta).toList();
    }

    @GetMapping("/{id}")
    @SecurityRequirements
    @Operation(summary = "Ver categoría")
    @ApiResponse(responseCode = "200", description = "Categoría encontrada")
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public CategoriaRespuesta ver(@PathVariable Integer id) {
        return respuesta(categoriaService.buscar(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear categoría (ADMIN)")
    @ApiResponse(responseCode = "201", description = "Categoría creada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public CategoriaRespuesta crear(@Valid @RequestBody CategoriaSolicitud solicitud) {
        return respuesta(categoriaService.crear(solicitud));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modificar categoría (ADMIN)",
            description = "Permite cambiar el nombre, la descripción y activarla o desactivarla.")
    @ApiResponse(responseCode = "200", description = "Categoría actualizada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "409", description = "Nombre repetido",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public CategoriaRespuesta actualizar(@PathVariable Integer id, @Valid @RequestBody CategoriaSolicitud solicitud) {
        return respuesta(categoriaService.actualizar(id, solicitud));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar categoría (ADMIN)", description = "Solo si no tiene servicios asociados.")
    @ApiResponse(responseCode = "204", description = "Categoría eliminada")
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "409", description = "Tiene servicios asociados",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public void eliminar(@PathVariable Integer id) {
        categoriaService.eliminar(id);
    }

    private CategoriaRespuesta respuesta(Categoria c) {
        return CategoriaRespuesta.desde(c, categoriaService.contarServicios(c.getId()));
    }
}
