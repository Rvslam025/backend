package cl.duoc.veterinaria.clinica.service;

import cl.duoc.veterinaria.clinica.dto.AtencionRespuesta;
import cl.duoc.veterinaria.clinica.dto.AtencionSolicitud;
import cl.duoc.veterinaria.clinica.dto.CitaRespuesta;
import cl.duoc.veterinaria.clinica.dto.HistorialClinicoRespuesta;
import cl.duoc.veterinaria.clinica.dto.MascotaRespuesta;
import cl.duoc.veterinaria.clinica.dto.VacunaRespuesta;
import cl.duoc.veterinaria.clinica.exception.ConflictoException;
import cl.duoc.veterinaria.clinica.exception.DatosInvalidosException;
import cl.duoc.veterinaria.clinica.exception.RecursoNoEncontradoException;
import cl.duoc.veterinaria.clinica.model.Atencion;
import cl.duoc.veterinaria.clinica.model.Cita;
import cl.duoc.veterinaria.clinica.model.Mascota;
import cl.duoc.veterinaria.clinica.model.Vacuna;
import cl.duoc.veterinaria.clinica.repository.AtencionRepository;
import cl.duoc.veterinaria.clinica.repository.CitaRepository;
import cl.duoc.veterinaria.clinica.repository.MascotaRepository;
import cl.duoc.veterinaria.clinica.repository.VacunaRepository;
import cl.duoc.veterinaria.clinica.security.UsuarioAutenticado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
public class FichaClinicaService {

    private final AtencionRepository atenciones;
    private final VacunaRepository vacunas;
    private final MascotaRepository mascotas;
    private final CitaRepository citas;
    private final MascotaService mascotaService;
    private final Clock reloj;

    public FichaClinicaService(AtencionRepository atenciones, VacunaRepository vacunas, MascotaRepository mascotas,
                               CitaRepository citas, MascotaService mascotaService, Clock reloj) {
        this.atenciones = atenciones;
        this.vacunas = vacunas;
        this.mascotas = mascotas;
        this.citas = citas;
        this.mascotaService = mascotaService;
        this.reloj = reloj;
    }

    @Transactional
    public Atencion registrar(Long mascotaId, AtencionSolicitud solicitud, UsuarioAutenticado yo) {
        Mascota mascota = mascotaService.buscar(mascotaId);
        if (!mascota.isActiva()) {
            throw new ConflictoException("La ficha de " + mascota.getNombre() + " está inactiva");
        }
        LocalDate hoy = LocalDate.now(reloj);
        if (solicitud.proximoControl() != null && !solicitud.proximoControl().isAfter(hoy)) {
            throw new DatosInvalidosException("El próximo control debe ser una fecha futura");
        }
        boolean conVacuna = solicitud.vacuna() != null && !solicitud.vacuna().isBlank();
        if (conVacuna && (solicitud.vencimientoVacuna() == null || !solicitud.vencimientoVacuna().isAfter(hoy))) {
            throw new DatosInvalidosException("Indica una fecha de vencimiento futura para la vacuna");
        }
        if (solicitud.citaId() != null) {
            Cita cita = citas.findById(solicitud.citaId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Cita no encontrada"));
            if (cita.getPaciente() == null || !cita.getPaciente().getId().equals(mascotaId)) {
                throw new DatosInvalidosException("La cita indicada no corresponde a esta mascota");
            }
        }

        Atencion atencion = new Atencion();
        atencion.setMascota(mascota);
        atencion.setCitaId(solicitud.citaId());
        atencion.setFecha(hoy);
        atencion.setMotivo(solicitud.motivo().trim());
        atencion.setDiagnostico(solicitud.diagnostico().trim());
        atencion.setTratamiento(texto(solicitud.tratamiento()));
        atencion.setMedicamentos(texto(solicitud.medicamentos()));
        atencion.setPeso(solicitud.peso());
        atencion.setProximoControl(solicitud.proximoControl());
        atencion.setRegistradaPor(yo.nombre());
        Atencion guardada = atenciones.save(atencion);

        if (solicitud.peso() != null) {
            mascota.setPeso(solicitud.peso());
            mascotas.save(mascota);
        }
        if (conVacuna) {
            Vacuna vacuna = new Vacuna();
            vacuna.setMascota(mascota);
            vacuna.setAtencionId(guardada.getId());
            vacuna.setNombre(solicitud.vacuna().trim());
            vacuna.setFechaAplicacion(hoy);
            vacuna.setFechaVencimiento(solicitud.vencimientoVacuna());
            vacunas.save(vacuna);
        }
        return guardada;
    }

    @Transactional(readOnly = true)
    public HistorialClinicoRespuesta historial(Long mascotaId, UsuarioAutenticado yo) {
        Mascota mascota = mascotaService.ver(mascotaId, yo);
        LocalDate hoy = LocalDate.now(reloj);
        return new HistorialClinicoRespuesta(
                MascotaRespuesta.desde(mascota),
                atenciones.findByMascotaIdOrderByFechaDescIdDesc(mascotaId).stream().map(AtencionRespuesta::desde).toList(),
                vacunas.findByMascotaIdOrderByFechaVencimientoDesc(mascotaId).stream()
                        .map(v -> VacunaRespuesta.desde(v, hoy)).toList(),
                citas.findByPacienteIdOrderByFechaDescHoraDesc(mascotaId).stream().map(CitaRespuesta::desde).toList());
    }

    @Transactional(readOnly = true)
    public List<VacunaRespuesta> vacunasPorVencer(int dias, UsuarioAutenticado yo) {
        if (dias < 1 || dias > 365) {
            throw new DatosInvalidosException("Los días deben estar entre 1 y 365");
        }
        LocalDate hoy = LocalDate.now(reloj);
        LocalDate hasta = hoy.plusDays(dias);
        List<Vacuna> encontradas = yo.esPersonal()
                ? vacunas.findByFechaVencimientoBetweenOrderByFechaVencimiento(hoy, hasta)
                : vacunas.findByMascotaDuenoIdAndFechaVencimientoBetweenOrderByFechaVencimiento(yo.id(), hoy, hasta);
        return encontradas.stream().map(v -> VacunaRespuesta.desde(v, hoy)).toList();
    }

    private String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
