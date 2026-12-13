package cl.duoc.veterinaria.clinica.service;

import cl.duoc.veterinaria.clinica.dto.AtencionSolicitud;
import cl.duoc.veterinaria.clinica.dto.VacunaRespuesta;
import cl.duoc.veterinaria.clinica.exception.ConflictoException;
import cl.duoc.veterinaria.clinica.exception.DatosInvalidosException;
import cl.duoc.veterinaria.clinica.model.Atencion;
import cl.duoc.veterinaria.clinica.model.Mascota;
import cl.duoc.veterinaria.clinica.model.Vacuna;
import cl.duoc.veterinaria.clinica.repository.AtencionRepository;
import cl.duoc.veterinaria.clinica.repository.CitaRepository;
import cl.duoc.veterinaria.clinica.repository.MascotaRepository;
import cl.duoc.veterinaria.clinica.repository.VacunaRepository;
import cl.duoc.veterinaria.clinica.security.UsuarioAutenticado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FichaClinicaServiceTest {

    private static final ZoneId CHILE = ZoneId.of("America/Santiago");
    private static final Clock RELOJ = Clock.fixed(LocalDateTime.of(2026, 11, 2, 8, 0).atZone(CHILE).toInstant(), CHILE);
    private static final LocalDate HOY = LocalDate.of(2026, 11, 2);

    @Mock
    private AtencionRepository atenciones;
    @Mock
    private VacunaRepository vacunas;
    @Mock
    private MascotaRepository mascotas;
    @Mock
    private CitaRepository citas;
    @Mock
    private MascotaService mascotaService;

    private FichaClinicaService fichaClinicaService;

    private final UsuarioAutenticado ana = new UsuarioAutenticado(1L, "Ana", "CLIENTE");
    private final UsuarioAutenticado recepcion = new UsuarioAutenticado(5L, "Rosa", "RECEPCIONISTA");

    @BeforeEach
    void crearServicio() {
        fichaClinicaService = new FichaClinicaService(atenciones, vacunas, mascotas, citas, mascotaService, RELOJ);
    }

    private Mascota luna(boolean activa) {
        Mascota m = new Mascota();
        m.setId(3L);
        m.setDuenoId(1L);
        m.setDuenoNombre("Ana");
        m.setNombre("Luna");
        m.setActiva(activa);
        return m;
    }

    private AtencionSolicitud atencion(String vacuna, LocalDate vencimiento) {
        return new AtencionSolicitud(null, "Control anual", "Sana, sin hallazgos", "Ninguno", "",
                new BigDecimal("13.2"), HOY.plusMonths(6), vacuna, vencimiento);
    }

    @Test
    void registraLaAtencionYLaVacunaConSuVencimiento() {
        when(mascotaService.buscar(3L)).thenReturn(luna(true));
        when(atenciones.save(any(Atencion.class))).thenAnswer(invocacion -> {
            Atencion guardada = invocacion.getArgument(0);
            guardada.setId(20L);
            return guardada;
        });

        Atencion atencion = fichaClinicaService.registrar(3L, atencion("Antirrábica", HOY.plusYears(1)), recepcion);

        ArgumentCaptor<Vacuna> vacuna = ArgumentCaptor.forClass(Vacuna.class);
        verify(vacunas).save(vacuna.capture());
        assertEquals("Rosa", atencion.getRegistradaPor());
        assertEquals("Antirrábica", vacuna.getValue().getNombre());
        assertEquals(HOY, vacuna.getValue().getFechaAplicacion());
        assertEquals(HOY.plusYears(1), vacuna.getValue().getFechaVencimiento());
        assertEquals(20L, vacuna.getValue().getAtencionId());
        verify(mascotas).save(any(Mascota.class));
    }

    @Test
    void unaVacunaSinVencimientoFuturoSeRechaza() {
        when(mascotaService.buscar(3L)).thenReturn(luna(true));

        assertThrows(DatosInvalidosException.class,
                () -> fichaClinicaService.registrar(3L, atencion("Antirrábica", HOY), recepcion));
        verify(atenciones, never()).save(any());
    }

    @Test
    void noSeRegistraAtencionEnUnaFichaInactiva() {
        when(mascotaService.buscar(3L)).thenReturn(luna(false));

        assertThrows(ConflictoException.class,
                () -> fichaClinicaService.registrar(3L, atencion(null, null), recepcion));
    }

    @Test
    void elDuenoSoloRecibeAvisosDeSusMascotas() {
        Vacuna vacuna = new Vacuna();
        vacuna.setMascota(luna(true));
        vacuna.setNombre("Antirrábica");
        vacuna.setFechaAplicacion(HOY.minusYears(1));
        vacuna.setFechaVencimiento(HOY.plusDays(10));
        when(vacunas.findByMascotaDuenoIdAndFechaVencimientoBetweenOrderByFechaVencimiento(1L, HOY, HOY.plusDays(30)))
                .thenReturn(List.of(vacuna));

        List<VacunaRespuesta> avisos = fichaClinicaService.vacunasPorVencer(30, ana);

        assertEquals(1, avisos.size());
        assertEquals(10, avisos.get(0).diasParaVencer());
        verify(vacunas, never()).findByFechaVencimientoBetweenOrderByFechaVencimiento(any(), any());
    }

    @Test
    void losDiasDelAvisoDebenEstarEnRango() {
        assertThrows(DatosInvalidosException.class, () -> fichaClinicaService.vacunasPorVencer(0, ana));
    }
}
