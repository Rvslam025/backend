package cl.duoc.veterinaria.clinica.service;

import cl.duoc.veterinaria.clinica.dto.CitaSolicitud;
import cl.duoc.veterinaria.clinica.dto.DisponibilidadDiaRespuesta;
import cl.duoc.veterinaria.clinica.dto.ReprogramarSolicitud;
import cl.duoc.veterinaria.clinica.exception.AccesoDenegadoException;
import cl.duoc.veterinaria.clinica.exception.ConflictoException;
import cl.duoc.veterinaria.clinica.exception.DatosInvalidosException;
import cl.duoc.veterinaria.clinica.exception.RecursoNoEncontradoException;
import cl.duoc.veterinaria.clinica.model.Cita;
import cl.duoc.veterinaria.clinica.model.CitaHistorial;
import cl.duoc.veterinaria.clinica.model.EstadoCita;
import cl.duoc.veterinaria.clinica.model.Mascota;
import cl.duoc.veterinaria.clinica.model.Servicio;
import cl.duoc.veterinaria.clinica.repository.CitaHistorialRepository;
import cl.duoc.veterinaria.clinica.repository.CitaRepository;
import cl.duoc.veterinaria.clinica.repository.MascotaRepository;
import cl.duoc.veterinaria.clinica.repository.ServicioRepository;
import cl.duoc.veterinaria.clinica.security.UsuarioAutenticado;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static cl.duoc.veterinaria.clinica.model.EstadoCita.*;

@Service
public class CitaService {

    private static final String HORARIO_OCUPADO = "Ese horario ya está ocupado. Elige otra fecha u hora";
    private static final int DIAS_CRITICOS = 7;
    private static final int CUPOS_CRITICOS = 3;

    private final CitaRepository citas;
    private final ServicioRepository servicios;
    private final MascotaRepository mascotas;
    private final CitaHistorialRepository historial;
    private final Clock reloj;

    public CitaService(CitaRepository citas, ServicioRepository servicios, MascotaRepository mascotas,
                       CitaHistorialRepository historial, Clock reloj) {
        this.citas = citas;
        this.servicios = servicios;
        this.mascotas = mascotas;
        this.historial = historial;
        this.reloj = reloj;
    }

