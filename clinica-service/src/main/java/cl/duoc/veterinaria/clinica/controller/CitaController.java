package cl.duoc.veterinaria.clinica.controller;

import cl.duoc.veterinaria.clinica.dto.CitaSolicitud;
import cl.duoc.veterinaria.clinica.dto.CitaRespuesta;
import cl.duoc.veterinaria.clinica.dto.ReprogramarSolicitud;
import cl.duoc.veterinaria.clinica.security.UsuarioAutenticado;
import cl.duoc.veterinaria.clinica.service.CitaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/citas")
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CitaRespuesta crear(@Valid @RequestBody CitaSolicitud solicitud, @AuthenticationPrincipal UsuarioAutenticado yo) {
        return CitaRespuesta.desde(citaService.crear(solicitud, yo));
    }

    
    @GetMapping("/mias")
    public List<CitaRespuesta> mias(@AuthenticationPrincipal UsuarioAutenticado yo) {
        return citaService.listarMias(yo).stream().map(CitaRespuesta::desde).toList();
    }

    
    @GetMapping
    public List<CitaRespuesta> todas(@RequestParam(required = false) String estado) {
        return citaService.listarTodas(estado).stream().map(CitaRespuesta::desde).toList();
    }

   
    @GetMapping("/{id}")
    public CitaRespuesta ver(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado yo) {
        return CitaRespuesta.desde(citaService.ver(id, yo));
    }

    
    @PatchMapping("/{id}/confirmar")
    public CitaRespuesta confirmar(@PathVariable Long id) {
        return CitaRespuesta.desde(citaService.confirmar(id));
    }

    
    @PatchMapping("/{id}/rechazar")
    public CitaRespuesta rechazar(@PathVariable Long id) {
        return CitaRespuesta.desde(citaService.rechazar(id));
    }

    
    @PatchMapping("/{id}/reprogramar")
    public CitaRespuesta reprogramar(@PathVariable Long id, @Valid @RequestBody ReprogramarSolicitud solicitud) {
        return CitaRespuesta.desde(citaService.reprogramar(id, solicitud));
    }

   
    @PatchMapping("/{id}/cancelar")
    public CitaRespuesta cancelar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado yo) {
        return CitaRespuesta.desde(citaService.cancelar(id, yo));
    }

    @PutMapping("/{id}")
    public CitaRespuesta actualizar(@PathVariable Long id, @Valid @RequestBody ReprogramarSolicitud solicitud) {
        return CitaRespuesta.desde(citaService.reprogramar(id, solicitud));
    }

    @DeleteMapping("/{id}")
    public CitaRespuesta eliminar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado yo) {
        return CitaRespuesta.desde(citaService.cancelar(id, yo));
    }
}
