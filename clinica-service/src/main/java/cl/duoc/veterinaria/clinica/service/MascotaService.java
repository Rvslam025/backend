package cl.duoc.veterinaria.clinica.service;

import cl.duoc.veterinaria.clinica.dto.DuenoRespuesta;
import cl.duoc.veterinaria.clinica.dto.MascotaSolicitud;
import cl.duoc.veterinaria.clinica.exception.AccesoDenegadoException;
import cl.duoc.veterinaria.clinica.exception.DatosInvalidosException;
import cl.duoc.veterinaria.clinica.exception.RecursoNoEncontradoException;
import cl.duoc.veterinaria.clinica.model.Cita;
import cl.duoc.veterinaria.clinica.model.Mascota;
import cl.duoc.veterinaria.clinica.repository.CitaRepository;
import cl.duoc.veterinaria.clinica.repository.MascotaRepository;
import cl.duoc.veterinaria.clinica.security.UsuarioAutenticado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class MascotaService {

    private final MascotaRepository mascotas;
    private final CitaRepository citas;
    private final Clock reloj;

    public MascotaService(MascotaRepository mascotas, CitaRepository citas, Clock reloj) {
        this.mascotas = mascotas;
        this.citas = citas;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public List<Mascota> listarMias(UsuarioAutenticado yo) {
        return mascotas.findByDuenoIdOrderByNombre(yo.id());
    }

    @Transactional(readOnly = true)
    public List<Mascota> listarTodas(String texto) {
        List<Mascota> todas = mascotas.findAllByOrderByNombre();
        if (texto == null || texto.isBlank()) {
            return todas;
        }
        String buscado = texto.trim().toLowerCase();
        return todas.stream()
                .filter(m -> m.getNombre().toLowerCase().contains(buscado)
                        || m.getDuenoNombre().toLowerCase().contains(buscado))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DuenoRespuesta> listarDuenos() {
        Map<Long, String> duenos = new LinkedHashMap<>();
        for (Mascota m : mascotas.findAll()) {
            duenos.putIfAbsent(m.getDuenoId(), m.getDuenoNombre());
        }
        for (Cita c : citas.findAll()) {
            duenos.putIfAbsent(c.getClienteId(), c.getClienteNombre());
        }
        return duenos.entrySet().stream()
                .map(e -> new DuenoRespuesta(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(DuenoRespuesta::nombre))
                .toList();
    }

    @Transactional(readOnly = true)
    public Mascota buscar(Long id) {
        return mascotas.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la mascota " + id));
    }

    @Transactional(readOnly = true)
    public Mascota ver(Long id, UsuarioAutenticado yo) {
        Mascota mascota = buscar(id);
        if (!yo.esPersonal() && !mascota.esDe(yo.id())) {
            throw new AccesoDenegadoException("No puedes ver la ficha de una mascota que no es tuya");
        }
        return mascota;
    }

    @Transactional
    public Mascota crear(MascotaSolicitud solicitud, UsuarioAutenticado yo) {
        Mascota mascota = new Mascota();
        if (yo.esPersonal()) {
            if (solicitud.duenoId() == null || solicitud.duenoNombre() == null || solicitud.duenoNombre().isBlank()) {
                throw new DatosInvalidosException("Selecciona el dueño de la mascota");
            }
            mascota.setDuenoId(solicitud.duenoId());
            mascota.setDuenoNombre(solicitud.duenoNombre().trim());
        } else {
            mascota.setDuenoId(yo.id());
            mascota.setDuenoNombre(yo.nombre());
        }
        copiarDatos(solicitud, mascota);
        mascota.setFechaRegistro(LocalDate.now(reloj));
        return mascotas.save(mascota);
    }

    @Transactional
    public Mascota actualizar(Long id, MascotaSolicitud solicitud, UsuarioAutenticado yo) {
        Mascota mascota = ver(id, yo);
        copiarDatos(solicitud, mascota);
        if (solicitud.activa() != null) {
            mascota.setActiva(solicitud.activa());
        }
        return mascotas.save(mascota);
    }

    private void copiarDatos(MascotaSolicitud solicitud, Mascota mascota) {
        if (solicitud.fechaNacimiento() != null && solicitud.fechaNacimiento().isAfter(LocalDate.now(reloj))) {
            throw new DatosInvalidosException("La fecha de nacimiento no puede ser futura");
        }
        mascota.setNombre(solicitud.nombre().trim());
        mascota.setEspecie(solicitud.especie());
        mascota.setRaza(solicitud.raza() == null ? "" : solicitud.raza().trim());
        mascota.setSexo(solicitud.sexo());
        mascota.setFechaNacimiento(solicitud.fechaNacimiento());
        mascota.setPeso(solicitud.peso());
    }
}