    @Transactional
    public Cita crear(CitaSolicitud solicitud, UsuarioAutenticado yo) {
        Servicio servicio = buscarServicio(solicitud.codigoServicio());
        validarFechaHora(servicio, solicitud.fecha(), solicitud.hora());
        Mascota mascota = mascotas.findById(solicitud.mascotaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la mascota " + solicitud.mascotaId()));
        if (!mascota.esDe(yo.id())) {
            throw new AccesoDenegadoException("Solo puedes pedir citas para tus propias mascotas");
        }
        if (!mascota.isActiva()) {
            throw new DatosInvalidosException("La ficha de " + mascota.getNombre() + " está inactiva");
        }
        if (citas.existsByFechaAndHoraAndEstadoIn(solicitud.fecha(), solicitud.hora(), EstadoCita.ACTIVOS)) {
            throw new ConflictoException(HORARIO_OCUPADO);
        }

        Cita cita = new Cita();
        cita.setClienteId(yo.id());
        cita.setClienteNombre(yo.nombre());
        cita.setPaciente(mascota);
        cita.setMascota(mascota.getNombre());
        cita.setMotivo(solicitud.motivo().trim());
        cita.setServicio(servicio);
        cita.setFecha(solicitud.fecha());
        cita.setHora(solicitud.hora());
        cita.setPrecio(ReglasHorario.calcularPrecio(servicio, solicitud.hora()));
        cita.setEstado(PENDIENTE);
        Cita guardada = guardar(cita);
        guardada.setComprobante(String.format("VSM-%06d", guardada.getId()));
        registrar(guardada, "Solicitud creada por el dueño", yo);
        return guardada;
    }

    @Transactional(readOnly = true)
    public List<Cita> listarMias(UsuarioAutenticado yo) {
        return citas.findByClienteIdOrderByFechaAscHoraAsc(yo.id());
    }

    @Transactional(readOnly = true)
    public List<Cita> listarTodas(String estado, Long usuarioId, UsuarioAutenticado yo) {
        List<Cita> encontradas;
        if (usuarioId != null) {
            if (!yo.esAdmin()) {
                throw new AccesoDenegadoException("Solo el administrador puede ver el historial de un usuario");
            }
            encontradas = citas.findByClienteIdOrderByFechaAscHoraAsc(usuarioId);
        } else {
            encontradas = citas.findAllByOrderByFechaAscHoraAsc();
        }
        if (estado == null || estado.isBlank()) {
            return encontradas;
        }
        EstadoCita buscado = convertirEstado(estado);
        return encontradas.stream().filter(c -> c.getEstado() == buscado).toList();
    }

    @Transactional(readOnly = true)
    public Cita ver(Long id, UsuarioAutenticado yo) {
        Cita cita = buscar(id);
        if (!yo.esPersonal() && !cita.esDe(yo.id())) {
            throw new AccesoDenegadoException("No puedes ver la cita de otra persona");
        }
        return cita;
    }

    @Transactional(readOnly = true)
    public List<CitaHistorial> historial(Long id, UsuarioAutenticado yo) {
        ver(id, yo);
        return historial.findByCitaIdOrderByRegistradoEnAscIdAsc(id);
    }

    @Transactional
    public Cita confirmar(Long id, UsuarioAutenticado yo) {
        Cita cita = buscar(id);
        exigirEstado(cita, "confirmar", Set.of(PENDIENTE, REPROGRAMADA));
        cita.setEstado(CONFIRMADA);
        Cita guardada = citas.save(cita);
        registrar(guardada, "Cita confirmada por recepción", yo);
        return guardada;
    }

    @Transactional
    public Cita rechazar(Long id, UsuarioAutenticado yo) {
        Cita cita = buscar(id);
        exigirEstado(cita, "rechazar", EstadoCita.ACTIVOS);
        cita.setEstado(RECHAZADA);
        Cita guardada = citas.save(cita);
        registrar(guardada, "Solicitud rechazada por recepción", yo);
        return guardada;
    }

    @Transactional
    public Cita reprogramar(Long id, ReprogramarSolicitud solicitud, UsuarioAutenticado yo) {
        Cita cita = buscar(id);
        exigirEstado(cita, "reprogramar", EstadoCita.ACTIVOS);
        validarFechaHora(cita.getServicio(), solicitud.fecha(), solicitud.hora());
        if (citas.existsByFechaAndHoraAndEstadoInAndIdNot(solicitud.fecha(), solicitud.hora(), EstadoCita.ACTIVOS, id)) {
            throw new ConflictoException(HORARIO_OCUPADO);
        }
        String anterior = cita.getFecha() + " " + cita.getHora();
        cita.setFecha(solicitud.fecha());
        cita.setHora(solicitud.hora());
        cita.setPrecio(ReglasHorario.calcularPrecio(cita.getServicio(), solicitud.hora()));
        cita.setEstado(REPROGRAMADA);
        Cita guardada = guardar(cita);
        registrar(guardada, "Recepción propuso otro horario (antes " + anterior + ")", yo);
        return guardada;
    }

    @Transactional
    public Cita aceptar(Long id, UsuarioAutenticado yo) {
        Cita cita = buscar(id);
        if (!cita.esDe(yo.id())) {
            throw new AccesoDenegadoException("Solo puedes aceptar el horario de tus propias citas");
        }
        exigirEstado(cita, "aceptar", Set.of(REPROGRAMADA));
        cita.setEstado(CONFIRMADA);
        Cita guardada = citas.save(cita);
        registrar(guardada, "El dueño aceptó el nuevo horario", yo);
        return guardada;
    }

    @Transactional
    public Cita cancelar(Long id, UsuarioAutenticado yo) {
        Cita cita = buscar(id);
        if (!cita.esDe(yo.id())) {
            throw new AccesoDenegadoException("Solo puedes cancelar tus propias citas");
        }
        exigirEstado(cita, "cancelar", EstadoCita.ACTIVOS);
        cita.setEstado(CANCELADA);
        Cita guardada = citas.save(cita);
        registrar(guardada, "Cita cancelada por el dueño", yo);
        return guardada;
    }

    @Transactional(readOnly = true)
    public List<String> disponibilidad(LocalDate fecha, String codigoServicio) {
        if (fecha == null) {
            throw new DatosInvalidosException("Indica la fecha");
        }
        List<LocalTime> horas = ReglasHorario.HORAS_NORMALES;
        if (codigoServicio != null && !codigoServicio.isBlank()) {
            horas = buscarServicio(codigoServicio).esUrgencia() ? ReglasHorario.HORAS_URGENCIA : ReglasHorario.HORAS_NORMALES;
        }
        return horasLibres(fecha, horas).stream().map(LocalTime::toString).toList();
    }

    @Transactional(readOnly = true)
    public List<DisponibilidadDiaRespuesta> criticos() {
        LocalDate hoy = LocalDate.now(reloj);
        List<DisponibilidadDiaRespuesta> dias = new ArrayList<>();
        int bloques = ReglasHorario.HORAS_NORMALES.size();
        for (int i = 0; i < DIAS_CRITICOS; i++) {
            LocalDate fecha = hoy.plusDays(i);
            int libres = horasLibres(fecha, ReglasHorario.HORAS_NORMALES).size();
            dias.add(new DisponibilidadDiaRespuesta(fecha.toString(), bloques, bloques - libres, libres,
                    libres <= CUPOS_CRITICOS));
        }
        return dias;
    }

    private List<LocalTime> horasLibres(LocalDate fecha, List<LocalTime> horas) {
        Set<LocalTime> ocupadas = citas.findByFechaAndEstadoIn(fecha, EstadoCita.ACTIVOS).stream()
                .map(Cita::getHora)
                .collect(Collectors.toSet());
        LocalDateTime ahora = LocalDateTime.now(reloj);
        return horas.stream()
                .filter(h -> !ocupadas.contains(h))
                .filter(h -> LocalDateTime.of(fecha, h).isAfter(ahora))
                .toList();
    }

    private Servicio buscarServicio(String codigoServicio) {
        String codigo = codigoServicio.trim().toUpperCase();
        return servicios.findById(codigo)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un servicio con el código " + codigo));
    }

    private Cita buscar(Long id) {
        return citas.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Cita no encontrada"));
    }

    private EstadoCita convertirEstado(String estado) {
        try {
            return EstadoCita.valueOf(estado.trim().toUpperCase());
        } catch (IllegalArgumentException excepcion) {
            throw new DatosInvalidosException("Estado no válido: " + estado);
        }
    }

    private void exigirEstado(Cita cita, String accion, Set<EstadoCita> permitidos) {
        if (!permitidos.contains(cita.getEstado())) {
            throw new ConflictoException("No se puede " + accion + " una cita "
                    + cita.getEstado().name().toLowerCase());
        }
    }

    private void validarFechaHora(Servicio servicio, LocalDate fecha, LocalTime hora) {
        LocalDateTime ahora = LocalDateTime.now(reloj);
        if (!LocalDateTime.of(fecha, hora).isAfter(ahora)) {
            throw new DatosInvalidosException("La fecha y la hora deben ser futuras");
        }
        if (!ReglasHorario.horaPermitida(servicio, hora)) {
            throw new DatosInvalidosException(servicio.esUrgencia()
                    ? "Las urgencias se atienden de 09:00 a 12:00 y de 15:00 a 21:00, en bloques de una hora"
                    : "Este servicio se atiende de 09:00 a 12:00 y de 15:00 a 18:00, en bloques de una hora");
        }
    }

    private void registrar(Cita cita, String detalle, UsuarioAutenticado yo) {
        historial.save(CitaHistorial.de(cita, detalle, yo.nombre()));
    }

    private Cita guardar(Cita cita) {
        try {
            return citas.saveAndFlush(cita);
        } catch (DataIntegrityViolationException excepcion) {
            throw new ConflictoException(HORARIO_OCUPADO);
        }
    }
}
